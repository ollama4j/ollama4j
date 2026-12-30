/*
 * Ollama4j - Java library for interacting with Ollama server.
 * Copyright (c) 2025 Amith Koujalgi and contributors.
 *
 * Licensed under the MIT License (the "License");
 * you may not use this file except in compliance with the License.
 *
*/
package io.github.ollama4j.unittests.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.when;

import io.github.ollama4j.Ollama;
import io.github.ollama4j.models.chat.OllamaChatMessage;
import io.github.ollama4j.models.chat.OllamaChatMessageRole;
import io.github.ollama4j.models.chat.OllamaChatRequest;
import io.github.ollama4j.models.chat.OllamaChatResult;
import io.github.ollama4j.models.generate.OllamaGenerateRequest;
import io.github.ollama4j.models.response.OllamaResult;
import io.github.ollama4j.tools.Tools;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import org.json.JSONObject;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

class TestOllamaChatToolCalls {

    private static String toolCallResponse(String tool, String argumentsJson) {
        return "{\"model\":\"m\",\"done\":true,\"message\":{\"role\":\"assistant\",\"content\":\"\","
                   + "\"tool_calls\":[{\"function\":{\"name\":\""
                + tool
                + "\",\"arguments\":"
                + argumentsJson
                + "}}]}}";
    }

    private static final String FINAL_RESPONSE =
            "{\"model\":\"m\",\"done\":true,\"message\":{\"role\":\"assistant\",\"content\":\"done\"}}";

    /** Final reply as the server sends it for {@code /api/chat}, including the timings. */
    private static final String FINAL_RESPONSE_WITH_TIMINGS =
            "{\"model\":\"m\",\"done\":true,\"total_duration\":10,"
                    + "\"message\":{\"role\":\"assistant\",\"content\":\"done\"}}";

    private static Tools.Tool tool(String name, List<String> invocations) {
        return Tools.Tool.builder()
                .toolSpec(Tools.ToolSpec.builder().name(name).description(name).build())
                .toolFunction(args -> {
                    invocations.add(name + args);
                    return "ok";
                })
                .build();
    }

    /** Code that talks to the fake server through an {@link Ollama} client. */
    private interface OllamaCall<T> {
        T run(Ollama ollama) throws Exception;
    }

    /** Runs a chat against a fake server that replies with {@code responses} in order. */
    private static OllamaChatResult chat(
            List<String> responses, int maxRetries, List<Tools.Tool> tools, int[] requestCount)
            throws Exception {
        return withFakeServer(
                responses,
                requestCount,
                ollama -> {
                    ollama.setMaxChatToolCallRetries(maxRetries);
                    tools.forEach(ollama::registerTool);
                    OllamaChatRequest request =
                            OllamaChatRequest.builder()
                                    .withModel("m")
                                    .withMessage(OllamaChatMessageRole.USER, "go");
                    return ollama.chat(request, null);
                });
    }

    /** Runs {@code call} against a fake server that replies with {@code responses} in order. */
    private static <T> T withFakeServer(
            List<String> responses, int[] requestCount, OllamaCall<T> call) throws Exception {
        try (MockedStatic<HttpClient> mockedHttpClient = mockStatic(HttpClient.class)) {
            HttpClient mockClient = mock(HttpClient.class);
            mockedHttpClient.when(HttpClient::newHttpClient).thenReturn(mockClient);
            Iterator<String> replies = responses.iterator();
            when(mockClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class)))
                    .thenAnswer(invocation -> {
                        requestCount[0]++;
                        HttpResponse<InputStream> response = mock(HttpResponse.class);
                        when(response.statusCode()).thenReturn(200);
                        when(response.body())
                                .thenReturn(
                                        new ByteArrayInputStream(
                                                replies.next().getBytes(StandardCharsets.UTF_8)));
                        return response;
                    });

            return call.run(new Ollama());
        }
    }

    @Test
    void manualChatReturnsToolCallsWithoutInvokingRequestTools() throws Exception {
        List<String> invocations = new ArrayList<>();
        int[] requests = {0};
        OllamaChatRequest request =
                OllamaChatRequest.builder()
                        .withModel("m")
                        .withMessage(OllamaChatMessageRole.USER, "go")
                        .withTools(List.of(tool("lookup", invocations)))
                        .withUseTools(false);
        OllamaChatResult result =
                withFakeServer(
                        List.of(toolCallResponse("lookup", "{\"page\":2}"), FINAL_RESPONSE),
                        requests,
                        ollama -> ollama.chat(request, null));

        assertEquals(List.of(), invocations);
        assertEquals(1, requests[0]);
        assertEquals(2, result.getChatHistory().size());
        OllamaChatMessage reply = result.getResponseModel().getMessage();
        assertEquals("assistant", reply.getRole().getRoleName());
        assertEquals("lookup", reply.getToolCalls().get(0).getFunction().getName());
        assertEquals(2, reply.getToolCalls().get(0).getFunction().getArguments().get("page"));
    }

    @Test
    void manualStreamingChatReturnsToolCallsWithoutLocalFunctions() throws Exception {
        Tools.Tool spec =
                Tools.Tool.builder()
                        .toolSpec(Tools.ToolSpec.builder().name("lookup").build())
                        .build();
        OllamaChatRequest request =
                OllamaChatRequest.builder()
                        .withModel("m")
                        .withMessage(OllamaChatMessageRole.USER, "go")
                        .withTools(List.of(spec))
                        .withUseTools(false);
        String chunks =
                """
                {"model":"m","done":false,"message":{"role":"assistant","content":"",\
                "tool_calls":[{"id":"call_1","function":{"name":"lookup","arguments":{}}}]}}
                {"model":"m","done":true,"message":{"role":"assistant","content":""}}
                """;
        int[] requests = {0};
        OllamaChatResult result =
                withFakeServer(
                        List.of(chunks), requests, ollama -> ollama.chat(request, token -> {}));

        assertEquals(1, requests[0]);
        assertEquals(
                "call_1", result.getResponseModel().getMessage().getToolCalls().get(0).getId());
    }

    @Test
    void distinctToolCallsAreNotCountedAsRetries() throws Exception {
        List<String> invocations = new ArrayList<>();
        List<Tools.Tool> tools = new ArrayList<>();
        for (String name : List.of("a", "b", "c", "d", "e")) {
            tools.add(tool(name, invocations));
        }
        List<String> responses = new ArrayList<>();
        for (String name : List.of("a", "b", "c", "d", "e")) {
            responses.add(toolCallResponse(name, "{}"));
        }
        responses.add(FINAL_RESPONSE);

        int[] requests = {0};
        OllamaChatResult result = chat(responses, 3, tools, requests);

        assertEquals(5, invocations.size());
        assertEquals(6, requests[0]);
        assertEquals("done", result.getResponseModel().getMessage().getResponse());
    }

    @Test
    void sameToolWithChangingArgumentsStopsAtTheRetryLimit() throws Exception {
        List<String> invocations = new ArrayList<>();
        List<String> responses = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            responses.add(toolCallResponse("a", "{\"page\":" + i + "}"));
        }

        int[] requests = {0};
        chat(responses, 3, List.of(tool("a", invocations)), requests);

        // The first call is not a retry, the next three are; then the loop stops.
        assertEquals(4, invocations.size());
        assertEquals(5, requests[0]);
    }

    @Test
    void toolResultsIdentifyEachCallToTheSameFunction() throws Exception {
        String calls =
                """
                {"model":"m","done":true,"message":{"role":"assistant","content":"","tool_calls":[
                  {"id":"call_b","function":{"name":"lookup","arguments":{"x":1}}},
                  {"id":"call_a","function":{"name":"lookup","arguments":{"x":2}}},
                  {"function":{"name":"lookup","arguments":{"x":3}}}
                ]}}
                """
                        .replace("\n", "");
        OllamaChatResult result =
                chat(
                        List.of(calls, FINAL_RESPONSE),
                        1,
                        List.of(tool("lookup", new ArrayList<>())),
                        new int[1]);

        List<JSONObject> replies =
                result.getChatHistory().stream()
                        .filter(message -> message.getRole() == OllamaChatMessageRole.TOOL)
                        .map(OllamaChatMessage::toString)
                        .map(JSONObject::new)
                        .toList();
        assertEquals(3, replies.size());
        assertEquals("lookup", replies.get(0).getString("tool_name"));
        assertEquals("call_b", replies.get(0).getString("tool_call_id"));
        assertEquals("call_a", replies.get(1).getString("tool_call_id"));
        assertEquals("lookup", replies.get(2).getString("tool_name"));
        assertFalse(replies.get(2).has("tool_call_id"));
    }

    @Test
    void sameToolTwiceInOneRoundIsNotARetry() throws Exception {
        List<String> invocations = new ArrayList<>();
        String twoCalls =
                "{\"model\":\"m\",\"done\":true,\"message\":{\"role\":\"assistant\",\"content\":\"\","
                    + "\"tool_calls\":[{\"function\":{\"name\":\"a\",\"arguments\":{\"x\":1}}},"
                    + "{\"function\":{\"name\":\"a\",\"arguments\":{\"x\":2}}}]}}";

        // With a limit of 1, counting the parallel pair as a retry would end the loop before "b".
        int[] requests = {0};
        OllamaChatResult result =
                chat(
                        List.of(twoCalls, toolCallResponse("b", "{}"), FINAL_RESPONSE),
                        1,
                        List.of(tool("a", invocations), tool("b", invocations)),
                        requests);

        assertEquals(3, invocations.size());
        assertEquals("done", result.getResponseModel().getMessage().getResponse());
    }

    @Test
    void identicalRepeatedToolCallsStopAtTheRetryLimit() throws Exception {
        List<String> invocations = new ArrayList<>();
        List<String> responses = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            responses.add(toolCallResponse("a", "{\"x\":1}"));
        }

        int[] requests = {0};
        chat(responses, 3, List.of(tool("a", invocations)), requests);

        // The first call is the original one, the next three are retries; the model is not asked
        // again after the limit is reached.
        assertEquals(4, invocations.size());
        assertEquals(5, requests[0]);
    }

    @Test
    void registeredToolRunsOnceWhenGeneratingWithTools() throws Exception {
        List<String> invocations = new ArrayList<>();
        int[] requests = {0};
        OllamaResult result =
                withFakeServer(
                        List.of(toolCallResponse("a", "{}"), FINAL_RESPONSE_WITH_TIMINGS),
                        requests,
                        ollama -> {
                            ollama.registerTool(tool("a", invocations));
                            OllamaGenerateRequest request =
                                    OllamaGenerateRequest.builder()
                                            .withModel("m")
                                            .withPrompt("go")
                                            .withUseTools(true);
                            return ollama.generate(request, null);
                        });

        assertEquals(List.of("a{}"), invocations);
        assertEquals(2, requests[0]);
        assertEquals("done", result.getResponse());
    }

    @Test
    void reusedChatRequestDoesNotRunRegisteredToolsMoreThanOnce() throws Exception {
        List<String> invocations = new ArrayList<>();
        int[] requests = {0};
        withFakeServer(
                List.of(FINAL_RESPONSE, toolCallResponse("a", "{}"), FINAL_RESPONSE),
                requests,
                ollama -> {
                    ollama.registerTool(tool("a", invocations));
                    OllamaChatRequest request =
                            OllamaChatRequest.builder()
                                    .withModel("m")
                                    .withMessage(OllamaChatMessageRole.USER, "hi");
                    ollama.chat(request, null);
                    request.withMessage(OllamaChatMessageRole.USER, "go");
                    OllamaChatResult second = ollama.chat(request, null);
                    assertEquals(1, request.getTools().size());
                    return second;
                });

        assertEquals(List.of("a{}"), invocations);
        assertEquals(3, requests[0]);
    }

    @Test
    void chatAcceptsAnUnmodifiableToolList() throws Exception {
        List<String> invocations = new ArrayList<>();
        int[] requests = {0};
        OllamaChatResult result =
                withFakeServer(
                        List.of(toolCallResponse("a", "{}"), FINAL_RESPONSE),
                        requests,
                        ollama -> {
                            ollama.registerTool(tool("b", invocations));
                            OllamaChatRequest request =
                                    OllamaChatRequest.builder()
                                            .withModel("m")
                                            .withMessage(OllamaChatMessageRole.USER, "go")
                                            .withTools(List.of(tool("a", invocations)));
                            return ollama.chat(request, null);
                        });

        assertEquals(List.of("a{}"), invocations);
        assertEquals("done", result.getResponseModel().getMessage().getResponse());
    }
}

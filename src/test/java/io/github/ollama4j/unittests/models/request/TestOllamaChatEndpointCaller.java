/*
 * Ollama4j - Java library for interacting with Ollama server.
 * Copyright (c) 2025 Amith Koujalgi and contributors.
 *
 * Licensed under the MIT License (the "License");
 * you may not use this file except in compliance with the License.
 *
*/
package io.github.ollama4j.unittests.models.request;

import static org.junit.jupiter.api.Assertions.*;

import com.sun.net.httpserver.HttpServer;
import io.github.ollama4j.exceptions.OllamaException;
import io.github.ollama4j.models.chat.OllamaChatMessageRole;
import io.github.ollama4j.models.chat.OllamaChatRequest;
import io.github.ollama4j.models.request.OllamaChatEndpointCaller;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

class TestOllamaChatEndpointCaller {

    private HttpServer server;

    @AfterEach
    void stopServer() {
        if (server != null) {
            server.stop(0);
        }
    }

    private String startServer(int statusCode, String body) throws IOException {
        server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
        server.createContext(
                OllamaChatEndpointCaller.ENDPOINT,
                exchange -> {
                    byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
                    exchange.getResponseHeaders().set("Content-Type", "application/json");
                    exchange.sendResponseHeaders(statusCode, bytes.length);
                    try (OutputStream os = exchange.getResponseBody()) {
                        os.write(bytes);
                    }
                });
        server.start();
        return "http://"
                + server.getAddress().getHostString()
                + ":"
                + server.getAddress().getPort();
    }

    @Test
    void callSyncReportsErrorMessageForServiceUnavailable() throws Exception {
        assertErrorMessageReported(503);
    }

    @Test
    void callSyncReportsErrorMessageForTooManyRequests() throws Exception {
        assertErrorMessageReported(429);
    }

    @Test
    void callSyncReportsErrorMessageForForbidden() throws Exception {
        assertErrorMessageReported(403);
    }

    @Test
    void callSyncStillReportsErrorMessageForNotFound() throws Exception {
        assertErrorMessageReported(404);
    }

    @Test
    void callSyncReportsErrorSentMidStream() throws Exception {
        String host =
                startServer(
                        200,
                        "{\"message\":{\"role\":\"assistant\",\"content\":\"hi\"},\"done\":false}\n"
                                + "{\"error\":\"boom\"}\n");
        OllamaChatEndpointCaller caller = new OllamaChatEndpointCaller(host, null, 10);
        OllamaChatRequest request =
                OllamaChatRequest.builder()
                        .withModel("llama3")
                        .withMessage(OllamaChatMessageRole.USER, "hi")
                        .withStreaming();

        OllamaException e = assertThrows(OllamaException.class, () -> caller.callSync(request));
        assertEquals("boom", e.getMessage());
    }

    private void assertErrorMessageReported(int statusCode) throws Exception {
        String host = startServer(statusCode, "{\"error\":\"server busy, please try again\"}\n");
        OllamaChatEndpointCaller caller = new OllamaChatEndpointCaller(host, null, 10);
        OllamaChatRequest request =
                OllamaChatRequest.builder()
                        .withModel("llama3")
                        .withMessage(OllamaChatMessageRole.USER, "hi")
                        .build();

        OllamaException e = assertThrows(OllamaException.class, () -> caller.callSync(request));
        assertEquals("server busy, please try again", e.getMessage());
    }
}

/*
 * Ollama4j - Java library for interacting with Ollama server.
 * Copyright (c) 2025 Amith Koujalgi and contributors.
 *
 * Licensed under the MIT License (the "License");
 * you may not use this file except in compliance with the License.
 *
*/
package io.github.ollama4j.agent;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import io.github.ollama4j.Ollama;
import io.github.ollama4j.exceptions.OllamaException;
import io.github.ollama4j.impl.ConsoleOutputGenerateTokenHandler;
import io.github.ollama4j.models.chat.*;
import io.github.ollama4j.tools.ToolFunction;
import io.github.ollama4j.tools.Tools;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import lombok.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * The {@code Agent} class represents an AI assistant capable of interacting with the Ollama API
 * server.
 *
 * <p>It supports the use of tools (interchangeable code components), persistent chat history, and
 * interactive as well as pre-scripted chat sessions.
 *
 * <h2>Usage</h2>
 *
 * <ul>
 *   <li>Instantiate an Agent via {@link #load(String)} for YAML-based configuration.
 *   <li>Handle conversation turns via {@link #interact(String, OllamaChatStreamObserver)}.
 *   <li>Use {@link #runInteractive()} for an interactive console-based session.
 * </ul>
 */
public class Agent {
    private static final Logger LOG = LoggerFactory.getLogger(Agent.class);

    /** The agent's display name */
    private final String name;

    /** List of supported tools for this agent */
    private final List<Tools.Tool> tools;

    /** Ollama client instance for communication with the API */
    private final Ollama ollamaClient;

    /** The model name used for chat completions */
    private final String model;

    /** Persists chat message history across rounds */
    private final List<OllamaChatMessage> chatHistory;

    /** Optional custom system prompt for the agent */
    private final String customPrompt;

    /**
     * Constructs a new Agent.
     *
     * @param name The agent's given name.
     * @param ollamaClient The Ollama API client instance to use.
     * @param model The model name to use for chat completion.
     * @param customPrompt A custom prompt to prepend to all conversations (may be null).
     * @param tools List of available tools for function calling.
     */
    public Agent(
            String name,
            Ollama ollamaClient,
            String model,
            String customPrompt,
            List<Tools.Tool> tools) {
        this.name = name;
        this.ollamaClient = ollamaClient;
        this.chatHistory = new ArrayList<>();
        this.tools = tools;
        this.model = model;
        this.customPrompt = customPrompt;
    }

    /**
     * Loads and constructs an Agent from a YAML configuration file (classpath or filesystem).
     *
     * <p>The YAML should define the agent, the model, and the desired tool functions (using their
     * fully qualified class names for auto-discovery).
     *
     * @param yamlPathOrResource Path or classpath resource name of the YAML file.
     * @return New Agent instance loaded according to the YAML definition.
     * @throws RuntimeException if the YAML cannot be read or agent cannot be constructed.
     */
    public static Agent load(String yamlPathOrResource) {
        try (InputStream input = openYamlStream(yamlPathOrResource)) {
            ObjectMapper mapper = new ObjectMapper(new YAMLFactory());
            AgentSpec agentSpec = mapper.readValue(input, AgentSpec.class);
            List<AgentToolSpec> tools = agentSpec.getTools();
            for (AgentToolSpec tool : tools) {
                resolveToolFunction(tool);
            }
            List<Tools.Tool> agentTools = buildAgentTools(tools);
            Ollama ollama = new Ollama(agentSpec.getHost());
            ollama.setRequestTimeoutSeconds(agentSpec.getRequestTimeoutSeconds());
            ollama.pullModel(agentSpec.getModel());
            return new Agent(
                    agentSpec.getName(),
                    ollama,
                    agentSpec.getModel(),
                    agentSpec.getCustomPrompt(),
                    agentTools);
        } catch (Exception e) {
            throw new IllegalStateException("Failed to load agent from YAML", e);
        }
    }

    private static InputStream openYamlStream(String yamlPathOrResource) throws IOException {
        InputStream input = Agent.class.getClassLoader().getResourceAsStream(yamlPathOrResource);
        if (input != null) {
            return input;
        }
        Path filePath = Paths.get(yamlPathOrResource);
        if (Files.exists(filePath)) {
            return Files.newInputStream(filePath);
        }
        throw new IllegalArgumentException(
                yamlPathOrResource + " not found in classpath or file system");
    }

    private static void resolveToolFunction(AgentToolSpec tool) {
        String fqcn = tool.getToolFunctionFQCN();
        if (fqcn == null || fqcn.isEmpty()) {
            return;
        }
        try {
            Class<?> clazz = Class.forName(fqcn);
            Object instance = clazz.getDeclaredConstructor().newInstance();
            if (instance instanceof ToolFunction toolFunction) {
                tool.setToolFunctionInstance(toolFunction);
            } else {
                throw new IllegalArgumentException(
                        "Class does not implement ToolFunction: " + fqcn);
            }
        } catch (IllegalArgumentException e) {
            throw e;
        } catch (Exception e) {
            throw new IllegalStateException("Failed to instantiate tool function: " + fqcn, e);
        }
    }

    private static List<Tools.Tool> buildAgentTools(List<AgentToolSpec> tools) {
        List<Tools.Tool> agentTools = new ArrayList<>();
        for (AgentToolSpec a : tools) {
            Tools.Tool t = new Tools.Tool();
            t.setToolFunction(a.getToolFunctionInstance());
            Tools.ToolSpec ts = new Tools.ToolSpec();
            ts.setName(a.getName());
            ts.setDescription(a.getDescription());
            ts.setParameters(a.getParameters());
            t.setToolSpec(ts);
            agentTools.add(t);
        }
        return agentTools;
    }

    /**
     * Conducts a conversational interaction with the agent.
     *
     * @param userInput the user's question, instruction, or message for the agent.
     * @param chatTokenHandler an optional handler for receiving streaming token updates from the model as it generates a reply.
     *                         Can be {@code null} if streaming output is not needed.
     * @return Updated chat history, as a list of {@link OllamaChatMessage} objects representing the complete conversation so far.
     *         This includes system, user, assistant, and any tool/function calls/results.
     * @throws OllamaException if an error occurs communicating with the Ollama API or running tools.
     */
    public List<OllamaChatMessage> interact(
            String userInput, OllamaChatStreamObserver chatTokenHandler) throws OllamaException {
        // Build a concise and readable description of available tools
        String availableToolsDescription =
                tools.isEmpty()
                        ? ""
                        : tools.stream()
                                .map(Agent::formatToolDescription)
                                .reduce((a, b) -> a + "\n" + b)
                                .map(desc -> "\nYou have access to the following tools:\n" + desc)
                                .orElse("");

        // Add system prompt if chatHistory is empty
        if (chatHistory.isEmpty()) {
            String systemPrompt =
                    String.format(
                            "You are a helpful AI assistant named %s. Your actions are limited to"
                                    + " using the available tools. %s%s",
                            name,
                            (customPrompt != null ? customPrompt : ""),
                            availableToolsDescription);
            chatHistory.add(new OllamaChatMessage(OllamaChatMessageRole.SYSTEM, systemPrompt));
        }

        // Add the user input as a message before sending request
        chatHistory.add(new OllamaChatMessage(OllamaChatMessageRole.USER, userInput));

        OllamaChatRequest request =
                OllamaChatRequest.builder()
                        .withTools(tools)
                        .withUseTools(true)
                        .withModel(model)
                        .withMessages(chatHistory)
                        .build();
        OllamaChatResult response = ollamaClient.chat(request, chatTokenHandler);

        chatHistory.clear();
        chatHistory.addAll(response.getChatHistory());

        return response.getChatHistory();
    }

    private static String formatToolDescription(Tools.Tool tool) {
        String description = tool.getToolSpec().getDescription();
        return String.format(
                "- %s: %s",
                tool.getToolSpec().getName(), description != null ? description : "No description");
    }

    /**
     * Launches an endless interactive console session with the agent, echoing user input and the
     * agent's response using the provided chat model and tools.
     *
     * <p>Type {@code exit} to break the loop and terminate the session.
     *
     * @throws OllamaException if any errors occur talking to the Ollama API.
     */
    public void runInteractive() throws OllamaException {
        Scanner sc = new Scanner(System.in);
        while (true) {
            LOG.info("\n[You]: ");
            String input = sc.nextLine();
            if ("exit".equalsIgnoreCase(input)) break;
            this.interact(
                    input,
                    new OllamaChatStreamObserver(
                            new ConsoleOutputGenerateTokenHandler(),
                            new ConsoleOutputGenerateTokenHandler()));
        }
    }

    /**
     * Bean describing an agent as definable from YAML.
     *
     * <ul>
     *   <li>{@code name}: Agent display name
     *   <li>{@code description}: Freeform description
     *   <li>{@code tools}: List of tools/functions to enable
     *   <li>{@code host}: Target Ollama host address
     *   <li>{@code model}: Name of Ollama model to use
     *   <li>{@code customPrompt}: Agent's custom base prompt
     *   <li>{@code requestTimeoutSeconds}: Timeout for requests
     * </ul>
     */
    @Data
    public static class AgentSpec {
        private String name;
        private String description;
        private List<AgentToolSpec> tools;
        private String host;
        private String model;
        private String customPrompt;
        private int requestTimeoutSeconds = 120;
    }

    /**
     * Subclass extension of {@link Tools.ToolSpec}, which allows associating a tool with a function
     * implementation (via FQCN).
     */
    @Data
    @Setter
    @Getter
    @EqualsAndHashCode(callSuper = false)
    private static class AgentToolSpec extends Tools.ToolSpec {
        /** Fully qualified class name of the tool's {@link ToolFunction} implementation */
        private String toolFunctionFQCN = null;

        /** Instance of the {@link ToolFunction} to invoke */
        private ToolFunction toolFunctionInstance = null;
    }

    /** Bean for describing a tool function parameter for use in agent YAML definitions. */
    @Data
    public class AgentToolParameter {
        /** The parameter's type (e.g., string, number, etc.) */
        private String type;

        /** Description of the parameter */
        private String description;

        /** Whether this parameter is required */
        private boolean required;

        /**
         * Enum values (if any) that this parameter may take; mapped from 'enum' in YAML/JSON
         */
        @JsonProperty("enum")
        private List<String> enumValues;
    }
}

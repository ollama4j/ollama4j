/*
 * Ollama4j - Java library for interacting with Ollama server.
 * Copyright (c) 2025 Amith Koujalgi and contributors.
 *
 * Licensed under the MIT License (the "License");
 * you may not use this file except in compliance with the License.
 *
*/
package io.github.ollama4j;

import io.github.ollama4j.tools.ToolRegistry;
import io.github.ollama4j.tools.Tools;
import io.modelcontextprotocol.client.McpClient;
import io.modelcontextprotocol.client.McpSyncClient;
import io.modelcontextprotocol.client.transport.ServerParameters;
import io.modelcontextprotocol.client.transport.StdioClientTransport;
import io.modelcontextprotocol.json.McpJsonMapper;
import io.modelcontextprotocol.spec.McpSchema;
import io.modelcontextprotocol.spec.McpSchema.CallToolRequest;
import io.modelcontextprotocol.spec.McpSchema.CallToolResult;
import io.modelcontextprotocol.spec.McpSchema.ListToolsResult;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Helper for loading and invoking MCP (Model Context Protocol) tools. */
final class McpToolSupport {

    private static final Logger LOG = LoggerFactory.getLogger(McpToolSupport.class);
    private static final int MCP_TOOL_REQUEST_TIMEOUT_SECONDS = 30;

    private McpToolSupport() {}

    static void loadMCPToolsFromJson(
            String mcpConfigJsonFilePath, ToolRegistry toolRegistry, long requestTimeoutSeconds)
            throws IOException {
        String jsonContent = Files.readString(Paths.get(mcpConfigJsonFilePath));
        Ollama.MCPToolsConfig config =
                McpJsonMapper.getDefault().readValue(jsonContent, Ollama.MCPToolsConfig.class);

        if (config.mcpServers == null || config.mcpServers.isEmpty()) {
            return;
        }
        for (Map.Entry<String, Ollama.MCPToolConfig> tool : config.mcpServers.entrySet()) {
            registerMcpServerTools(
                    tool.getKey(), tool.getValue(), toolRegistry, requestTimeoutSeconds);
        }
    }

    private static void registerMcpServerTools(
            String serverName,
            Ollama.MCPToolConfig toolConfig,
            ToolRegistry toolRegistry,
            long requestTimeoutSeconds) {
        ServerParameters.Builder serverParamsBuilder = ServerParameters.builder(toolConfig.command);
        if (toolConfig.args != null && !toolConfig.args.isEmpty()) {
            if (LOG.isDebugEnabled()) {
                LOG.debug(
                        "Runnable MCP Tool command: \n\n\t{} {}\n\n",
                        toolConfig.command,
                        String.join(" ", toolConfig.args));
            }
            serverParamsBuilder.args(toolConfig.args.toArray(new String[0]));
        }
        ServerParameters serverParameters = serverParamsBuilder.build();
        StdioClientTransport transport =
                new StdioClientTransport(serverParameters, McpJsonMapper.getDefault());
        try {
            McpSyncClient client =
                    McpClient.sync(transport)
                            .requestTimeout(Duration.ofSeconds(MCP_TOOL_REQUEST_TIMEOUT_SECONDS))
                            .build();
            client.initialize();

            ListToolsResult result = client.listTools();
            for (McpSchema.Tool mcpTool : result.tools()) {
                Tools.Tool mcpToolAsOllama4jTool =
                        createOllamaToolFromMCPTool(
                                serverName,
                                mcpTool,
                                serverParameters,
                                toolRegistry,
                                requestTimeoutSeconds);
                toolRegistry.addTool(mcpToolAsOllama4jTool);
            }
            client.close();
        } finally {
            transport.close();
        }
    }

    static CallToolResult callMCPTool(
            ToolRegistry toolRegistry,
            long requestTimeoutSeconds,
            String mcpServerName,
            String toolName,
            Map<String, Object> arguments) {
        for (Tools.Tool tool : toolRegistry.getRegisteredTools()) {
            if (tool.isMCPTool()
                    && tool.getMcpServerName().equals(mcpServerName)
                    && tool.getToolSpec().getName().equals(toolName)) {
                ServerParameters serverParameters = tool.getMcpServerParameters();
                StdioClientTransport stdioTransport =
                        new StdioClientTransport(serverParameters, McpJsonMapper.getDefault());
                try (McpSyncClient client =
                        McpClient.sync(stdioTransport)
                                .requestTimeout(Duration.ofSeconds(requestTimeoutSeconds))
                                .build()) {
                    LOG.info(
                            "Calling MCP Tool: '{}.{}' with arguments: {}",
                            mcpServerName,
                            toolName,
                            arguments);
                    client.initialize();
                    CallToolRequest request = new CallToolRequest(toolName, arguments);
                    return client.callTool(request);
                } finally {
                    stdioTransport.close();
                }
            }
        }
        throw new IllegalArgumentException(
                "No MCP tool found for server name: "
                        + mcpServerName
                        + " and tool name: "
                        + toolName);
    }

    private static Tools.Tool createOllamaToolFromMCPTool(
            String mcpServerName,
            McpSchema.Tool mcpTool,
            ServerParameters serverParameters,
            ToolRegistry toolRegistry,
            long requestTimeoutSeconds) {
        Map<String, Tools.Property> properties = new HashMap<>();
        List<String> requiredList = new ArrayList<>();
        populateSchemaProperties(mcpTool, properties, requiredList);

        Tools.Parameters params = new Tools.Parameters();
        params.setProperties(properties);
        params.setRequired(requiredList);

        return Tools.Tool.builder()
                .toolSpec(
                        Tools.ToolSpec.builder()
                                .name(mcpTool.name())
                                .description(mcpTool.description())
                                .parameters(params)
                                .build())
                .toolFunction(arguments ->
                        callMCPTool(
                                        toolRegistry,
                                        requestTimeoutSeconds,
                                        mcpServerName,
                                        mcpTool.name(),
                                        arguments)
                                .toString())
                .isMCPTool(true)
                .mcpServerName(mcpServerName)
                .mcpServerParameters(serverParameters)
                .build();
    }

    @SuppressWarnings("unchecked")
    private static void populateSchemaProperties(
            McpSchema.Tool mcpTool,
            Map<String, Tools.Property> properties,
            List<String> requiredList) {
        if (mcpTool.inputSchema() == null || mcpTool.inputSchema().properties() == null) {
            return;
        }
        Set<String> requiredSet =
                mcpTool.inputSchema().required() != null
                        ? new HashSet<>(mcpTool.inputSchema().required())
                        : Set.of();

        for (Map.Entry<String, Object> entry : mcpTool.inputSchema().properties().entrySet()) {
            if (!(entry.getValue() instanceof Map<?, ?> rawMap)) {
                continue;
            }
            Map<String, Object> propertyMap = (Map<String, Object>) rawMap;
            String propName = entry.getKey();
            boolean propRequired = requiredSet.contains(propName);
            properties.put(propName, buildToolProperty(propertyMap, propRequired));
            if (propRequired) {
                requiredList.add(propName);
            }
        }
    }

    private static Tools.Property buildToolProperty(
            Map<String, Object> propertyMap, boolean propRequired) {
        String type = propertyMap.get("type") != null ? propertyMap.get("type").toString() : null;
        String description = extractDescription(propertyMap);
        return Tools.Property.builder()
                .type(type)
                .description(description)
                .required(propRequired)
                .build();
    }

    private static String extractDescription(Map<String, Object> propertyMap) {
        if (propertyMap.get("description") != null) {
            return propertyMap.get("description").toString();
        }
        if (propertyMap.get("title") != null) {
            return propertyMap.get("title").toString();
        }
        return null;
    }
}

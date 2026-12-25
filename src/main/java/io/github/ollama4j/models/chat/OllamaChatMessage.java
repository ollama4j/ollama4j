/*
 * Ollama4j - Java library for interacting with Ollama server.
 * Copyright (c) 2025 Amith Koujalgi and contributors.
 *
 * Licensed under the MIT License (the "License");
 * you may not use this file except in compliance with the License.
 *
*/
package io.github.ollama4j.models.chat;

import static io.github.ollama4j.utils.Utils.getObjectMapper;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import io.github.ollama4j.utils.FileToBase64Serializer;
import java.util.List;
import lombok.*;

/**
 * Defines a single Message to be used inside a chat request against the ollama /api/chat endpoint.
 *
 * @see <a
 *     href="https://github.com/ollama/ollama/blob/main/docs/api.md#generate-a-chat-completion">Generate
 *     chat completion</a>
 */
@SuppressWarnings("NullableProblems")
@Data
@RequiredArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class OllamaChatMessage {

    @NonNull private OllamaChatMessageRole role;

    @JsonProperty("content")
    @NonNull
    private String response;

    private String thinking;

    private @JsonProperty("tool_calls") List<OllamaChatToolCalls> toolCalls;

    @JsonSerialize(using = FileToBase64Serializer.class)
    private List<byte[]> images;

    /** Name of the function that produced this tool result. */
    @JsonProperty("tool_name")
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private String toolName;

    /** ID supplied by the assistant for the corresponding tool call, if present. */
    @JsonProperty("tool_call_id")
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private String toolCallId;

    /** Creates a message without tool result metadata. */
    public OllamaChatMessage(
            @NonNull OllamaChatMessageRole role,
            @NonNull String response,
            String thinking,
            List<OllamaChatToolCalls> toolCalls,
            List<byte[]> images) {
        this(role, response);
        this.thinking = thinking;
        this.toolCalls = toolCalls;
        this.images = images;
    }

    @Override
    public String toString() {
        try {
            return getObjectMapper().writerWithDefaultPrettyPrinter().writeValueAsString(this);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }
}

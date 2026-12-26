/*
 * Ollama4j - Java library for interacting with Ollama server.
 * Copyright (c) 2025 Amith Koujalgi and contributors.
 *
 * Licensed under the MIT License (the "License");
 * you may not use this file except in compliance with the License.
 *
*/
package io.github.ollama4j.unittests;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.ollama4j.models.chat.OllamaChatMessage;
import io.github.ollama4j.models.chat.OllamaChatMessageRole;
import io.github.ollama4j.utils.Utils;
import org.json.JSONObject;
import org.junit.jupiter.api.Test;

class TestOllamaChatMessage {

    @Test
    void testToStringProducesJson() {
        OllamaChatMessage msg =
                new OllamaChatMessage(OllamaChatMessageRole.USER, "hello", null, null, null);
        String json = msg.toString();
        JSONObject obj = new JSONObject(json);
        assertEquals("user", obj.getString("role"));
        assertEquals("hello", obj.getString("content"));
        assertTrue(obj.has("tool_calls"));
        assertFalse(obj.has("tool_name"));
        assertFalse(obj.has("tool_call_id"));
        // thinking and images may or may not be present depending on null handling, just ensure no
        // exception
    }

    @Test
    void toolResultIdentifiersSurviveJsonRoundTrip() throws Exception {
        String json =
                """
                {"role":"tool","content":"22","tool_name":"weather","tool_call_id":"call_1"}
                """;
        OllamaChatMessage message =
                Utils.getObjectMapper().readValue(json, OllamaChatMessage.class);
        JSONObject result = new JSONObject(message.toString());
        assertEquals("weather", result.getString("tool_name"));
        assertEquals("call_1", result.getString("tool_call_id"));
    }
}

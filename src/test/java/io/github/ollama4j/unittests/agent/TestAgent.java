/*
 * Ollama4j - Java library for interacting with Ollama server.
 * Copyright (c) 2025 Amith Koujalgi and contributors.
 *
 * Licensed under the MIT License (the "License");
 * you may not use this file except in compliance with the License.
 *
*/
package io.github.ollama4j.unittests.agent;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import io.github.ollama4j.Ollama;
import io.github.ollama4j.agent.Agent;
import io.github.ollama4j.exceptions.OllamaException;
import io.github.ollama4j.models.chat.OllamaChatMessage;
import io.github.ollama4j.models.chat.OllamaChatResult;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.MockedConstruction;

class TestAgent {

    @Test
    void testConstructor() {
        Ollama ollama = mock(Ollama.class);
        Agent agent = new Agent("name", ollama, "model", "prompt", Collections.emptyList());
        assertNotNull(agent);
    }

    @Test
    void testInteract() throws OllamaException, IOException {
        Ollama ollama = mock(Ollama.class);
        OllamaChatResult result = mock(OllamaChatResult.class);
        when(result.getChatHistory()).thenReturn(Collections.emptyList());
        when(ollama.chat(any(), any())).thenReturn(result);

        Agent agent = new Agent("name", ollama, "model", "prompt", Collections.emptyList());
        List<OllamaChatMessage> history = agent.interact("hello", null);

        assertNotNull(history);
        verify(ollama, times(1)).chat(any(), any());
    }

    @Test
    void rejectsMissingYaml() {
        assertThrows(RuntimeException.class, () -> Agent.load("non-existent.yaml"));
    }

    @TempDir Path directory;

    @Test
    void usesConfiguredRequestTimeout() throws IOException {
        verifyTimeout("requestTimeoutSeconds: 45\n", 45);
    }

    @Test
    void preservesDefaultRequestTimeoutWhenOmitted() throws IOException {
        verifyTimeout("", 120);
    }

    private void verifyTimeout(String timeout, long expected) throws IOException {
        Path yaml = directory.resolve("agent.yaml");
        Files.writeString(yaml, "host: http://localhost:11434\nmodel: test\ntools: []\n" + timeout);
        try (MockedConstruction<Ollama> clients = mockConstruction(Ollama.class)) {
            Agent.load(yaml.toString());
            verify(clients.constructed().get(0)).setRequestTimeoutSeconds(expected);
        }
    }
}

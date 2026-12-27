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
import io.github.ollama4j.models.generate.OllamaGenerateRequest;
import io.github.ollama4j.models.request.OllamaGenerateEndpointCaller;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;

class TestOllamaGenerateEndpointCaller {

    @Test
    void callSyncReportsErrorSentMidStream() throws Exception {
        byte[] bytes =
                "{\"response\":\"hi\",\"done\":false}\n{\"error\":\"boom\"}\n"
                        .getBytes(StandardCharsets.UTF_8);
        HttpServer server =
                HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
        server.createContext(
                OllamaGenerateEndpointCaller.ENDPOINT,
                exchange -> {
                    exchange.getResponseHeaders().set("Content-Type", "application/x-ndjson");
                    exchange.sendResponseHeaders(200, bytes.length);
                    try (OutputStream os = exchange.getResponseBody()) {
                        os.write(bytes);
                    }
                });
        server.start();
        try {
            String host =
                    "http://"
                            + server.getAddress().getHostString()
                            + ":"
                            + server.getAddress().getPort();
            OllamaGenerateEndpointCaller caller = new OllamaGenerateEndpointCaller(host, null, 10);
            OllamaGenerateRequest request =
                    OllamaGenerateRequest.builder().withModel("llama3").withPrompt("hi").build();

            OllamaException e = assertThrows(OllamaException.class, () -> caller.callSync(request));
            assertEquals("boom", e.getMessage());
        } finally {
            server.stop(0);
        }
    }
}

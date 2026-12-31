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

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import io.github.ollama4j.Ollama;
import io.github.ollama4j.models.embed.OllamaEmbedRequestBuilder;
import io.github.ollama4j.models.generate.OllamaGenerateImageRequest;
import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class TestRequestAuthHeader {

    private HttpServer server;
    private final AtomicReference<String> authorization = new AtomicReference<>();

    @BeforeEach
    void startServer() throws Exception {
        server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
        server.createContext(
                "/api/embed",
                exchange -> respond(exchange, "{\"model\":\"m\",\"embeddings\":[[0.1,0.2]]}"));
        server.createContext(
                "/api/generate",
                exchange ->
                        respond(exchange, "{\"model\":\"m\",\"done\":true,\"image\":\"aW1n\"}\n"));
        server.start();
    }

    private void respond(HttpExchange exchange, String body) throws IOException {
        authorization.set(exchange.getRequestHeaders().getFirst("Authorization"));
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().add("Content-Type", "application/json");
        exchange.sendResponseHeaders(200, bytes.length);
        exchange.getResponseBody().write(bytes);
        exchange.close();
    }

    @AfterEach
    void stopServer() {
        server.stop(0);
    }

    private Ollama client() {
        Ollama ollama = new Ollama("http://localhost:" + server.getAddress().getPort());
        ollama.setBearerAuth("secret-token");
        return ollama;
    }

    @Test
    void embedSendsAuthorizationHeader() throws Exception {
        client().embed(OllamaEmbedRequestBuilder.getInstance("m", "hello").build());
        assertEquals("Bearer secret-token", authorization.get());
    }

    @Test
    void generateImageSendsAuthorizationHeader() throws Exception {
        OllamaGenerateImageRequest request = new OllamaGenerateImageRequest();
        request.setModel("m");
        request.setPrompt("a cat");
        client().generateImage(request);
        assertEquals("Bearer secret-token", authorization.get());
    }
}

/*
 * Ollama4j - Java library for interacting with Ollama server.
 * Copyright (c) 2025 Amith Koujalgi and contributors.
 *
 * Licensed under the MIT License (the "License");
 * you may not use this file except in compliance with the License.
 *
*/
package io.github.ollama4j.unittests.jackson;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import com.fasterxml.jackson.databind.JsonNode;
import io.github.ollama4j.tools.Tools;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

public class TestToolSerialization extends AbstractSerializationTest<Tools.Tool> {

    private static Tools.Tool tool(Map<String, Tools.Property> properties) {
        return Tools.Tool.builder()
                .toolSpec(
                        Tools.ToolSpec.builder()
                                .name("add_tags")
                                .description("Add tags to a note")
                                .parameters(Tools.Parameters.of(properties))
                                .build())
                .build();
    }

    private JsonNode sentProperties(Tools.Tool tool) throws Exception {
        return mapper.readTree(serialize(tool)).at("/function/parameters/properties");
    }

    @Test
    public void testItemsAreSerialized() throws Exception {
        Tools.Tool tool =
                tool(
                        Map.of(
                                "tags",
                                Tools.Property.builder()
                                        .type("array")
                                        .description("Tags to add")
                                        .items(Map.of("type", "string"))
                                        .build(),
                                "matrix",
                                Tools.Property.builder()
                                        .type("array")
                                        .description("Rows of numbers")
                                        .items(
                                                Map.of(
                                                        "type",
                                                        "array",
                                                        "items",
                                                        Map.of("type", "integer")))
                                        .build()));

        JsonNode properties = sentProperties(tool);

        assertEquals(mapper.readTree("{\"type\":\"string\"}"), properties.at("/tags/items"));
        assertEquals(
                mapper.readTree("{\"type\":\"array\",\"items\":{\"type\":\"integer\"}}"),
                properties.at("/matrix/items"));
        assertEqualsAfterUnmarshalling(deserialize(serialize(tool), Tools.Tool.class), tool);
    }

    @Test
    public void testItemsAreLeftOutWhenNotSet() throws Exception {
        Tools.Tool tool =
                tool(
                        Map.of(
                                "note",
                                Tools.Property.builder()
                                        .type("string")
                                        .description("The note")
                                        .build()));

        assertEquals(
                mapper.readTree("{\"note\":{\"type\":\"string\",\"description\":\"The note\"}}"),
                sentProperties(tool));
    }

    @Test
    public void testParametersToStringIncludesItems() throws Exception {
        Tools.Parameters parameters =
                Tools.Parameters.of(
                        Map.of(
                                "tags",
                                Tools.Property.builder()
                                        .type("array")
                                        .description("Tags to add")
                                        .items(Map.of("type", "string"))
                                        .build(),
                                "note",
                                Tools.Property.builder()
                                        .type("string")
                                        .description("The note")
                                        .build()));

        JsonNode properties = mapper.readTree(parameters.toString()).get("properties");

        assertEquals(mapper.readTree("{\"type\":\"string\"}"), properties.at("/tags/items"));
        assertFalse(properties.get("note").has("items"));
    }

    @Test
    public void testItemsAreReadFromJsonFile(@TempDir Path dir) throws Exception {
        Path file = dir.resolve("tools.json");
        Files.writeString(
                file,
                """
                [{
                    "type": "function",
                    "function": {
                        "name": "add_tags",
                        "description": "Add tags to a note",
                        "parameters": {
                            "properties": {
                                "tags": {
                                    "type": "array",
                                    "description": "Tags to add",
                                    "items": {"type": "string"}
                                }
                            },
                            "required": ["tags"]
                        }
                    }
                }]
                """);

        List<Tools.Tool> tools = Tools.fromJSONFile(file.toString(), Map.of());

        assertEquals(
                Map.of("type", "string"),
                tools.get(0).getToolSpec().getParameters().getProperties().get("tags").getItems());
    }
}

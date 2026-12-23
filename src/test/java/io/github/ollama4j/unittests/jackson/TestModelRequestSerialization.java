/*
 * Ollama4j - Java library for interacting with Ollama server.
 * Copyright (c) 2025 Amith Koujalgi and contributors.
 *
 * Licensed under the MIT License (the "License");
 * you may not use this file except in compliance with the License.
 *
*/
package io.github.ollama4j.unittests.jackson;

import static org.junit.jupiter.api.Assertions.*;

import io.github.ollama4j.models.response.Model;
import org.junit.jupiter.api.Test;

class TestModelRequestSerialization extends AbstractSerializationTest<Model> {

    @Test
    void testDeserializationOfModelResponseWithOffsetTime() {
        String serializedTestStringWithOffsetTime =
                """
                {
                  "name": "codellama:13b",
                  "modified_at": "2023-11-04T14:56:49.277302595-07:00",
                  "size": 7365960935,
                  "digest": "9f438cb9cd581fc025612d27f7c1a6669ff83a8bb0ed86c94fcf4c5440555697",
                  "details": {
                    "format": "gguf",
                    "family": "llama",
                    "families": null,
                    "parameter_size": "13B",
                    "quantization_level": "Q4_0"
                  }
                }
                """;
        Model model = deserialize(serializedTestStringWithOffsetTime, Model.class);
        assertNotNull(model);
        assertEquals("codellama:13b", model.getName());
        assertEquals("2023-11-04T21:56:49.277302595Z", model.getModifiedAt().toString());
        assertEquals(7365960935L, model.getSize());
        assertEquals(
                "9f438cb9cd581fc025612d27f7c1a6669ff83a8bb0ed86c94fcf4c5440555697",
                model.getDigest());
        assertNotNull(model.getModelMeta());
        assertEquals("gguf", model.getModelMeta().getFormat());
        assertEquals("llama", model.getModelMeta().getFamily());
        assertNull(model.getModelMeta().getFamilies());
        assertEquals("13B", model.getModelMeta().getParameterSize());
        assertEquals("Q4_0", model.getModelMeta().getQuantizationLevel());
    }

    @Test
    void testDeserializationOfModelResponseWithZuluTime() {
        String serializedTestStringWithZuluTimezone =
                """
                {
                  "name": "codellama:13b",
                  "modified_at": "2023-11-04T14:56:49.277302595Z",
                  "size": 7365960935,
                  "digest": "9f438cb9cd581fc025612d27f7c1a6669ff83a8bb0ed86c94fcf4c5440555697",
                  "details": {
                    "format": "gguf",
                    "family": "llama",
                    "families": null,
                    "parameter_size": "13B",
                    "quantization_level": "Q4_0"
                  }
                }
                """;
        Model model = deserialize(serializedTestStringWithZuluTimezone, Model.class);
        assertNotNull(model);
        assertEquals("codellama:13b", model.getName());
        assertEquals("2023-11-04T14:56:49.277302595Z", model.getModifiedAt().toString());
        assertEquals(7365960935L, model.getSize());
        assertEquals(
                "9f438cb9cd581fc025612d27f7c1a6669ff83a8bb0ed86c94fcf4c5440555697",
                model.getDigest());
        assertNotNull(model.getModelMeta());
        assertEquals("gguf", model.getModelMeta().getFormat());
        assertEquals("llama", model.getModelMeta().getFamily());
        assertNull(model.getModelMeta().getFamilies());
        assertEquals("13B", model.getModelMeta().getParameterSize());
        assertEquals("Q4_0", model.getModelMeta().getQuantizationLevel());
    }
}

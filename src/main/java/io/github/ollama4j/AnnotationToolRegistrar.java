/*
 * Ollama4j - Java library for interacting with Ollama server.
 * Copyright (c) 2025 Amith Koujalgi and contributors.
 *
 * Licensed under the MIT License (the "License");
 * you may not use this file except in compliance with the License.
 *
*/
package io.github.ollama4j;

import io.github.ollama4j.exceptions.OllamaException;
import io.github.ollama4j.tools.ReflectionalToolFunction;
import io.github.ollama4j.tools.ToolRegistry;
import io.github.ollama4j.tools.Tools;
import io.github.ollama4j.tools.annotations.OllamaToolService;
import io.github.ollama4j.tools.annotations.ToolProperty;
import io.github.ollama4j.tools.annotations.ToolSpec;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Parameter;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

/** Helper for registering annotation-based tools. */
final class AnnotationToolRegistrar {

    private AnnotationToolRegistrar() {}

    static void registerAnnotatedTools(ToolRegistry toolRegistry) throws OllamaException {
        try {
            Class<?> callerClass = resolveCallerClass();
            OllamaToolService ollamaToolServiceAnnotation =
                    callerClass.getDeclaredAnnotation(OllamaToolService.class);
            if (ollamaToolServiceAnnotation == null) {
                throw new IllegalStateException(
                        callerClass + " is not annotated as " + OllamaToolService.class);
            }

            for (Class<?> provider : ollamaToolServiceAnnotation.providers()) {
                registerAnnotatedTools(
                        provider.getDeclaredConstructor().newInstance(), toolRegistry);
            }
        } catch (InstantiationException
                | NoSuchMethodException
                | IllegalAccessException
                | InvocationTargetException e) {
            throw new OllamaException(e.getMessage());
        }
    }

    private static Class<?> resolveCallerClass() throws OllamaException {
        try {
            return Class.forName(Thread.currentThread().getStackTrace()[4].getClassName());
        } catch (ClassNotFoundException e) {
            throw new OllamaException(e.getMessage(), e);
        }
    }

    static void registerAnnotatedTools(Object object, ToolRegistry toolRegistry) {
        Class<?> objectClass = object.getClass();
        for (Method m : objectClass.getMethods()) {
            ToolSpec toolSpec = m.getDeclaredAnnotation(ToolSpec.class);
            if (toolSpec == null) {
                continue;
            }
            String operationName = toolSpec.name().isBlank() ? m.getName() : toolSpec.name();
            String operationDesc = toolSpec.desc().isBlank() ? operationName : toolSpec.desc();

            Map<String, Tools.Property> params = new HashMap<>();
            LinkedHashMap<String, String> methodParams = new LinkedHashMap<>();
            for (Parameter parameter : m.getParameters()) {
                ToolProperty toolPropertyAnn = parameter.getDeclaredAnnotation(ToolProperty.class);
                String propType = parameter.getType().getTypeName();
                if (toolPropertyAnn == null) {
                    methodParams.put(parameter.getName(), null);
                    continue;
                }
                String propName =
                        toolPropertyAnn.name().isBlank()
                                ? parameter.getName()
                                : toolPropertyAnn.name();
                methodParams.put(propName, propType);
                params.put(
                        propName,
                        Tools.Property.builder()
                                .type(propType)
                                .description(toolPropertyAnn.desc())
                                .required(toolPropertyAnn.required())
                                .build());
            }
            Tools.ToolSpec toolSpecification =
                    Tools.ToolSpec.builder()
                            .name(operationName)
                            .description(operationDesc)
                            .parameters(Tools.Parameters.of(params))
                            .build();
            ReflectionalToolFunction reflectionalToolFunction =
                    new ReflectionalToolFunction(object, m, methodParams);
            toolRegistry.addTool(
                    Tools.Tool.builder()
                            .toolFunction(reflectionalToolFunction)
                            .toolSpec(toolSpecification)
                            .build());
        }
    }
}

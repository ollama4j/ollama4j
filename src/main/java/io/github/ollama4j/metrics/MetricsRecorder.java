/*
 * Ollama4j - Java library for interacting with Ollama server.
 * Copyright (c) 2025 Amith Koujalgi and contributors.
 *
 * Licensed under the MIT License (the "License");
 * you may not use this file except in compliance with the License.
 *
*/
package io.github.ollama4j.metrics;

import com.google.common.base.Throwables;
import io.github.ollama4j.models.request.ThinkMode;
import io.prometheus.client.Counter;
import io.prometheus.client.Histogram;
import java.util.Map;

public class MetricsRecorder {

    private static final String LABEL_ENDPOINT = "endpoint";
    private static final String LABEL_MODEL = "model";
    private static final String LABEL_OPTIONS = "options";

    private MetricsRecorder() {}

    public record MetricsEvent(
            String endpoint,
            String model,
            boolean raw,
            ThinkMode thinkMode,
            boolean streaming,
            Map<String, Object> options,
            Object format,
            long startTime,
            int responseHttpStatus,
            Object response) {}

    // Corrected: Removed duplicate "format" label and ensured label count matches usage
    private static final Counter requests =
            Counter.build()
                    .name("ollama_api_requests_total")
                    .help("Total requests to Ollama API")
                    .labelNames(
                            LABEL_ENDPOINT,
                            LABEL_MODEL,
                            "raw",
                            "streaming",
                            "thinking",
                            "http_status",
                            LABEL_OPTIONS,
                            "format")
                    .register();

    private static final Histogram requestLatency =
            Histogram.build()
                    .name("ollama_api_request_duration_seconds")
                    .help("Request latency in seconds")
                    .labelNames(
                            LABEL_ENDPOINT,
                            LABEL_MODEL,
                            "raw",
                            "streaming",
                            "thinking",
                            "http_status",
                            LABEL_OPTIONS,
                            "format")
                    .register();

    private static final Histogram responseSize =
            Histogram.build()
                    .name("ollama_api_response_size_bytes")
                    .help("Response size in bytes")
                    .labelNames(LABEL_ENDPOINT, LABEL_MODEL, LABEL_OPTIONS)
                    .register();

    public static void recordMetrics(MetricsEvent event) {
        long endTime = System.currentTimeMillis();

        String httpStatus = String.valueOf(event.responseHttpStatus());

        String formatString = "";
        if (event.format() instanceof String formatStr) {
            formatString = formatStr;
        } else if (event.format() instanceof Map) {
            formatString = mapToString((Map<String, Object>) event.format());
        } else if (event.format() != null) {
            formatString = event.format().toString();
        }

        // Ensure the number of labels matches the labelNames above (8 labels)
        requests.labels(
                        event.endpoint(),
                        safe(event.model()),
                        String.valueOf(event.raw()),
                        String.valueOf(event.streaming()),
                        String.valueOf(event.thinkMode()),
                        httpStatus,
                        safe(mapToString(event.options())),
                        safe(formatString))
                .inc();
        double durationSeconds = (endTime - event.startTime()) / 1000.0;

        // Ensure the number of labels matches the labelNames above (8 labels)
        requestLatency
                .labels(
                        event.endpoint(),
                        safe(event.model()),
                        String.valueOf(event.raw()),
                        String.valueOf(event.streaming()),
                        String.valueOf(event.thinkMode()),
                        httpStatus,
                        safe(mapToString(event.options())),
                        safe(formatString))
                .observe(durationSeconds);

        // Record response size (only if response is a string or json-like object)
        Object response = event.response();
        if (response != null) {
            if (response instanceof Exception throwable) {
                response = Throwables.getStackTraceAsString(throwable);
            }
            int size = response.toString().length();
            responseSize
                    .labels(
                            event.endpoint(),
                            safe(event.model()),
                            safe(mapToString(event.options())))
                    .observe(size);
        }
    }

    // Utility method to convert options Map to string (you can adjust this for more detailed
    // representation)
    private static String mapToString(Map<String, Object> map) {
        if (map == null || map.isEmpty()) {
            return "none";
        }
        // Convert the map to a string (can be customized to fit the use case)
        return map.toString();
    }

    private static String safe(String value) {
        return (value == null || value.isEmpty()) ? "none" : value;
    }
}

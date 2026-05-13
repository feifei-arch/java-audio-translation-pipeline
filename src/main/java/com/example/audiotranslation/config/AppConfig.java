package com.example.audiotranslation.config;

import java.nio.file.Path;

public record AppConfig(String openAiApiKey, String translateApiKey, Path outputDirectory) {
    public static AppConfig fromEnvironment() {
        String openAiApiKey = readEnv("OPENAI_API_KEY");
        String translateApiKey = readEnv("TRANSLATE_API_KEY");
        String outputDirectory = readEnv("OUTPUT_DIR");
        Path outputPath = outputDirectory == null ? Path.of("output") : Path.of(outputDirectory);
        return new AppConfig(openAiApiKey, translateApiKey, outputPath);
    }

    public boolean hasOpenAiApiKey() {
        return openAiApiKey != null && !openAiApiKey.isBlank();
    }

    private static String readEnv(String name) {
        String value = System.getenv(name);
        return value == null || value.isBlank() ? null : value.trim();
    }
}

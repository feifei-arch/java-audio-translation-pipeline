package com.example.audiotranslation.config;

import java.nio.file.Path;

public record AppConfig(
        String openAiApiKey,
        String openAiBaseUrl,
        String openAiModel,
        String translateApiKey,
        String asrProvider,
        String asrEndpoint,
        String asrApiKey,
        String translationProvider,
        String translationEndpoint,
        Path outputDirectory
) {
    public static AppConfig fromEnvironment() {
        String openAiApiKey = readEnv("OPENAI_API_KEY");
        String openAiBaseUrl = readEnv("OPENAI_BASE_URL");
        String openAiModel = readEnv("OPENAI_MODEL");
        String translateApiKey = readEnv("TRANSLATE_API_KEY");
        String asrProvider = readEnv("ASR_PROVIDER");
        String asrEndpoint = readEnv("ASR_ENDPOINT");
        String asrApiKey = readEnv("ASR_API_KEY");
        String translationProvider = readEnv("TRANSLATION_PROVIDER");
        String translationEndpoint = readEnv("TRANSLATION_ENDPOINT");
        String outputDirectory = readEnv("OUTPUT_DIR");
        Path outputPath = outputDirectory == null ? Path.of("output") : Path.of(outputDirectory);
        return new AppConfig(
                openAiApiKey,
                openAiBaseUrl == null ? "https://api.openai.com/v1" : openAiBaseUrl,
                openAiModel == null ? "gpt-4o-mini" : openAiModel,
                translateApiKey,
                asrProvider,
                asrEndpoint,
                asrApiKey,
                translationProvider,
                translationEndpoint,
                outputPath
        );
    }

    public boolean hasOpenAiApiKey() {
        return openAiApiKey != null && !openAiApiKey.isBlank();
    }

    public boolean hasExternalAsrEndpoint() {
        return asrEndpoint != null && !asrEndpoint.isBlank();
    }

    public boolean hasTranslationEndpoint() {
        return translationEndpoint != null && !translationEndpoint.isBlank();
    }

    public boolean hasTranslateApiKey() {
        return translateApiKey != null && !translateApiKey.isBlank();
    }

    private static String readEnv(String name) {
        String value = System.getenv(name);
        return value == null || value.isBlank() ? null : value.trim();
    }
}

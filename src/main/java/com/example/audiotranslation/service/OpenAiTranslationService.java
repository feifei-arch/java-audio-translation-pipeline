package com.example.audiotranslation.service;

import com.example.audiotranslation.config.AppConfig;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;

public class OpenAiTranslationService implements TranslationService {
    private final AppConfig config;
    private final HttpClient httpClient = HttpClient.newHttpClient();

    public OpenAiTranslationService(AppConfig config) {
        this.config = config;
    }

    @Override
    public String translate(String text, String sourceLanguage, String targetLanguage) throws Exception {
        System.out.println("[Translation] Using OpenAI-compatible Chat Completions API.");
        System.out.println("[Translation] Model: " + config.openAiModel());
        String prompt = "Translate the following text from " + sourceLanguage + " to " + targetLanguage
                + ". Return only the translated text. Text: " + text;
        String requestJson = "{"
                + "\"model\":\"" + JsonText.escape(config.openAiModel()) + "\","
                + "\"messages\":[{\"role\":\"user\",\"content\":\"" + JsonText.escape(prompt) + "\"}],"
                + "\"temperature\":0"
                + "}";

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(chatCompletionsUrl()))
                .version(HttpClient.Version.HTTP_1_1)
                .header("Authorization", "Bearer " + config.openAiApiKey())
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(requestJson, StandardCharsets.UTF_8))
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            throw new IllegalStateException("OpenAI translation request failed: HTTP " + response.statusCode() + " " + response.body());
        }
        return JsonText.extractStringField(response.body(), "content");
    }

    private String chatCompletionsUrl() {
        String baseUrl = config.openAiBaseUrl();
        String normalizedBaseUrl = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
        if (normalizedBaseUrl.endsWith("/chat/completions")) {
            return normalizedBaseUrl;
        }
        return normalizedBaseUrl + "/chat/completions";
    }
}

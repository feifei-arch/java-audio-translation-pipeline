package com.example.audiotranslation.service;

import com.example.audiotranslation.config.AppConfig;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;

public class HttpTranslationService implements TranslationService {
    private final AppConfig config;
    private final HttpClient httpClient = HttpClient.newHttpClient();

    public HttpTranslationService(AppConfig config) {
        this.config = config;
    }

    @Override
    public String translate(String text, String sourceLanguage, String targetLanguage) throws Exception {
        String provider = config.translationProvider() == null ? "libretranslate" : config.translationProvider().toLowerCase();
        System.out.println("[Translation] Using " + provider + " endpoint: " + config.translationEndpoint());

        String requestJson = switch (provider) {
            case "deepl" -> buildDeepLCompatibleJson(text, sourceLanguage, targetLanguage);
            default -> buildLibreTranslateJson(text, sourceLanguage, targetLanguage);
        };

        HttpRequest.Builder requestBuilder = HttpRequest.newBuilder()
                .uri(URI.create(config.translationEndpoint()))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(requestJson, StandardCharsets.UTF_8));

        if (config.hasTranslateApiKey() && "deepl".equals(provider)) {
            requestBuilder.header("Authorization", "DeepL-Auth-Key " + config.translateApiKey());
        } else if (config.hasTranslateApiKey()) {
            requestBuilder.header("Authorization", "Bearer " + config.translateApiKey());
        }

        HttpResponse<String> response = httpClient.send(requestBuilder.build(), HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            throw new IllegalStateException("Translation request failed: HTTP " + response.statusCode() + " " + response.body());
        }

        return JsonText.extractFirstStringField(response.body(), "translatedText", "translation", "text", "result");
    }

    private String buildLibreTranslateJson(String text, String sourceLanguage, String targetLanguage) {
        String source = "auto".equalsIgnoreCase(sourceLanguage) ? "auto" : sourceLanguage;
        String apiKeyPart = config.hasTranslateApiKey()
                ? ",\"api_key\":\"" + JsonText.escape(config.translateApiKey()) + "\""
                : "";
        return "{"
                + "\"q\":\"" + JsonText.escape(text) + "\","
                + "\"source\":\"" + JsonText.escape(source) + "\","
                + "\"target\":\"" + JsonText.escape(targetLanguage) + "\","
                + "\"format\":\"text\""
                + apiKeyPart
                + "}";
    }

    private String buildDeepLCompatibleJson(String text, String sourceLanguage, String targetLanguage) {
        String sourcePart = "auto".equalsIgnoreCase(sourceLanguage)
                ? ""
                : ",\"source_lang\":\"" + JsonText.escape(sourceLanguage.toUpperCase()) + "\"";
        return "{"
                + "\"text\":[\"" + JsonText.escape(text) + "\"],"
                + "\"target_lang\":\"" + JsonText.escape(targetLanguage.toUpperCase()) + "\""
                + sourcePart
                + "}";
    }
}

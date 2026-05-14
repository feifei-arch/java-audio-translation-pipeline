package com.example.audiotranslation.service;

import com.example.audiotranslation.config.AppConfig;

import java.io.ByteArrayOutputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

public class HttpAsrService implements AsrService {
    private final AppConfig config;
    private final HttpClient httpClient = HttpClient.newHttpClient();

    public HttpAsrService(AppConfig config) {
        this.config = config;
    }

    @Override
    public String transcribe(Path audioPath, String sourceLanguage) throws Exception {
        if (!Files.exists(audioPath)) {
            throw new IllegalArgumentException("Input audio file not found: " + audioPath);
        }

        String provider = config.asrProvider() == null ? "generic" : config.asrProvider().toLowerCase();
        System.out.println("[ASR] Using external ASR endpoint: " + config.asrEndpoint());
        System.out.println("[ASR] Provider: " + provider);
        HttpRequest request = switch (provider) {
            case "json" -> buildJsonRequest(audioPath, sourceLanguage);
            default -> buildMultipartRequest(audioPath, sourceLanguage);
        };

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            throw new IllegalStateException("ASR request failed: HTTP " + response.statusCode() + " " + response.body());
        }
        return JsonText.extractFirstStringField(response.body(), "text", "transcript", "result");
    }

    private HttpRequest buildMultipartRequest(Path audioPath, String sourceLanguage) throws Exception {
        String boundary = "----JavaAudioTranslation" + UUID.randomUUID();
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        writeTextPart(output, boundary, "language", sourceLanguage);
        writeTextPart(output, boundary, "sourceLanguage", sourceLanguage);
        String fileName = safeMultipartFileName(audioPath);
        output.write(("--" + boundary + "\r\n").getBytes(StandardCharsets.UTF_8));
        output.write(("Content-Disposition: form-data; name=\"file\"; filename=\"" + fileName + "\"\r\n").getBytes(StandardCharsets.UTF_8));
        output.write("Content-Type: application/octet-stream\r\n\r\n".getBytes(StandardCharsets.UTF_8));
        output.write(Files.readAllBytes(audioPath));
        output.write("\r\n".getBytes(StandardCharsets.UTF_8));
        output.write(("--" + boundary + "--\r\n").getBytes(StandardCharsets.UTF_8));

        HttpRequest.Builder builder = baseRequestBuilder()
                .header("Content-Type", "multipart/form-data; boundary=" + boundary)
                .POST(HttpRequest.BodyPublishers.ofByteArray(output.toByteArray()));
        return builder.build();
    }

    private HttpRequest buildJsonRequest(Path audioPath, String sourceLanguage) throws Exception {
        String audioBase64 = java.util.Base64.getEncoder().encodeToString(Files.readAllBytes(audioPath));
        String requestJson = "{"
                + "\"fileName\":\"" + JsonText.escape(audioPath.getFileName().toString()) + "\","
                + "\"language\":\"" + JsonText.escape(sourceLanguage) + "\","
                + "\"audioBase64\":\"" + audioBase64 + "\""
                + "}";
        return baseRequestBuilder()
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(requestJson, StandardCharsets.UTF_8))
                .build();
    }

    private HttpRequest.Builder baseRequestBuilder() {
        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create(config.asrEndpoint()))
                .version(HttpClient.Version.HTTP_1_1);
        if (config.asrApiKey() != null && !config.asrApiKey().isBlank()) {
            builder.header("Authorization", "Bearer " + config.asrApiKey());
        }
        return builder;
    }

    private void writeTextPart(ByteArrayOutputStream output, String boundary, String name, String value) throws Exception {
        output.write(("--" + boundary + "\r\n").getBytes(StandardCharsets.UTF_8));
        output.write(("Content-Disposition: form-data; name=\"" + name + "\"\r\n\r\n").getBytes(StandardCharsets.UTF_8));
        output.write(value.getBytes(StandardCharsets.UTF_8));
        output.write("\r\n".getBytes(StandardCharsets.UTF_8));
    }

    private String safeMultipartFileName(Path audioPath) {
        String fileName = audioPath.getFileName().toString();
        int dotIndex = fileName.lastIndexOf('.');
        String extension = dotIndex >= 0 ? fileName.substring(dotIndex) : ".wav";
        if (!extension.matches("\\.[A-Za-z0-9]{1,8}")) {
            extension = ".wav";
        }
        return "audio" + extension.toLowerCase();
    }
}

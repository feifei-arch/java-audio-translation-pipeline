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

public class OpenAiAsrService implements AsrService {
    private final AppConfig config;
    private final HttpClient httpClient = HttpClient.newHttpClient();

    public OpenAiAsrService(AppConfig config) {
        this.config = config;
    }

    @Override
    public String transcribe(Path audioPath, String sourceLanguage) throws Exception {
        if (!Files.exists(audioPath)) {
            throw new IllegalArgumentException("Input audio file not found: " + audioPath);
        }

        System.out.println("[ASR] Using OpenAI Whisper API.");
        String boundary = "----JavaAudioTranslation" + UUID.randomUUID();
        byte[] requestBody = buildMultipartBody(audioPath, sourceLanguage, boundary);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("https://api.openai.com/v1/audio/transcriptions"))
                .header("Authorization", "Bearer " + config.openAiApiKey())
                .header("Content-Type", "multipart/form-data; boundary=" + boundary)
                .POST(HttpRequest.BodyPublishers.ofByteArray(requestBody))
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            throw new IllegalStateException("OpenAI ASR request failed: HTTP " + response.statusCode() + " " + response.body());
        }
        return JsonText.extractStringField(response.body(), "text");
    }

    private byte[] buildMultipartBody(Path audioPath, String sourceLanguage, String boundary) throws Exception {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        writeTextPart(output, boundary, "model", "whisper-1");
        if (!"auto".equalsIgnoreCase(sourceLanguage)) {
            writeTextPart(output, boundary, "language", sourceLanguage);
        }
        String fileName = audioPath.getFileName().toString();
        output.write(("--" + boundary + "\r\n").getBytes(StandardCharsets.UTF_8));
        output.write(("Content-Disposition: form-data; name=\"file\"; filename=\"" + fileName + "\"\r\n").getBytes(StandardCharsets.UTF_8));
        output.write("Content-Type: application/octet-stream\r\n\r\n".getBytes(StandardCharsets.UTF_8));
        output.write(Files.readAllBytes(audioPath));
        output.write("\r\n".getBytes(StandardCharsets.UTF_8));
        output.write(("--" + boundary + "--\r\n").getBytes(StandardCharsets.UTF_8));
        return output.toByteArray();
    }

    private void writeTextPart(ByteArrayOutputStream output, String boundary, String name, String value) throws Exception {
        output.write(("--" + boundary + "\r\n").getBytes(StandardCharsets.UTF_8));
        output.write(("Content-Disposition: form-data; name=\"" + name + "\"\r\n\r\n").getBytes(StandardCharsets.UTF_8));
        output.write(value.getBytes(StandardCharsets.UTF_8));
        output.write("\r\n".getBytes(StandardCharsets.UTF_8));
    }
}

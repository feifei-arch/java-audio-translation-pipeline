package com.example.audiotranslation.service;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class MockTtsService implements TtsService {
    private final Path outputDirectory;

    public MockTtsService(Path outputDirectory) {
        this.outputDirectory = outputDirectory;
    }

    @Override
    public Path synthesize(String text, String targetLanguage) throws Exception {
        System.out.println("[TTS] Using mock TTS. A text file is generated instead of real audio.");
        Files.createDirectories(outputDirectory);
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss"));
        Path outputPath = outputDirectory.resolve("tts-output-" + targetLanguage + "-" + timestamp + ".txt");
        String content = "Mock TTS output\nLanguage: " + targetLanguage + "\nText: " + text + "\n";
        Files.writeString(outputPath, content, StandardCharsets.UTF_8);
        return outputPath.toAbsolutePath();
    }
}

package com.example.audiotranslation.service;

import java.nio.file.Files;
import java.nio.file.Path;

public class MockAsrService implements AsrService {
    @Override
    public String transcribe(Path audioPath, String sourceLanguage) throws Exception {
        if (!Files.exists(audioPath)) {
            System.out.println("[ASR] Input file does not exist. Mock mode will continue for demo purposes.");
        }
        System.out.println("[ASR] OPENAI_API_KEY not found. Using mock ASR.");
        return "你好，这是一个语音翻译流水线演示。";
    }
}

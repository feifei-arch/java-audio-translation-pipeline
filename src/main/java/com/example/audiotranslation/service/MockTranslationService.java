package com.example.audiotranslation.service;

public class MockTranslationService implements TranslationService {
    @Override
    public String translate(String text, String sourceLanguage, String targetLanguage) {
        System.out.println("[Translation] API key not found. Using mock translation.");
        if ("en".equalsIgnoreCase(targetLanguage)) {
            return "Hello, this is a demo of an audio translation pipeline.";
        }
        return "[Mock " + targetLanguage + "] " + text;
    }
}

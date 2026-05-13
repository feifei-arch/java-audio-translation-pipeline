package com.example.audiotranslation.service;

public interface TranslationService {
    String translate(String text, String sourceLanguage, String targetLanguage) throws Exception;
}

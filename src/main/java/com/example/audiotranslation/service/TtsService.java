package com.example.audiotranslation.service;

import java.nio.file.Path;

public interface TtsService {
    Path synthesize(String text, String targetLanguage) throws Exception;
}

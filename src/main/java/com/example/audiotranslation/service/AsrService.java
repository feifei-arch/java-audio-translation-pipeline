package com.example.audiotranslation.service;

import java.nio.file.Path;

public interface AsrService {
    String transcribe(Path audioPath, String sourceLanguage) throws Exception;
}

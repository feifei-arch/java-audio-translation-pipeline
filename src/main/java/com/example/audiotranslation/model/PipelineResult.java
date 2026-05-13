package com.example.audiotranslation.model;

import java.nio.file.Path;

public record PipelineResult(
        Path inputAudioPath,
        String recognizedText,
        String translatedText,
        Path outputAudioPath
) {
}

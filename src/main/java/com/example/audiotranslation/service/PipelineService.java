package com.example.audiotranslation.service;

import com.example.audiotranslation.model.PipelineResult;

import java.nio.file.Path;

public class PipelineService {
    private final AsrService asrService;
    private final TranslationService translationService;
    private final TtsService ttsService;

    public PipelineService(AsrService asrService, TranslationService translationService, TtsService ttsService) {
        this.asrService = asrService;
        this.translationService = translationService;
        this.ttsService = ttsService;
    }

    public PipelineResult run(Path inputAudioPath, String sourceLanguage, String targetLanguage) throws Exception {
        System.out.println("========== Audio Translation Pipeline ==========");
        System.out.println("Input audio path: " + inputAudioPath.toAbsolutePath());
        System.out.println("Source language: " + sourceLanguage);
        System.out.println("Target language: " + targetLanguage);

        String recognizedText = asrService.transcribe(inputAudioPath, sourceLanguage);
        System.out.println("ASR result: " + recognizedText);

        String translatedText = translationService.translate(recognizedText, sourceLanguage, targetLanguage);
        System.out.println("Translation result: " + translatedText);

        Path outputAudioPath = ttsService.synthesize(translatedText, targetLanguage);
        System.out.println("Output audio path: " + outputAudioPath);
        System.out.println("================================================");

        return new PipelineResult(inputAudioPath, recognizedText, translatedText, outputAudioPath);
    }
}

package com.example.audiotranslation;

import com.example.audiotranslation.config.AppConfig;
import com.example.audiotranslation.service.AsrService;
import com.example.audiotranslation.service.HttpAsrService;
import com.example.audiotranslation.service.HttpTranslationService;
import com.example.audiotranslation.service.MockAsrService;
import com.example.audiotranslation.service.MockTranslationService;
import com.example.audiotranslation.service.MockTtsService;
import com.example.audiotranslation.service.OpenAiAsrService;
import com.example.audiotranslation.service.OpenAiTranslationService;
import com.example.audiotranslation.service.PipelineService;
import com.example.audiotranslation.service.TranslationService;
import com.example.audiotranslation.service.TtsService;

import java.nio.file.Path;

public class AudioTranslationApplication {
    public static void main(String[] args) {
        if (args.length < 1) {
            printUsage();
            return;
        }

        Path inputAudioPath = Path.of(args[0]);
        String sourceLanguage = args.length >= 2 ? args[1] : "auto";
        String targetLanguage = args.length >= 3 ? args[2] : "en";

        AppConfig config = AppConfig.fromEnvironment();
        AsrService asrService = createAsrService(config);
        TranslationService translationService = createTranslationService(config);
        TtsService ttsService = new MockTtsService(config.outputDirectory());

        PipelineService pipelineService = new PipelineService(asrService, translationService, ttsService);

        try {
            pipelineService.run(inputAudioPath, sourceLanguage, targetLanguage);
        } catch (Exception exception) {
            System.err.println("Pipeline failed: " + exception.getMessage());
            System.exit(1);
        }
    }

    private static void printUsage() {
        System.out.println("Usage: java -jar app.jar <input-audio-path> [source-language] [target-language]");
        System.out.println("Example: java -jar target/java-audio-translation-pipeline-1.0.0.jar input.mp3 zh en");
    }

    private static AsrService createAsrService(AppConfig config) {
        if (config.hasExternalAsrEndpoint()) {
            return new HttpAsrService(config);
        }
        if (config.hasOpenAiApiKey()) {
            return new OpenAiAsrService(config);
        }
        return new MockAsrService();
    }

    private static TranslationService createTranslationService(AppConfig config) {
        if (config.hasTranslationEndpoint()) {
            return new HttpTranslationService(config);
        }
        if (config.hasOpenAiApiKey()) {
            return new OpenAiTranslationService(config);
        }
        return new MockTranslationService();
    }
}

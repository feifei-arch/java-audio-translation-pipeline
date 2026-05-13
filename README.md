# java-audio-translation-pipeline

本项目是一个基于 Java 的语音翻译流水线 Demo，实现从本地音频输入、语音识别、文本翻译到语音合成输出的完整流程。项目支持 API 模式和 Mock 模式，便于在没有真实 API Key 的情况下完成演示和测试。

## 功能说明

流程：

1. 读取本地音频文件路径，支持 WAV 或 MP3 等常见音频文件。
2. 调用 ASR 服务识别音频内容。
3. 调用翻译服务，将识别文本翻译为目标语言。
4. 调用 TTS 服务生成目标语言输出文件。
5. 在控制台打印输入路径、ASR 结果、翻译结果、输出文件路径。

当前实现支持命令行指定源语言和目标语言：

```bash
java -jar target/java-audio-translation-pipeline-1.0.0.jar input.mp3 zh en
```

## 技术栈

- Java 17
- Maven
- Java HttpClient
- OpenAI Whisper API 预留 ASR 接口
- OpenAI Chat Completions API 预留翻译接口
- Mock ASR / Mock Translation / Mock TTS 回退实现

## 项目结构

```text
java-audio-translation-pipeline/
├── pom.xml
├── README.md
├── .gitignore
└── src/main/java/com/example/audiotranslation/
    ├── AudioTranslationApplication.java
    ├── config/
    │   └── AppConfig.java
    ├── model/
    │   └── PipelineResult.java
    └── service/
        ├── AsrService.java
        ├── TranslationService.java
        ├── TtsService.java
        ├── PipelineService.java
        ├── OpenAiAsrService.java
        ├── OpenAiTranslationService.java
        ├── MockAsrService.java
        ├── MockTranslationService.java
        ├── MockTtsService.java
        └── JsonText.java
```

## 环境变量配置方式

如果配置了 `OPENAI_API_KEY`，项目会优先调用 OpenAI ASR 和翻译接口：

### Windows PowerShell

```powershell
$env:OPENAI_API_KEY="your_openai_api_key"
```

### macOS / Linux

```bash
export OPENAI_API_KEY="your_openai_api_key"
```

可选环境变量：

```bash
TRANSLATE_API_KEY=your_translate_api_key
OUTPUT_DIR=output
```

当前版本的翻译 API 优先使用 `OPENAI_API_KEY`。`TRANSLATE_API_KEY` 作为后续接入 Google Translate 或 DeepL 的预留配置。

## 如何运行

### 1. 编译打包

```bash
mvn clean package
```

### 2. 运行

```bash
java -jar target/java-audio-translation-pipeline-1.0.0.jar <input-audio-path> [source-language] [target-language]
```

参数说明：

- `input-audio-path`：本地音频文件路径。
- `source-language`：源语言，可选，默认 `auto`。
- `target-language`：目标语言，可选，默认 `en`。

## 示例命令

```bash
java -jar target/java-audio-translation-pipeline-1.0.0.jar sample.wav zh en
```

或：

```bash
java -jar target/java-audio-translation-pipeline-1.0.0.jar sample.mp3 auto en
```

运行后控制台会输出类似日志：

```text
========== Audio Translation Pipeline ==========
Input audio path: .../sample.mp3
Source language: zh
Target language: en
ASR result: 你好，这是一个语音翻译流水线演示。
Translation result: Hello, this is a demo of an audio translation pipeline.
Output audio path: .../output/tts-output-en-20260513-120000.txt
================================================
```

## Mock 模式说明

没有配置 `OPENAI_API_KEY` 时，程序不会报错退出，而是自动回退到 Mock 模式：

- Mock ASR：返回示例中文识别文本。
- Mock Translation：如果目标语言是 `en`，返回示例英文翻译；其他语言返回带语言标记的 mock 文本。
- Mock TTS：当前不生成真实音频，而是在 `output/` 目录生成 `.txt` 文件，用于模拟语音合成输出。

这样即使没有任何真实 API Key，也可以完成完整流水线演示。

## GitHub 仓库描述建议

A simple Java audio translation pipeline: audio input ASR translation TTS output.

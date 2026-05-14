# java-audio-translation-pipeline

本项目是一个基于 Java 的语音翻译流水线 Demo，实现从本地音频输入、语音识别、文本翻译到语音合成输出的完整流程。项目支持 API 模式、外部 HTTP 服务模式和 Mock 模式，便于在没有 OpenAI API Key 的情况下完成演示和测试。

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
- 通用 HTTP ASR 接口，支持接入本地 Whisper、Google STT 网关或其他 ASR 服务
- 通用 HTTP 翻译接口，支持接入 LibreTranslate、DeepL 兼容接口或自定义翻译网关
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
        ├── HttpAsrService.java
        ├── HttpTranslationService.java
        ├── MockAsrService.java
        ├── MockTranslationService.java
        ├── MockTtsService.java
        └── JsonText.java
```

## 服务选择逻辑

ASR 优先级：

1. 配置 `ASR_ENDPOINT`：调用外部 ASR HTTP 接口。
2. 配置 `OPENAI_API_KEY`：调用 OpenAI Whisper API。
3. 都没有配置：使用 Mock ASR。

翻译优先级：

1. 配置 `TRANSLATION_ENDPOINT`：调用外部翻译 HTTP 接口。
2. 配置 `OPENAI_API_KEY`：调用 OpenAI 翻译。
3. 都没有配置：使用 Mock Translation。

TTS 当前仍使用 Mock TTS，会在 `output/` 下生成文本文件来模拟语音合成输出。

## 环境变量配置

### OpenAI 模式

```powershell
$env:OPENAI_API_KEY="your_openai_api_key"
```

### 外部 ASR 接口模式

适合没有 OpenAI Key，但可以使用本地 Whisper 服务、Google STT 网关或其他 ASR 服务的情况。

```powershell
$env:ASR_ENDPOINT="http://127.0.0.1:8000/asr"
$env:ASR_PROVIDER="generic"
```

默认 `generic` 模式会发送 `multipart/form-data`：

- `file`：音频文件
- `language`：源语言，例如 `zh`
- `sourceLanguage`：源语言，例如 `zh`

ASR 接口响应 JSON 至少包含以下任意字段之一：

```json
{"text":"识别出的文本"}
```

也支持：

```json
{"transcript":"识别出的文本"}
```

如果你的 ASR 服务需要 Bearer Token：

```powershell
$env:ASR_API_KEY="your_asr_api_key"
```

如果你的 ASR 服务只接受 JSON + Base64 音频：

```powershell
$env:ASR_PROVIDER="json"
$env:ASR_ENDPOINT="http://127.0.0.1:8000/asr"
```

JSON 请求体格式：

```json
{
  "fileName": "sample.mp3",
  "language": "zh",
  "audioBase64": "..."
}
```

### 外部翻译接口模式

推荐没有 OpenAI Key 时使用 LibreTranslate 或你自己的翻译网关：

```powershell
$env:TRANSLATION_PROVIDER="libretranslate"
$env:TRANSLATION_ENDPOINT="http://127.0.0.1:5000/translate"
```

LibreTranslate 兼容请求体：

```json
{
  "q": "你好",
  "source": "zh",
  "target": "en",
  "format": "text"
}
```

翻译接口响应 JSON 至少包含以下任意字段之一：

```json
{"translatedText":"Hello"}
```

也支持：

```json
{"translation":"Hello"}
{"text":"Hello"}
{"result":"Hello"}
```

DeepL 兼容模式：

```powershell
$env:TRANSLATION_PROVIDER="deepl"
$env:TRANSLATION_ENDPOINT="https://api-free.deepl.com/v2/translate"
$env:TRANSLATE_API_KEY="your_translate_api_key"
```

## 如何运行

### 1. 编译打包

```bash
mvn clean package
```

### 2. 启动本地 Whisper ASR 服务

项目已内置一个本地 Whisper ASR 服务目录：

```text
tools/local-asr-server
```

首次运行需要 Python 3.10+，并会下载 Whisper 模型：

```powershell
cd E:\JavaProjects\java-audio-translation-pipeline\tools\local-asr-server
E:\Python312\python.exe -m venv .venv
.\.venv\Scripts\Activate.ps1
pip install -r requirements.txt
python asr_server.py
```

默认服务地址：

```text
http://127.0.0.1:8000/asr
```

健康检查：

```powershell
curl http://127.0.0.1:8000/health
```

### 3. Mock 模式运行

```bash
java -jar target/java-audio-translation-pipeline-1.0.0.jar sample.mp3 zh en
```

### 4. 本地 Whisper ASR + 外部翻译接口运行

```powershell
$env:ASR_ENDPOINT="http://127.0.0.1:8000/asr"
$env:ASR_PROVIDER="generic"
$env:TRANSLATION_ENDPOINT="http://127.0.0.1:5000/translate"
$env:TRANSLATION_PROVIDER="libretranslate"
java -jar target/java-audio-translation-pipeline-1.0.0.jar sample.mp3 zh en
```

如果 multipart 上传在当前 Java 环境中失败，可以改用本地 ASR 服务的 JSON 端点：

```powershell
$env:ASR_ENDPOINT="http://127.0.0.1:8000/asr-json"
$env:ASR_PROVIDER="json"
java -jar target/java-audio-translation-pipeline-1.0.0.jar sample.mp3 zh en
```

运行后控制台会输出：

```text
========== Audio Translation Pipeline ==========
Input audio path: .../sample.mp3
Source language: zh
Target language: en
[ASR] Using external ASR endpoint: http://127.0.0.1:8000/asr
ASR result: 你好，这是一个语音翻译流水线演示。
[Translation] Using libretranslate endpoint: http://127.0.0.1:5000/translate
Translation result: Hello, this is a demo of an audio translation pipeline.
Output audio path: .../output/tts-output-en-20260513-120000.txt
================================================
```

## Mock 模式说明

没有配置 `ASR_ENDPOINT`、`TRANSLATION_ENDPOINT`、`OPENAI_API_KEY` 时，程序不会报错退出，而是自动回退到 Mock 模式：

- Mock ASR：返回示例中文识别文本。
- Mock Translation：如果目标语言是 `en`，返回示例英文翻译；其他语言返回带语言标记的 mock 文本。
- Mock TTS：当前不生成真实音频，而是在 `output/` 目录生成 `.txt` 文件，用于模拟语音合成输出。

这样即使没有任何真实 API Key，也可以完成完整流水线演示。

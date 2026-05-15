# java-audio-translation-pipeline

本项目是一个基于 Java 的语音翻译流水线 Demo，实现从本地音频或视频输入、语音识别、文本翻译到语音合成输出的完整流程。

当前版本已支持：

- 本地 Whisper ASR 服务真实识别音频内容
- GitHub Models / OpenAI-compatible API 进行文本翻译
- Mock TTS 生成目标语言输出文件
- 命令行指定源语言和目标语言
- 没有 API Key 时自动回退到 Mock 模式

## 功能流程

```text
本地音频/视频文件
-> ASR 语音识别
-> 文本翻译
-> TTS 语音合成
-> 输出目标语言文件
```

示例：

```powershell
java -jar target\java-audio-translation-pipeline-1.0.0.jar "D:\Captures\demo.mp4" zh en
```

参数说明：

- 第 1 个参数：本地音频或视频文件路径，例如 `sample.wav`、`sample.mp3`、`demo.mp4`
- 第 2 个参数：源语言，例如 `zh`
- 第 3 个参数：目标语言，例如 `en`

## 技术栈

- Java 17
- Maven
- Java HttpClient
- Python 3.12
- FastAPI
- faster-whisper
- GitHub Models / OpenAI-compatible Chat Completions API
- Mock TTS

## 项目结构

```text
java-audio-translation-pipeline/
├── pom.xml
├── README.md
├── src/main/java/com/example/audiotranslation/
│   ├── AudioTranslationApplication.java
│   ├── config/
│   │   └── AppConfig.java
│   ├── model/
│   │   └── PipelineResult.java
│   └── service/
│       ├── AsrService.java
│       ├── TranslationService.java
│       ├── TtsService.java
│       ├── PipelineService.java
│       ├── OpenAiAsrService.java
│       ├── OpenAiTranslationService.java
│       ├── HttpAsrService.java
│       ├── HttpTranslationService.java
│       ├── MockAsrService.java
│       ├── MockTranslationService.java
│       ├── MockTtsService.java
│       └── JsonText.java
└── tools/local-asr-server/
    ├── asr_server.py
    ├── requirements.txt
    ├── start-asr-server.ps1
    └── README.md
```

## 服务选择逻辑

ASR 优先级：

1. 配置 `ASR_ENDPOINT`：调用外部 ASR HTTP 接口。本项目内置本地 Whisper ASR 服务。
2. 配置 `OPENAI_API_KEY`：预留 OpenAI Whisper API。
3. 都没有配置：使用 Mock ASR。

翻译优先级：

1. 配置 `TRANSLATION_ENDPOINT`：调用外部翻译 HTTP 接口。
2. 配置 `OPENAI_API_KEY`：调用 OpenAI-compatible Chat Completions API。
3. 都没有配置：使用 Mock Translation。

TTS 当前使用 Mock TTS，会在 `output/` 目录生成 `.txt` 文件，用于模拟目标语言音频输出。

## 环境准备

### Java 和 Maven

本项目使用 Java 17 和 Maven。

本机测试使用：

```powershell
E:\Maven\apache-maven-3.9.9\bin\mvn.cmd clean package
```

### Python Whisper ASR

本项目内置本地 ASR 服务：

```text
tools/local-asr-server
```

如果是第一次运行，需要安装依赖：

```powershell
cd E:\JavaProjects\java-audio-translation-pipeline\tools\local-asr-server
E:\Python312\python.exe -m venv .venv
.\.venv\Scripts\Activate.ps1
pip install -r requirements.txt
```

如果已经安装过依赖，直接启动服务：

```powershell
cd E:\JavaProjects\java-audio-translation-pipeline\tools\local-asr-server
.\.venv\Scripts\python.exe asr_server.py
```

启动成功后会看到：

```text
Uvicorn running on http://127.0.0.1:8000
```

健康检查：

```powershell
curl http://127.0.0.1:8000/health
```

期望返回：

```json
{"status":"ok"}
```

如果启动时报端口占用：

```text
[WinError 10048] address already in use
```

说明 ASR 服务已经在运行。可以直接健康检查，或停止旧进程：

```powershell
netstat -ano | findstr :8000
Stop-Process -Id <PID> -Force
```

## 完整运行步骤

### 1. 打包 Java 项目

```powershell
cd E:\JavaProjects\java-audio-translation-pipeline
E:\Maven\apache-maven-3.9.9\bin\mvn.cmd clean package
```

### 2. 启动本地 Whisper ASR 服务

打开第一个 PowerShell：

```powershell
cd E:\JavaProjects\java-audio-translation-pipeline\tools\local-asr-server
.\.venv\Scripts\python.exe asr_server.py
```

保持这个窗口不要关闭。

### 3. 配置翻译 API

打开第二个 PowerShell：

```powershell
cd E:\JavaProjects\java-audio-translation-pipeline

$env:ASR_ENDPOINT="http://127.0.0.1:8000/asr-json"
$env:ASR_PROVIDER="json"

$env:OPENAI_API_KEY="your_github_pat_or_openai_key"
$env:OPENAI_BASE_URL="https://models.github.ai/inference"
$env:OPENAI_MODEL="openai/gpt-4.1"

$env:TRANSLATION_ENDPOINT=""
```

说明：

- `OPENAI_API_KEY` 不要写入代码，也不要提交到 GitHub。
- 使用 GitHub Models 时，`OPENAI_BASE_URL` 配置为 `https://models.github.ai/inference`。
- GitHub Models 可用于文本翻译；真实 ASR 由本地 Whisper 服务完成。

### 4. 运行语音翻译流水线

示例测试文件：

```text
D:\Captures\设置 2026-05-14 11-03-01.mp4
```

运行命令：

```powershell
java -jar target\java-audio-translation-pipeline-1.0.0.jar "D:\Captures\设置 2026-05-14 11-03-01.mp4" zh en
```

## 已验证运行结果

本地测试环境：

- ASR：本地 Whisper ASR，端点 `http://127.0.0.1:8000/asr-json`
- 翻译：GitHub Models OpenAI-compatible API
- 模型：`openai/gpt-4.1`
- TTS：Mock TTS
- 输入文件：`D:\Captures\设置 2026-05-14 11-03-01.mp4`
- 源语言：`zh`
- 目标语言：`en`

实际运行日志：

```text
========== Audio Translation Pipeline ==========
Input audio path: D:\Captures\设置 2026-05-14 11-03-01.mp4
Source language: zh
Target language: en
[ASR] Using external ASR endpoint: http://127.0.0.1:8000/asr-json
[ASR] Provider: json
ASR result: 你好,你好,我是王菲,我是王菲
[Translation] Using OpenAI-compatible Chat Completions API.
[Translation] Model: openai/gpt-4.1
Translation result: Hello, hello, I am Wang Fei, I am Wang Fei.
[TTS] Using mock TTS. A text file is generated instead of real audio.
Output audio path: E:\JavaProjects\java-audio-translation-pipeline\output\tts-output-en-20260515-153518.txt
================================================
```

输出文件内容示例：

```text
Mock TTS output
Language: en
Text: Hello, hello, I am Wang Fei, I am Wang Fei.
```

## Mock 模式

如果不配置任何 API 或本地服务，项目仍然可以运行：

```powershell
java -jar target\java-audio-translation-pipeline-1.0.0.jar sample.mp3 zh en
```

Mock 行为：

- Mock ASR：返回示例中文识别文本
- Mock Translation：返回示例英文翻译
- Mock TTS：在 `output/` 目录生成 `.txt` 文件

## 常见问题

### Input audio file not found

说明传入的文件路径不存在。路径包含空格或中文时必须加引号：

```powershell
java -jar target\java-audio-translation-pipeline-1.0.0.jar "D:\Captures\demo.mp4" zh en
```

### 8000 端口占用

说明本地 ASR 服务已经启动，或者有其他进程占用端口：

```powershell
netstat -ano | findstr :8000
Stop-Process -Id <PID> -Force
```

### 不要提交 API Key

`OPENAI_API_KEY` 只通过环境变量配置，不应写入源码、README 或 Git 提交。

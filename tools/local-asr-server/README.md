# Local Whisper ASR Server

This folder contains a small local ASR service for the Java audio translation pipeline. It exposes:

```text
POST http://127.0.0.1:8000/asr
```

The Java app sends `multipart/form-data` with:

- `file`: audio file
- `language`: source language, for example `zh`, `en`, or `auto`

The server returns:

```json
{"text":"recognized text","language":"zh"}
```

It also exposes a JSON endpoint:

```text
POST http://127.0.0.1:8000/asr-json
```

The JSON endpoint accepts:

```json
{
  "fileName": "sample.mp4",
  "language": "zh",
  "audioBase64": "..."
}
```

## Requirements

- Python 3.10+
- FFmpeg available in `PATH`
- Internet access for the first model download

If MP3 decoding fails, install FFmpeg first or test with WAV.

## Start On Windows

```powershell
cd E:\JavaProjects\java-audio-translation-pipeline\tools\local-asr-server
E:\Python312\python.exe -m venv .venv
.\.venv\Scripts\Activate.ps1
pip install -r requirements.txt
python asr_server.py
```

Or run:

```powershell
.\start-asr-server.ps1
```

## Model Options

Default model is `base`, CPU mode, int8 compute.

```powershell
$env:WHISPER_MODEL="base"
$env:WHISPER_DEVICE="cpu"
$env:WHISPER_COMPUTE_TYPE="int8"
python asr_server.py
```

For faster but larger recognition, use:

```powershell
$env:WHISPER_MODEL="small"
```

## Test Health

```powershell
curl http://127.0.0.1:8000/health
```

Expected response:

```json
{"status":"ok"}
```

## Use From Java App

Keep this ASR server running, then open another terminal:

```powershell
cd E:\JavaProjects\java-audio-translation-pipeline
$env:ASR_ENDPOINT="http://127.0.0.1:8000/asr"
$env:ASR_PROVIDER="generic"
java -jar target\java-audio-translation-pipeline-1.0.0.jar sample.wav zh en
```

If multipart upload fails in your Java runtime, use the JSON endpoint:

```powershell
$env:ASR_ENDPOINT="http://127.0.0.1:8000/asr-json"
$env:ASR_PROVIDER="json"
java -jar target\java-audio-translation-pipeline-1.0.0.jar sample.wav zh en
```

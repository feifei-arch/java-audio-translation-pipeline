import os
import tempfile
import base64
from pathlib import Path
from typing import Optional

import uvicorn
from fastapi import FastAPI, File, Form, HTTPException, UploadFile
from pydantic import BaseModel
from faster_whisper import WhisperModel


app = FastAPI(title="Local Whisper ASR Server")

_model: Optional[WhisperModel] = None


class JsonAsrRequest(BaseModel):
    fileName: str = "audio.wav"
    language: str = "auto"
    audioBase64: str


def get_model() -> WhisperModel:
    global _model
    if _model is None:
        model_name = os.getenv("WHISPER_MODEL", "base")
        device = os.getenv("WHISPER_DEVICE", "cpu")
        compute_type = os.getenv("WHISPER_COMPUTE_TYPE", "int8")
        print(f"Loading Whisper model: model={model_name}, device={device}, compute_type={compute_type}")
        _model = WhisperModel(model_name, device=device, compute_type=compute_type)
    return _model


@app.get("/health")
def health() -> dict[str, str]:
    return {"status": "ok"}


@app.post("/asr")
async def transcribe(
    file: UploadFile = File(...),
    language: str = Form("auto"),
) -> dict[str, str]:
    suffix = Path(file.filename or "audio.wav").suffix or ".wav"
    temp_path = None

    try:
        with tempfile.NamedTemporaryFile(delete=False, suffix=suffix) as temp_file:
            temp_file.write(await file.read())
            temp_path = temp_file.name

        model = get_model()
        whisper_language = None if language.lower() == "auto" else language
        segments, info = model.transcribe(temp_path, language=whisper_language)
        text = "".join(segment.text for segment in segments).strip()

        return {
            "text": text,
            "language": info.language or language,
        }
    except Exception as exception:
        raise HTTPException(status_code=500, detail=str(exception)) from exception
    finally:
        if temp_path and os.path.exists(temp_path):
            os.remove(temp_path)


@app.post("/asr-json")
async def transcribe_json(request: JsonAsrRequest) -> dict[str, str]:
    suffix = Path(request.fileName or "audio.wav").suffix or ".wav"
    temp_path = None

    try:
        with tempfile.NamedTemporaryFile(delete=False, suffix=suffix) as temp_file:
            temp_file.write(base64.b64decode(request.audioBase64))
            temp_path = temp_file.name

        model = get_model()
        whisper_language = None if request.language.lower() == "auto" else request.language
        segments, info = model.transcribe(temp_path, language=whisper_language)
        text = "".join(segment.text for segment in segments).strip()

        return {
            "text": text,
            "language": info.language or request.language,
        }
    except Exception as exception:
        raise HTTPException(status_code=500, detail=str(exception)) from exception
    finally:
        if temp_path and os.path.exists(temp_path):
            os.remove(temp_path)


if __name__ == "__main__":
    host = os.getenv("ASR_HOST", "127.0.0.1")
    port = int(os.getenv("ASR_PORT", "8000"))
    uvicorn.run(app, host=host, port=port)

$ErrorActionPreference = "Stop"

$python = "E:\Python312\python.exe"
if (-not (Test-Path $python)) {
    throw "Python not found at $python. Please install Python 3.12 to E:\Python312 first."
}

if (-not (Test-Path ".venv")) {
    & $python -m venv .venv
}

.\.venv\Scripts\Activate.ps1
python -m pip install --upgrade pip
pip install -r requirements.txt
python asr_server.py

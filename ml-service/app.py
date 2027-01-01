import os
import certifi
os.environ.setdefault("SSL_CERT_FILE", certifi.where())
import tempfile
import csv
import math
from pathlib import Path
import numpy as np
import tensorflow as tf
import tensorflow_hub as hub
from fastapi import FastAPI, File, HTTPException, UploadFile
from scipy.io import wavfile
from scipy.signal import resample_poly
from starlette.concurrency import run_in_threadpool

app = FastAPI(title="Sound Map YAMNet Analysis")
model = None
labels = None

def load_model():
    global model, labels
    if model is None:
        model = hub.load("https://tfhub.dev/google/yamnet/1")
        class_map = model.class_map_path().numpy().decode("utf-8")
        with open(class_map, encoding="utf-8", newline="") as file:
            labels = [row["display_name"] for row in csv.DictReader(file)]
    return model, labels

def mono_16k(path: str):
    rate, samples = wavfile.read(path)
    original_type = samples.dtype
    samples = samples.astype(np.float32)
    if samples.ndim > 1:
        samples = samples.mean(axis=1)
    if np.issubdtype(original_type, np.integer):
        info = np.iinfo(original_type)
        if info.min == 0:
            samples = (samples - (info.max + 1) / 2) / ((info.max + 1) / 2)
        else:
            samples /= max(abs(info.min), abs(info.max))
    if rate != 16000:
        divisor = math.gcd(rate, 16000)
        samples = resample_poly(samples, 16000 // divisor, rate // divisor).astype(np.float32)
    if samples.size == 0:
        raise ValueError("Ses kaydı boş.")
    return samples

@app.get("/health")
def health():
    return {"status": "ok", "model_loaded": model is not None}

@app.post("/analyze")
async def analyze(audio: UploadFile = File(...)):
    if audio.content_type not in ("audio/wav", "audio/x-wav", "audio/wave"):
        raise HTTPException(415, "YAMNet servisi WAV formatı bekler.")
    with tempfile.NamedTemporaryFile(suffix=".wav", delete=False) as tmp:
        tmp.write(await audio.read())
        path = tmp.name
    try:
        return await run_in_threadpool(classify, path)
    finally:
        os.unlink(path)

def classify(path: str):
    yamnet, names = load_model()
    scores, _, _ = yamnet(mono_16k(path))
    mean_scores = tf.reduce_mean(scores, axis=0).numpy()
    index = int(np.argmax(mean_scores))
    return {"label": names[index], "confidence": float(mean_scores[index])}

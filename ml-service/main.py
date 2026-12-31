"""ML risk service. Run: python -m uvicorn main:app --port 8002"""
import os
import joblib
import pandas as pd
from fastapi import FastAPI
from pydantic import BaseModel
from train import FEATURES, train

if not os.path.exists("models.joblib"):
    train()
models = joblib.load("models.joblib")
app = FastAPI(title="Fraud ML Service")

class Txn(BaseModel):
    amount: float
    hour: int
    txnCount10m: int
    failedAttempts30m: int
    amountRatio: float
    locationAnomaly: int
    avgAmount: float

@app.get("/health")
def health():
    return {"status": "ok"}

@app.post("/predict")
def predict(t: Txn):
    x = pd.DataFrame([t.model_dump()])[FEATURES]
    score = int(round(models["rf"].predict_proba(x)[0][1] * 100))   # Random Forest fraud probability
    anomaly = bool(models["iso"].predict(x)[0] == -1)               # Isolation Forest outlier flag
    return {"score": score, "anomaly": anomaly, "model": "RandomForest+IsolationForest"}

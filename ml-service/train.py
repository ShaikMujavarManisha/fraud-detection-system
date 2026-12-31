"""Trains the fraud models on SYNTHETIC data (no real banking data). Run: python train.py"""
import joblib
import numpy as np
import pandas as pd
from sklearn.ensemble import IsolationForest, RandomForestClassifier
from sklearn.metrics import classification_report
from sklearn.model_selection import train_test_split

FEATURES = ["amount", "hour", "txnCount10m", "failedAttempts30m", "amountRatio", "locationAnomaly", "avgAmount"]

def make_data(n=20000, fraud_rate=0.04, seed=42):
    rng = np.random.default_rng(seed)
    y = (rng.random(n) < fraud_rate).astype(int)
    avg = np.clip(rng.lognormal(7.0, 0.6, n), 200, 6000)               # customer's usual spend
    # legitimate behaviour
    amount = np.clip(avg * rng.normal(1.0, 0.45, n), 50, None)
    hour = np.clip(rng.normal(15, 4, n), 6, 23).astype(int)
    cnt = rng.integers(1, 3, n); failed = (rng.random(n) < 0.05).astype(int)
    loc = (rng.random(n) < 0.05).astype(int)
    # fraudulent behaviour overrides
    f = y == 1; k = f.sum()
    big = rng.random(k) < 0.7
    amount[f] = np.where(big, rng.uniform(20000, 150000, k), amount[f] * rng.uniform(2, 6, k))
    hour[f] = np.where(rng.random(k) < 0.5, rng.integers(0, 5, k), hour[f])
    cnt[f] = np.where(rng.random(k) < 0.5, rng.integers(3, 11, k), cnt[f])
    failed[f] = np.where(rng.random(k) < 0.5, rng.integers(1, 7, k), failed[f])
    loc[f] = (rng.random(k) < 0.7).astype(int)
    ratio = amount / avg
    return pd.DataFrame({"amount": amount, "hour": hour, "txnCount10m": cnt, "failedAttempts30m": failed,
                         "amountRatio": ratio, "locationAnomaly": loc, "avgAmount": avg}), y

def train():
    X, y = make_data()
    Xtr, Xte, ytr, yte = train_test_split(X, y, test_size=0.25, stratify=y, random_state=1)
    rf = RandomForestClassifier(n_estimators=200, max_depth=10, class_weight="balanced", random_state=1, n_jobs=-1).fit(Xtr, ytr)
    print(classification_report(yte, rf.predict(Xte), target_names=["normal", "fraud"]))
    iso = IsolationForest(n_estimators=200, contamination=0.04, random_state=1).fit(Xtr[ytr == 0])  # learns "normal" only (unlabelled style)
    joblib.dump({"rf": rf, "iso": iso}, "models.joblib")
    print("Saved models.joblib")

if __name__ == "__main__":
    train()

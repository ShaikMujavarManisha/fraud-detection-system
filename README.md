# Fraud Detection System

Angular + Spring Boot (JWT) + MySQL + Python ML service (scikit-learn). Uses **synthetic** data only.

Ports: backend **8081**, ML service **8002**, Angular **4200** (so it can run beside the Resume Analyzer project, which uses 8080/8001).

## 1. Backend (Java 17, Maven, MySQL running)
```
cd backend
# set DB_PASSWORD if your MySQL root password is not "root"
mvn spring-boot:run
```
Database `fraud_db` and all tables are created automatically.
Seeded staff: **admin@fraud.com / Admin@123**, **analyst@fraud.com / Analyst@123** (change them!). Customers self-register.

## 2. ML service (optional - without it the system runs on rules only)
```
cd ml-service
pip install -r requirements.txt
python -m uvicorn main:app --port 8002
```
First start trains the models on synthetic data (a few seconds). Then restart the backend with:
```
PowerShell:  $env:ML_SERVICE_URL="http://localhost:8002"; mvn spring-boot:run
Mac/Linux:   ML_SERVICE_URL=http://localhost:8002 mvn spring-boot:run
```

## 3. Frontend (Angular 18)
```
npx @angular/cli@18 new frontend --routing=false --style=css --skip-git
# Windows PowerShell
Copy-Item -Recurse -Force frontend-src\app\* frontend\src\app\
Copy-Item -Force frontend-src\styles.css frontend\src\styles.css
# Mac/Linux:  cp -r frontend-src/app/* frontend/src/app/ && cp frontend-src/styles.css frontend/src/styles.css
cd frontend && ng serve        # or: npx ng serve
```
Open http://localhost:4200

## Test scenarios (register a customer, home city Hyderabad)
1. **Normal:** 4 transactions of ₹500-2000 in Hyderabad -> NORMAL.
2. **High amount + deviation:** then ₹80,000 -> amount rule (+30) and 5x-average rule (+30) = 60 -> FLAGGED.
3. **Location anomaly:** ₹3000 in "Moscow" -> +30 (flagged by ML too if the ML service is on).
4. **Frequency:** submit 6 transactions within 10 minutes -> +25.
5. **Repeated failures:** tick "Simulate a failed attempt" 3 times, then a normal one -> +25.
Log in as analyst: open the alert, read the reasons, add notes, record an outcome, then close the alert.
(Closing requires an outcome of CONFIRMED_FRAUD or FALSE_POSITIVE first.)

## How detection works
- **Rules (transparent):** amount > threshold +30, amount >= 5x the account's average +30, > 5 txns in 10 min +25, new location +30, >= 3 failures in 30 min +25 (capped at 100).
- **ML:** Random Forest fraud probability (0-100) plus an Isolation Forest outlier flag, trained on synthetic data.
- **Final score = max(rule, ML).** Score >= 60 -> FLAGGED for human review (never auto-declared fraud). Levels: LOW <30, MEDIUM <60, HIGH <80, CRITICAL.
- If the ML service is down, the backend logs it and continues with rules only.
- Customers never see risk scores; only "under review".

## Interview points
Rule-based vs ML (explainable & cold-start vs adaptive); supervised (Random Forest, needs labels) vs unsupervised (Isolation Forest); why synthetic data and why 99% accuracy here is NOT realistic (the generator is easy to separate - real data needs calibration and precision/recall focus); JWT roles; Spring Boot <-> Python over REST with fallback.

# Run in VS Code (Windows PowerShell)

Needs: JDK 17, Maven, MySQL 8 (running), Python 3, Node.js 22.
The `frontend` folder is already set up: you do not need `ng new` or to copy any files.
Use three terminals, each starting in this folder.

## 1. ML service
    cd ml-service
    python -m venv .venv
    .venv\Scripts\python.exe -m pip install -r requirements.txt
    .venv\Scripts\python.exe -m uvicorn main:app --port 8002

## 2. Backend
    cd backend
    $env:DB_PASSWORD="your_mysql_password"
    $env:ML_SERVICE_URL="http://localhost:8002"
    mvn spring-boot:run

## 3. Frontend
    cd frontend
    npm.cmd install
    npx.cmd ng serve

Open http://localhost:4200

Demo logins: admin@fraud.com / Admin@123, analyst@fraud.com / Analyst@123.
See README.md for test scenarios.

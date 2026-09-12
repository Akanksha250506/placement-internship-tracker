# Placement & Internship Tracker

A full-stack web application to streamline campus placements for students, TPOs/Admins, and companies — with an integrated ATS-friendly Resume Maker.

**Tech Stack:** React (Hooks) · Spring Boot · MySQL

---

## Prerequisites

Before you start, install these on your machine:

- **Java 17** — [Download](https://adoptium.net/)
- **Node.js (LTS)** — [Download](https://nodejs.org/)
- **MySQL Server + MySQL Workbench** — [Download](https://dev.mysql.com/downloads/installer/)
- **Git** — [Download](https://git-scm.com/downloads)
- **VS Code** (recommended) — [Download](https://code.visualstudio.com/)

Verify installs by running these in your terminal:

java -version
node -v
npm -v
git --version

---

## Getting Started

### 1. Clone the repo

git clone https://github.com/Akanksha250506/placement-internship-tracker.git
cd placement-internship-tracker

### 2. Set up the database
1. Open MySQL Workbench, connect to your local server.
2. Create a schema named exactly: `placement_tracker_db`

### 3. Set up the backend
cd Backend

- Copy `src/main/resources/application.properties.example` and rename the copy to `application.properties`
- Open `application.properties` and replace `YOUR_PASSWORD_HERE` with your own local MySQL root password
- **Never commit your real `application.properties`** — it's already in `.gitignore`

Run the backend:

./mvnw spring-boot:run

Backend runs at `http://localhost:8080`

### 4. Set up the frontend

cd Frontend
npm install
npm run dev

Frontend runs at `http://localhost:5173`
---

## Branching Workflow (Read Before Pushing!)

🚫 **Never push directly to `main`** — it's protected and requires a Pull Request.

1. Create your own branch before starting work:

git checkout -b feature/your-feature-name

2. Make your changes, then commit and push your branch:

git add .
git commit -m "Describe your change"
git push -u origin feature/your-feature-name

3. Go to GitHub → open a **Pull Request** from your branch into `main`
4. Wait for review/approval before it gets merged

---

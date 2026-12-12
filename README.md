🏥 Doctor Queue Tracker
QueueCare --- Smarter Healthcare, Less Waiting.
A full-stack clinic queue management application that helps patients
book queue tokens and enables clinic staff to manage patient queues.
🌐 Live Demo
Frontend: https://doctor-queue-tracker.onrender.com
Backend: https://doctor-queue-backend-42jn.onrender.com
GitHub: https://github.com/Mannat30/doctor-queue-tracker
✨ Features
Patient registration and login
JWT-based authentication
Patient token booking and confirmation
Patient queue and list management
Receptionist dashboard
Clinic dashboard
Role-based access control
📸 Application Screenshots
The screenshots below are stored in the root of this GitHub repository.
Login Page
![QueueCare Login](./Loginnnn.png)
Patient Dashboard
![Patient Dashboard](./Patient%20dasboarded.png)
Patient Token Booking
![Patient Token Booking](./Patient%20booking%20token.png)
Token Confirmation
![Patient Token Confirmed](./Patient%20token%20confirmed.png)
Receptionist Dashboard
![Receptionist Dashboard](./Reciptionshit%20dashboard.png)
Patient Queue List
![Patient List](./Patient%20list%20to%20receptionshit.png)
Clinic Dashboard
![Clinic Dashboard](./Clinic%20dashboarded.png)
🛠️ Tech Stack
Frontend: React 19, Vite, JavaScript, Tailwind CSS, Axios, React
Router
Backend: Java 17, Spring Boot 3.5.4, Spring Security, JWT, Spring
Data JPA, Hibernate, Maven
Database: PostgreSQL, Neon
Deployment & Tools: Render, Docker, Docker Compose, GitHub Actions,
Git, GitHub
🏗️ Application Architecture
``` text
Patient / Receptionist
        |
        v
 React Frontend (Vite)
        |
      Axios
        |
        v
 Spring Boot REST API
        |
  Spring Security + JWT
        |
        v
 Spring Data JPA / Hibernate
        |
        v
 PostgreSQL (Neon)
```
📂 Project Structure
``` text
doctor-queue-tracker/
├── src/                       # Spring Boot backend
├── frontend/                  # React frontend
├── .github/workflows/         # GitHub Actions CI
├── Dockerfile
├── docker-compose.yml
├── pom.xml
├── mvnw
├── mvnw.cmd
└── README.md
```
⚙️ Run Locally
Prerequisites
Java 17
Node.js 20+
PostgreSQL
Git
1. Clone the repository
``` bash
git clone https://github.com/Mannat30/doctor-queue-tracker.git
cd doctor-queue-tracker
```
2. Configure and run the backend
Set these environment variables locally. Use your own values and never
commit real credentials.
``` env
DB_PASSWORD=your_database_password
JWT_SECRET=your_jwt_secret
```
On Windows PowerShell:
``` powershell
.\mvnw.cmd spring-boot:run
```
The backend uses port `8080` by default.
3. Configure and run the frontend
``` bash
cd frontend
npm install
```
Create `frontend/.env`:
``` env
VITE_API_URL=http://localhost:8080/api/v1
```
Start the frontend:
``` bash
npm run dev
```
Vite prints the local URL in the terminal (commonly
`http://localhost:5173`).
🐳 Run with Docker
From the repository root:
``` bash
docker compose up -d --build
```
Check running containers:
``` bash
docker compose ps
```
Stop containers without deleting the database volume:
``` bash
docker compose down
```
🚀 Deployment
Component                   Platform
---
React frontend              Render Static Site
Spring Boot backend         Render Web Service
PostgreSQL database         Neon
CI build and verification   GitHub Actions
🔐 Security
Password hashing with BCrypt
JWT-based authentication
Spring Security
CORS configured for frontend-backend communication
Secrets supplied through environment variables
👩‍💻 Author
Mannat Sharma
GitHub: @Mannat30
---
If you find this project useful, consider giving the repository a ⭐.

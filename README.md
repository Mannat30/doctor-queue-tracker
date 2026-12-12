
# 🏥 Doctor Queue Tracker — QueueCare

**Less Waiting. More Caring.**

Doctor Queue Tracker is a full-stack web application designed to simplify clinic queue management. It helps clinics manage patient registrations, appointments, token generation, and patient queues through dedicated dashboards for administrators, receptionists, and patients.

🔗 **Live Demo:** [QueueCare – Doctor Queue Tracker](https://doctor-queue-tracker.onrender.com)

---

## 📸 Screenshots

### 🔐 Login Page
![Login Page](Loginnnn.png)

### 🏥 Clinic Dashboard
![Clinic Dashboard](Clinic%20dashboarded.png)

### 👨‍⚕️ Receptionist Dashboard
![Receptionist Dashboard](Reciptionshit%20dashboarded.png)

### 👤 Patient Dashboard
![Patient Dashboard](Patient%20dasboarded.png)

### 📋 Patient List – Receptionist
![Patient List](Patient%20list%20to%20reciptionshit.png)

### 🎫 Patient Booking Token
![Patient Booking Token](Patient%20booking%20token.png)

### ✅ Patient Token Confirmation
![Patient Token Confirmation](Patient%20token%20confirmed.png)

---

## ✨ Features

- **User Authentication:** Secure login and registration using JWT authentication.
- **Role-Based Access:** Separate access for Admin, Receptionist, and Patient.
- **Clinic Dashboard:** Manage and monitor clinic operations.
- **Patient Management:** Register and manage patient information.
- **Token Booking:** Generate queue tokens for patient visits.
- **Queue Management:** Track patient queues and booking status.
- **Patient Dashboard:** Allow patients to view their booking information.
- **Receptionist Dashboard:** Manage patient lists and queue operations.
- **Database Integration:** Store application data using PostgreSQL.

---

## 🛠️ Tech Stack

| Category | Technologies |
|---|---|
| Frontend | React 19, JavaScript, Tailwind CSS |
| Backend | Java 17, Spring Boot 3.5.4 |
| Security | Spring Security, JWT, BCrypt |
| Database | PostgreSQL |
| ORM | Spring Data JPA, Hibernate |
| Build Tool | Maven, npm |
| Containerization | Docker, Docker Compose |
| CI/CD | GitHub Actions |
| Deployment | Render |
| Database Hosting | Neon PostgreSQL |

---

## 🏗️ Project Architecture

```text
Doctor-Queue-Tracker/
│
├── src/
│   └── main/
│       ├── java/
│       │   └── com/mannat/demo/
│       │       ├── config/
│       │       ├── controller/
│       │       ├── entity/
│       │       ├── repository/
│       │       ├── security/
│       │       ├── service/
│       │       └── ...
│       │
│       └── resources/
│           └── application.yaml
│
├── frontend/
│   ├── public/
│   ├── src/
│   ├── package.json
│   └── Dockerfile
│
├── .github/
│   └── workflows/
│       └── ci.yml
│
├── Dockerfile
├── docker-compose.yml
├── pom.xml
└── README.md
```

---

## ⚙️ Run Locally

### 1. Clone the Repository

```bash
git clone https://github.com/Mannat30/doctor-queue-tracker.git
```

```bash
cd doctor-queue-tracker
```

### 2. Backend Setup

Make sure Java 17, Maven, and PostgreSQL are installed.

Configure your database credentials in `application.yaml` or through environment variables.

Set the required environment variables:

```env
DB_PASSWORD=your_database_password
JWT_SECRET=your_jwt_secret
```

Run the backend:

```bash
mvn spring-boot:run
```

Backend runs on:

```text
http://localhost:8080
```

### 3. Frontend Setup

Open another terminal:

```bash
cd frontend
```

Install dependencies:

```bash
npm install
```

Create a `.env` file inside the frontend directory:

```env
VITE_API_URL=http://localhost:8080/api/v1
```

Start the frontend:

```bash
npm run dev
```

Frontend runs on the Vite development URL, usually:

```text
http://localhost:5173
```

---

## 🐳 Run Using Docker

Make sure Docker Desktop is running.

Create a root `.env` file with the required credentials:

```env
DB_PASSWORD=your_database_password
JWT_SECRET=your_jwt_secret
```

Build and start all services:

```bash
docker compose up -d --build
```

Check running containers:

```bash
docker compose ps
```

To view logs:

```bash
docker compose logs -f
```

To stop the containers:

```bash
docker compose down
```

**Note:** The PostgreSQL data is stored in a Docker volume, so stopping containers does not delete the database.

---

## 🌐 Deployment

The application is deployed using:

| Component | Platform |
|---|---|
| Frontend | Render Static Site |
| Backend | Render Web Service |
| PostgreSQL Database | Neon |
| Source Code | GitHub |

**Live Application:**  
https://doctor-queue-tracker.onrender.com

**Backend:**  
https://doctor-queue-backend-42jn.onrender.com

---

## 🔒 Security

- JWT-based authentication.
- Password hashing using BCrypt.
- Role-based authorization.
- Stateless session management.
- CORS configuration.
- Environment variables for sensitive configuration.

Never commit database passwords, JWT secrets, or other credentials to GitHub.

---

## 🔄 CI/CD

GitHub Actions is used to automate build verification.

The workflow performs:

- Backend build and test using Maven.
- Frontend dependency installation.
- Frontend production build.
- Automated checks on pushes and pull requests to `main`.

Workflow file:

```text
.github/workflows/ci.yml
```

---

## 🎯 Project Objective

The main objective of Doctor Queue Tracker is to reduce manual queue management in clinics, improve patient experience, and provide an organized digital system for managing patient visits and token bookings.

---

## 👩‍💻 Developer

**Mannat Sharma**

- GitHub: [@Mannat30](https://github.com/Mannat30)
- Project Repository: [Doctor Queue Tracker](https://github.com/Mannat30/doctor-queue-tracker)

---

⭐ If you find this project useful, consider giving it a star!


<div align="center">

# 🏥 QueueCare — Doctor Queue Tracker

### Less Waiting. More Caring.

A Full-Stack Clinic Queue Management System that simplifies patient registration, token booking, and queue management through dedicated dashboards for Admins, Receptionists, and Patients.

<br/>

[![Live Demo](https://img.shields.io/badge/Live-Demo-2ea44f?style=for-the-badge)](https://doctor-queue-tracker.onrender.com/login)
[![GitHub](https://img.shields.io/badge/GitHub-Repository-181717?style=for-the-badge&logo=github)](https://github.com/Mannat30/doctor-queue-tracker)
[![Java](https://img.shields.io/badge/Java-17-orange?style=for-the-badge&logo=openjdk)](https://www.java.com/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5.4-6DB33F?style=for-the-badge&logo=springboot)](https://spring.io/projects/spring-boot)
[![React](https://img.shields.io/badge/React-19-61DAFB?style=for-the-badge&logo=react)](https://react.dev/)

</div>

---

## 📌 About The Project

**QueueCare – Doctor Queue Tracker** is a web-based application developed to digitize and streamline clinic queue management.

Traditional clinic queue systems often involve manual patient registration, inefficient token management, and unnecessary waiting times.

QueueCare provides a centralized platform where clinics can manage patients, generate booking tokens, monitor queues, and organize daily operations.

The application provides role-based dashboards to ensure that each user has access to the functionality relevant to their role.

### 🎯 Project Goals

- Reduce manual queue management.
- Simplify patient registration and token booking.
- Improve coordination between receptionists and clinics.
- Provide patients with better visibility into their bookings.
- Build a secure and scalable full-stack application.

---

## 🌐 Live Application

| Component | Link |
|---|---|
| Frontend | [Open QueueCare](https://doctor-queue-tracker.onrender.com/login) |
| Backend | [Backend Service](https://doctor-queue-backend-42jn.onrender.com) |
| GitHub Repository | [View Source Code](https://github.com/Mannat30/doctor-queue-tracker) |

> Note: The backend is hosted on Render's free instance. The first request after inactivity may take some time to respond.

---

## 📸 Application Screenshots

### 1. Authentication — Login Page

Secure entry point for users to access the QueueCare application.

![QueueCare Login](./Loginnnn.png)

---

### 2. Clinic Dashboard

Centralized dashboard for monitoring and managing clinic operations.

![Clinic Dashboard](./Clinic%20dashboarded.png)

---

### 3. Receptionist Dashboard

Interface for receptionists to manage patient-related operations and queue activities.

![Receptionist Dashboard](./Reciptionshit%20dashboarded.png)

---

### 4. Patient Dashboard

Patient-facing dashboard for accessing booking-related information.

![Patient Dashboard](./Patient%20dasboarded.png)

---

### 5. Patient Management

Receptionist interface for viewing and managing patient records.

![Patient List](./Patient%20list%20to%20reciptionshit.png)

---

### 6. Patient Token Booking

Patient token booking interface.

![Patient Booking Token](./Patient%20booking%20token.png)

---

### 7. Token Confirmation

Confirmation screen after the patient token booking process.

![Patient Token Confirmation](./Patient%20token%20confirmed.png)

---

## ✨ Key Features

### 🔐 Authentication & Security
- User registration and login.
- JWT-based authentication.
- Secure password hashing using BCrypt.
- Stateless authentication with Spring Security.
- Role-based authorization.

### 🏥 Clinic Management
- Dedicated clinic dashboard.
- Centralized clinic operations.
- Organized patient management.

### 👨‍💼 Receptionist Module
- Patient list management.
- Patient-related operations.
- Queue and token management.

### 👤 Patient Module
- Patient dashboard.
- Token booking functionality.
- Booking confirmation.
- Access to booking information.

### 🎫 Queue & Token Management
- Token generation for patient bookings.
- Booking status management.
- Organized patient queue workflow.

---

## 🛠️ Technology Stack

| Layer | Technologies |
|---|---|
| Frontend | React 19, JavaScript |
| Styling | Tailwind CSS |
| Backend | Java 17, Spring Boot 3.5.4 |
| Security | Spring Security, JWT |
| Password Encryption | BCrypt |
| ORM | Spring Data JPA, Hibernate |
| Database | PostgreSQL |
| Build Tools | Maven, npm |
| Containerization | Docker, Docker Compose |
| CI/CD | GitHub Actions |
| Backend Hosting | Render |
| Frontend Hosting | Render Static Site |
| Database Hosting | Neon PostgreSQL |
| Version Control | Git, GitHub |

---

## 🏗️ Architecture

QueueCare follows a frontend-backend architecture.

```text
                 ┌─────────────────────┐
                 │       Users         │
                 │ Admin / Receptionist│
                 │       Patient       │
                 └──────────┬──────────┘
                            │
                            ▼
                 ┌─────────────────────┐
                 │    React Frontend   │
                 │   React + Tailwind  │
                 └──────────┬──────────┘
                            │
                         REST API
                            │
                            ▼
                 ┌─────────────────────┐
                 │   Spring Boot API   │
                 │                     │
                 │ Controllers         │
                 │ Services            │
                 │ Repositories        │
                 │ Spring Security     │
                 │ JWT Authentication │
                 └──────────┬──────────┘
                            │
                            ▼
                 ┌─────────────────────┐
                 │     PostgreSQL      │
                 │    Neon Database    │
                 └─────────────────────┘
```

---

## 📂 Project Structure

```text
doctor-queue-tracker/
│
├── .github/
│   └── workflows/
│       └── ci.yml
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
│   ├── package-lock.json
│   ├── Dockerfile
│   └── nginx.conf
│
├── Dockerfile
├── docker-compose.yml
├── pom.xml
├── mvnw
├── mvnw.cmd
└── README.md
```

---

## ⚙️ Getting Started

Follow these instructions to run QueueCare locally.

### Prerequisites

Install the following:

- Java 17 or later
- Node.js 20 or later
- PostgreSQL
- Maven
- Git

### 1. Clone the Repository

```bash
git clone https://github.com/Mannat30/doctor-queue-tracker.git
```

```bash
cd doctor-queue-tracker
```

### 2. Backend Configuration

Configure the following environment variables:

```env
DB_PASSWORD=your_database_password
JWT_SECRET=your_secure_jwt_secret
```

Configure your PostgreSQL database connection in `application.yaml` or through Spring Boot environment variables.

Run the backend:

```bash
mvn spring-boot:run
```

Backend URL:

```text
http://localhost:8080
```

### 3. Frontend Configuration

Navigate to the frontend directory:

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

Start the development server:

```bash
npm run dev
```

Frontend URL:

```text
http://localhost:5173
```

---

## 🐳 Run With Docker

QueueCare supports Docker-based deployment for running the application services together.

Make sure Docker Desktop is running.

Create a root `.env` file:

```env
DB_PASSWORD=your_database_password
JWT_SECRET=your_secure_jwt_secret
```

Build and start the containers:

```bash
docker compose up -d --build
```

Check container status:

```bash
docker compose ps
```

View application logs:

```bash
docker compose logs -f
```

Stop the containers:

```bash
docker compose down
```

### Docker Services

| Service | Local Port |
|---|---:|
| Frontend | 3000 |
| Backend | 8085 |
| PostgreSQL | 5433 |

---

## 🔄 CI/CD — GitHub Actions

GitHub Actions automates build verification for the project.

The CI workflow performs:

**Backend**
- Sets up Java 17.
- Configures Maven caching.
- Builds and tests the Spring Boot application.

**Frontend**
- Sets up Node.js 20.
- Installs dependencies using `npm ci`.
- Runs the production build.

Workflow location:

```text
.github/workflows/ci.yml
```

The workflow is triggered on pushes and pull requests targeting the `main` branch.

---

## ☁️ Deployment Architecture

The application is deployed using cloud-hosted services.

| Component | Platform |
|---|---|
| Frontend | Render Static Site |
| Backend | Render Web Service |
| Database | Neon PostgreSQL |
| Source Code | GitHub |
| CI/CD | GitHub Actions |

The frontend communicates with the Spring Boot backend through REST APIs.

Sensitive configuration is managed through environment variables.

---

## 🔒 Security Practices

- JWT-based authentication.
- BCrypt password hashing.
- Spring Security authorization.
- Stateless session management.
- CORS configuration.
- Environment-based secret management.

**Important:** Never commit `.env` files containing actual credentials, database passwords, or JWT secrets.

---

## 🚀 Future Enhancements

- Real-time queue updates.
- SMS and email notifications.
- Appointment scheduling.
- Estimated waiting time calculation.
- Advanced clinic analytics.
- Improved patient queue tracking.

---

## 👩‍💻 Author

<div align="center">

### Mannat Sharma

Computer Science & Engineering

[![GitHub](https://img.shields.io/badge/GitHub-Mannat30-181717?style=for-the-badge&logo=github)](https://github.com/Mannat30)

[GitHub Profile](https://github.com/Mannat30) · [Project Repository](https://github.com/Mannat30/doctor-queue-tracker)

</div>

---

<div align="center">

### ⭐ If you like this project, consider giving it a star!

**Built with ❤️ to make healthcare queue management simpler.**

</div>

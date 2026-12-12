# 🏥 QueueCare — Smart Doctor Queue & Clinic Management System

<p align="center">
  <strong>Healthcare, without the waiting room chaos.</strong>
</p>

<p align="center">
  A full-stack clinic management and smart patient queue tracking application built with Spring Boot, React, and PostgreSQL.
</p>

<p align="center">
  <a href="https://doctor-queue-tracker.onrender.com">🌐 Live Application</a> •
  <a href="https://github.com/Mannat30/doctor-queue-tracker">💻 GitHub Repository</a> •
  <a href="https://doctor-queue-backend-42jn.onrender.com">⚙️ Backend API</a>
</p>

---

## ✨ About the Project

**QueueCare** is a full-stack Doctor Queue Tracker designed to simplify clinic operations and improve the patient experience.

It provides separate interfaces for clinic administrators, receptionists, and patients. Patients can book appointments and track their queue status, while clinic staff can manage patient records, bookings, and queue activities.

The goal is simple: **less waiting, better organization, and smoother healthcare experiences.**

---

## 🚀 Live Demo

| Application | Link |
|---|---|
| Frontend | https://doctor-queue-tracker.onrender.com |
| Backend | https://doctor-queue-backend-42jn.onrender.com |

> Note: The backend may take some time to respond after inactivity because it is hosted on a free instance.

---

## 📸 Application Screenshots

### 1. 🔐 Login & Authentication

Secure login interface for accessing the QueueCare application.

![Login Screen](./Loginnnn.png)

---

### 2. 🏥 Clinic Dashboard

Centralized dashboard for monitoring and managing clinic operations.

![Clinic Dashboard](./Clinic%20Dashboard.png)

---

### 3. 🧑‍💼 Receptionist Dashboard

Interface for receptionists to manage patient operations and queue activities.

![Receptionist Dashboard](./Receptionshit%20dashboared.png)

---

### 4. 👨 Patient Dashboard

Patient-facing dashboard for accessing booking and queue-related information.

![Patient Dashboard](./Patient%20dasboarded.png)

---

### 5. 🎫 Patient Booking & Token

Patients can book appointments and receive their queue tokens.

![Patient Booking Token](./Patient%20booking%20token.png)

---

### 6. ✅ Patient Token Confirmation

Confirmation interface displaying the patient's booking and token information.

![Patient Token Confirmation](./Patient%20token%20confirmed.png)

---

### 7. 📋 Patient Management

Receptionist interface for viewing and managing patient records.

![Patient Management](./Patient%20list%20to%20receptionshit.png)

---

## 🌟 Key Features

### 🔐 Authentication & Security
- User authentication using JWT.
- Secure password encryption using BCrypt.
- Role-based access and protected endpoints.
- Stateless authentication with Spring Security.

### 👨‍⚕️ Clinic Management
- Dedicated clinic dashboard.
- Centralized clinic operations.
- Organized patient and booking management.

### 🧑‍💼 Receptionist Management
- Receptionist dashboard.
- Patient record management.
- Queue and booking operations.

### 👨 Patient Features
- Patient dashboard.
- Appointment booking.
- Queue token generation and confirmation.
- Access to booking-related information.

### 🎫 Queue Management
- Token-based patient queue.
- Booking and queue status visibility.
- Improved organization of patient visits.

---

## 🛠️ Tech Stack

### Backend
- Java 17
- Spring Boot 3.5.4
- Spring Security
- Spring Data JPA
- Hibernate
- JWT Authentication
- Maven

### Frontend
- React 19
- JavaScript
- Vite
- Tailwind CSS
- Axios
- React Router

### Database
- PostgreSQL
- Neon PostgreSQL

### DevOps & Deployment
- Docker
- Docker Compose
- GitHub Actions
- Render
- Git & GitHub

---

## 🏗️ Architecture

```text
              ┌──────────────────────┐
              │      React UI        │
              │    (Frontend)        │
              └──────────┬───────────┘
                         │
                         │ Axios / REST API
                         ▼
              ┌──────────────────────┐
              │   Spring Boot API    │
              │      Backend         │
              ├──────────────────────┤
              │ Spring Security      │
              │ JWT Authentication   │
              │ REST Controllers     │
              │ Service Layer        │
              │ Repository Layer     │
              └──────────┬───────────┘
                         │
                         │ Spring Data JPA
                         ▼
              ┌──────────────────────┐
              │     PostgreSQL       │
              │     Neon Database   │
              └──────────────────────┘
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
│       └── resources/
│           └── application.yaml
│
├── frontend/
│   ├── src/
│   ├── public/
│   ├── package.json
│   ├── package-lock.json
│   └── Dockerfile
│
├── Clinic Dashboard.png
├── Loginnnn.png
├── Patient booking token.png
├── Patient dasboarded.png
├── Patient list to receptionshit.png
├── Patient token confirmed.png
├── Receptionshit dashboared.png
│
├── Dockerfile
├── docker-compose.yml
├── .dockerignore
├── .gitignore
├── pom.xml
├── mvnw
├── mvnw.cmd
└── README.md
```

---

## ⚙️ Run Locally

### Prerequisites

Make sure you have installed:

- Java 17+
- Maven
- Node.js 20+
- PostgreSQL
- Git

### 1. Clone the Repository

```bash
git clone https://github.com/Mannat30/doctor-queue-tracker.git
```

```bash
cd doctor-queue-tracker
```

### 2. Configure Backend

Configure your database credentials and JWT secret in your local environment.

Required configuration:

```properties
SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/doctor_queue
SPRING_DATASOURCE_USERNAME=postgres
DB_PASSWORD=your_database_password
JWT_SECRET=your_secure_jwt_secret
```

### 3. Run Backend

On Windows:

```bash
mvnw.cmd spring-boot:run
```

Backend runs locally on:

```text
http://localhost:8080
```

### 4. Run Frontend

Open another terminal:

```bash
cd frontend
```

Install dependencies:

```bash
npm install
```

Configure the frontend API URL in your environment:

```env
VITE_API_URL=http://localhost:8080/api/v1
```

Start the frontend:

```bash
npm run dev
```

Frontend runs on the Vite development server, usually:

```text
http://localhost:5173
```

---

## 🐳 Run Using Docker

The project also supports Docker Compose for running the frontend, backend, and PostgreSQL database together.

### Prerequisites

- Docker Desktop

### Start the Application

Create a local `.env` file containing the required database password and JWT secret.

```env
DB_PASSWORD=your_database_password
JWT_SECRET=your_secure_jwt_secret
```

Build and start all services:

```bash
docker compose up -d --build
```

Check running containers:

```bash
docker compose ps
```

### Local Docker URLs

| Service | URL |
|---|---|
| Frontend | http://localhost:3000 |
| Backend | http://localhost:8085 |
| PostgreSQL | localhost:5433 |

Stop containers:

```bash
docker compose down
```

---

## 🔄 CI/CD Pipeline

GitHub Actions is configured to automatically validate the project when code is pushed to the `main` branch or a pull request is created.

### Backend Pipeline
- Checkout source code.
- Set up Java 17.
- Configure Maven caching.
- Build and verify the backend.

### Frontend Pipeline
- Set up Node.js 20.
- Install dependencies using `npm ci`.
- Build the React application.

---

## ☁️ Deployment

The application is deployed using:

| Component | Platform |
|---|---|
| Frontend | Render Static Site |
| Backend | Render Web Service |
| Database | Neon PostgreSQL |
| Source Code | GitHub |

---

## 🔒 Environment Variables

The following environment variables are required for deployment:

| Variable | Purpose |
|---|---|
| `SPRING_DATASOURCE_URL` | PostgreSQL JDBC connection URL |
| `SPRING_DATASOURCE_USERNAME` | Database username |
| `DB_PASSWORD` | Database password |
| `JWT_SECRET` | JWT signing secret |
| `VITE_API_URL` | Frontend backend API URL |

**Important:** Never commit `.env` files, database passwords, or JWT secrets to GitHub.

---

## 🎯 Learning Outcomes

Through this project, I worked with:

- Full-stack application development.
- REST API development using Spring Boot.
- JWT authentication and Spring Security.
- Database integration using Spring Data JPA.
- React frontend development.
- API integration using Axios.
- Docker and Docker Compose.
- CI/CD using GitHub Actions.
- Cloud deployment using Render and Neon PostgreSQL.

---

## 🔮 Future Improvements

- Real-time queue updates.
- SMS and email notifications.
- Advanced appointment scheduling.
- Analytics and reporting.
- Improved queue-time estimation.

---

## 👩‍💻 Author

**Mannat Sharma**

Computer Science & Engineering Student

- GitHub: [@Mannat30](https://github.com/Mannat30)
- Project Repository: [Doctor Queue Tracker](https://github.com/Mannat30/doctor-queue-tracker)

---

<p align="center">
  <strong>Built with ❤️ to make healthcare smarter and patient visits smoother.</strong>
</p>

<p align="center">
  ⭐ If you find this project interesting, consider giving it a star!
</p>

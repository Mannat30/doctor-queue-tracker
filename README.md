# 🏥 QueueCare — Doctor Queue Tracker

<p align="center">
  <strong>Smarter Healthcare. Less Waiting. More Caring.</strong>
</p>

<p align="center">
  A Full-Stack Doctor Queue Management System built to simplify clinic operations, patient bookings, and token-based queue management.
</p>

<p align="center">
  <a href="https://doctor-queue-tracker.onrender.com/login">🚀 Live Demo</a> •
  <a href="https://github.com/Mannat30/doctor-queue-tracker">💻 GitHub Repository</a>
</p>

---

## 📌 About the Project

**QueueCare – Doctor Queue Tracker** is a full-stack web application designed to digitize clinic queue management and improve the patient experience.

It provides dedicated dashboards for clinic administrators, receptionists, and patients. The application helps manage patient records, book queue tokens, monitor appointments, and organize clinic operations through a centralized platform.

The main objective is to reduce manual queue handling, improve transparency, and make healthcare management more efficient.

## 🌐 Live Demo

| Component | Link |
|---|---|
| Frontend Application | [QueueCare – Live Application](https://doctor-queue-tracker.onrender.com/login) |
| Backend API | [Spring Boot Backend](https://doctor-queue-backend-42jn.onrender.com) |
| Source Code | [GitHub Repository](https://github.com/Mannat30/doctor-queue-tracker) |

> **Note:** The application is hosted on Render's free instance. After inactivity, the first request may take approximately 50 seconds or more while the service starts.

---

## ✨ Key Features

### 🔐 Authentication & Security
- User authentication and authorization.
- JWT-based stateless authentication.
- Password encryption using BCrypt.
- Protected API endpoints using Spring Security.

### 👨‍⚕️ Clinic Dashboard
- Centralized clinic dashboard.
- Overview of clinic operations.
- Access to clinic management information.

### 🧑‍💼 Receptionist Dashboard
- Manage patient-related operations.
- Handle queue activities.
- View and manage patient information.

### 🧑 Patient Dashboard
- Patient-facing dashboard.
- Access booking-related information.
- View token details and queue information.

### 🎫 Token Booking & Management
- Patient token booking.
- Token confirmation workflow.
- Queue management functionality.

---

## 🖥️ Application Screenshots

Explore the QueueCare application through the screenshots below.

### 1. 🔑 Login Page

Secure login interface for accessing the QueueCare application.

![QueueCare Login Page](./Loginnnn.png)

### 2. 👨‍⚕️ Clinic Dashboard

Centralized dashboard for monitoring and managing clinic operations.

![Clinic Dashboard](./Clinic%20dashboarded.png)

### 3. 🧑‍💼 Receptionist Dashboard

Receptionist interface for managing patient operations and queue activities.

![Receptionist Dashboard](./Receptionshit%20dashboarded.png)

### 4. 🧑 Patient Dashboard

Patient-facing dashboard for accessing booking and queue-related information.

![Patient Dashboard](./Patient%20dasboared.png)

### 5. 🎫 Patient Booking Token

Interface for patients to book their queue tokens.

![Patient Booking Token](./Patient%20booking%20token.png)

### 6. ✅ Patient Token Confirmation

Displays the confirmation details after a patient books a token.

![Patient Token Confirmation](./Patient%20token%20confirmed.png)

### 7. 📋 Patient Management

Receptionist interface for viewing and managing patient records.

![Patient Management](./Patient%20list%20to%20receptionshit.png)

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

## 🏗️ System Architecture

```text
             ┌────────────────────────┐
             │    React Frontend      │
             │   Vite + Tailwind CSS  │
             └────────────┬───────────┘
                          │
                          │ REST API
                          │
             ┌────────────▼───────────┐
             │    Spring Boot API     │
             │    Spring Security     │
             │   JWT Authentication   │
             └────────────┬───────────┘
                          │
                          │ JPA / Hibernate
                          │
             ┌────────────▼───────────┐
             │   PostgreSQL Database  │
             │     Neon Cloud         │
             └────────────────────────┘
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
│   ├── public/
│   ├── src/
│   ├── package.json
│   ├── package-lock.json
│   └── Dockerfile
│
├── .dockerignore
├── .gitignore
├── Dockerfile
├── docker-compose.yml
├── mvnw
├── mvnw.cmd
├── pom.xml
├── README.md
│
├── Clinic dashboarded.png
├── Loginnnn.png
├── Patient booking token.png
├── Patient dasboared.png
├── Patient list to receptionshit.png
├── Patient token confirmed.png
└── Receptionshit dashboarded.png
```

---

## ⚙️ Getting Started — Run Locally

### Prerequisites

Make sure you have installed:

- Java 17
- Node.js 20+
- PostgreSQL
- Git
- Maven (or use the included Maven Wrapper)

### 1. Clone the Repository

```bash
git clone https://github.com/Mannat30/doctor-queue-tracker.git
```

```bash
cd doctor-queue-tracker
```

### 2. Backend Setup

Configure your database credentials and JWT secret using environment variables or your local application configuration.

Build the backend:

```bash
mvn clean install
```

Run the Spring Boot application:

```bash
mvn spring-boot:run
```

Backend:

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

Create a `.env` file inside the `frontend` directory:

```env
VITE_API_URL=http://localhost:8080/api/v1
```

Start the frontend:

```bash
npm run dev
```

Frontend:

```text
http://localhost:5173
```

---

## 🐳 Run Using Docker

The project supports Docker Compose for running the application services together.

### 1. Configure Environment Variables

Create a `.env` file in the root directory:

```env
DB_PASSWORD=your_database_password
JWT_SECRET=your_secure_jwt_secret
```

Use your own credentials. Never commit the `.env` file to GitHub.

### 2. Build and Start Containers

```bash
docker compose up -d --build
```

### 3. Check Running Containers

```bash
docker compose ps
```

### 4. View Logs

```bash
docker compose logs -f
```

### 5. Stop Containers

```bash
docker compose down
```

---

## 🔄 CI/CD Pipeline

GitHub Actions is used for Continuous Integration.

The workflow automatically runs on pushes and pull requests to the `main` branch.

### Backend Workflow
- Sets up Java 17.
- Configures Maven dependency caching.
- Builds and verifies the Spring Boot application.
- Executes backend tests.

### Frontend Workflow
- Sets up Node.js 20.
- Installs dependencies using `npm ci`.
- Builds the React application.

---

## ☁️ Deployment Architecture

| Layer | Technology | Hosting |
|---|---|---|
| Frontend | React + Vite | Render Static Site |
| Backend | Spring Boot | Render Web Service |
| Database | PostgreSQL | Neon |
| CI/CD | GitHub Actions | GitHub |
| Containerization | Docker | Docker Compose |

---

## 🔒 Security Practices

- BCrypt password hashing.
- JWT-based stateless authentication.
- Spring Security for API protection.
- CORS configuration for permitted frontend origins.
- Database credentials managed through environment variables.
- Sensitive configuration excluded from version control.

---

## 🚀 Future Enhancements

- Real-time queue status updates.
- SMS and email notifications.
- Advanced appointment scheduling.
- Queue analytics and reporting.
- Improved patient experience and accessibility.

---

## 👩‍💻 Author

**Mannat Sharma**

Computer Science & Engineering Student

- GitHub: [@Mannat30](https://github.com/Mannat30)
- Project Repository: [Doctor Queue Tracker](https://github.com/Mannat30/doctor-queue-tracker)

---

<p align="center">
  <strong>Built with ❤️ to make healthcare queue management smarter and simpler.</strong>
</p>

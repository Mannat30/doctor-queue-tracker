# 🏥 Doctor Queue Tracker — QueueCare

\<p align="center">
&#x20; \<b>Smarter Healthcare. Less Waiting. More Caring.\</b>
\</p>

\<p align="center">   A full-stack Doctor Queue Management System designed to simplify clinic operations, patient bookings, and token-based queue management. \</p>

\<p align="center">   \<a href="[https://doctor-queue-tracker.onrender.com/login](https://doctor-queue-tracker.onrender.com/login)">🚀 Live Demo\</a> •   \<a href="[https://github.com/Mannat30/doctor-queue-tracker](https://github.com/Mannat30/doctor-queue-tracker)">💻 GitHub Repository\</a> \</p>

---

## 📌 About the Project

**Doctor Queue Tracker (QueueCare)** is a full-stack web application that helps clinics manage patient appointments and queues digitally.

The system provides dedicated interfaces for patients, receptionists, and clinic administrators, making it easier to manage bookings, generate tokens, monitor queues, and organize clinic operations.

The goal is to reduce manual queue management, improve transparency, and provide a smoother experience for both patients and clinic staff.

## 🌐 Live Demo

| Component            | Link                                                                 |
| -------------------- | -------------------------------------------------------------------- |
| Frontend Application | [Open QueueCare](https://doctor-queue-tracker.onrender.com/login)    |
| Backend API          | [Backend Service](https://doctor-queue-backend-42jn.onrender.com)    |
| GitHub Repository    | [View Source Code](https://github.com/Mannat30/doctor-queue-tracker) |

> **Note:** The application is hosted on Render's free instance. The first request after inactivity may take some time because the service can spin down.

---

## ✨ Key Features

### 👨‍⚕️ Clinic Dashboard

- Centralized clinic dashboard.
- Monitor clinic operations.
- Access relevant management information.

### 🧑‍💼 Receptionist Dashboard

- Manage patient-related operations.
- Handle patient queue activities.
- View and manage patient information.

### 🧑 Patient Dashboard

- Access patient-facing booking information.
- View token-related details.
- Track booking status.

### 🎫 Token Booking & Management

- Patient token booking.
- Token confirmation.
- Queue management workflow.

### 🔐 Authentication & Security

- User authentication.
- JWT-based authentication.
- Password encryption using BCrypt.
- Spring Security integration.
- Protected API endpoints.

---

## 🖥️ Application Screenshots

### 1. Login Page

The authentication interface for accessing the QueueCare application.



---

### 2. Clinic Dashboard

Centralized dashboard for monitoring and managing clinic operations.



---

### 3. Receptionist Dashboard

Interface for receptionists to manage patient-related operations and queue activities.



---

### 4. Patient Dashboard

Patient-facing dashboard for accessing booking-related information.



---

### 5. Patient Booking Token

Patient interface for booking a queue token.



---

### 6. Patient Token Confirmation

Displays the confirmation of a patient's booked token.



---

### 7. Patient Management

Receptionist interface for viewing and managing patient records.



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

The application follows a full-stack architecture:

```text
              ┌──────────────────────┐
              │    React Frontend    │
              │    Vite + Tailwind   │
              └──────────┬───────────┘
                         │
                         │ REST API
                         │
              ┌──────────▼───────────┐
              │   Spring Boot API    │
              │   Spring Security    │
              │   JWT Authentication │
              └──────────┬───────────┘
                         │
                         │ JPA / Hibernate
                         │
              ┌──────────▼───────────┐
              │  PostgreSQL Database │
              │     Neon Cloud       │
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
- Maven
- PostgreSQL
- Git

### 1. Clone the Repository

```bash
git clone https://github.com/Mannat30/doctor-queue-tracker.git
```

```bash
cd doctor-queue-tracker
```

### 2. Backend Setup

Configure your database credentials and JWT secret in your environment or application configuration.

Build the backend:

```bash
mvn clean install
```

Run the Spring Boot application:

```bash
mvn spring-boot:run
```

Backend runs locally at:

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

Start the development server:

```bash
npm run dev
```

Frontend runs locally at:

```text
http://localhost:5173
```

---

## 🐳 Run Using Docker

Docker and Docker Compose can be used to run the complete application.

### 1. Configure Environment Variables

Create a `.env` file in the root directory:

```env
DB_PASSWORD=your_database_password
JWT_SECRET=your_secure_jwt_secret
```

Use your own credentials. Never commit this file to GitHub.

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

The project uses **GitHub Actions** for continuous integration.

The workflow runs automatically on pushes and pull requests to the `main` branch.

### Backend Pipeline

- Sets up Java 17.
- Configures Maven caching.
- Builds and verifies the Spring Boot application.
- Executes backend tests.

### Frontend Pipeline

- Sets up Node.js 20.
- Installs dependencies using `npm ci`.
- Builds the React application.

---

## ☁️ Deployment

The application is deployed using:

| Service     | Platform           |
| ----------- | ------------------ |
| Frontend    | Render Static Site |
| Backend     | Render Web Service |
| Database    | Neon PostgreSQL    |
| Source Code | GitHub             |

Environment variables are configured through the deployment platform rather than committed to the repository.

---

## 🔒 Security Practices

- Passwords are encrypted using BCrypt.
- JWT is used for stateless authentication.
- Protected endpoints are secured using Spring Security.
- CORS is configured for permitted frontend origins.
- Database credentials and JWT secrets are stored as environment variables.
- Sensitive configuration files are excluded from version control.

---

## 🚀 Future Improvements

- Real-time queue updates.
- SMS and email notifications.
- Advanced appointment scheduling.
- Queue analytics and reporting.
- Improved patient experience and accessibility.

---

## 👩‍💻 Author

**Mannat Sharma**

Computer Science & Engineering Student

- GitHub: [@Mannat30](https://github.com/Mannat30)
- Project: [Doctor Queue Tracker](https://github.com/Mannat30/doctor-queue-tracker)

---

\<p align="center">
&#x20; \<b>Built with ❤️ to make healthcare queue management smarter and simpler.\</b>
\</p>

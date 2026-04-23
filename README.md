# 🚀 JobSetu – AI-Powered Job Portal

## 📖 Table of Contents

* Overview
* Features
* Tech Stack
* Architecture
* Getting Started
* API Overview
* AI Module
* Security
* Future Enhancements
* Contributors
* License

---

## 📌 Overview

JobSetu is a full-stack web application designed to simplify and digitize the recruitment process. It enables job seekers and recruiters to interact through a centralized platform that supports job posting, application tracking, and intelligent candidate-job matching.

The system uses a microservices architecture and integrates AI-based features to improve hiring efficiency.

---

## 🎯 Features

### Job Seeker

* Account registration and login
* Profile and resume management
* Job search and filtering
* Apply for jobs
* Track application status
* View interview schedules

### Recruiter

* Company and recruiter profile management
* Job posting and management
* Application review and candidate shortlisting
* AI-based candidate recommendations
* Interview scheduling

### Admin

* User and recruiter management
* Company verification
* Audit logs and system monitoring
* Analytics dashboard

---

## 🛠️ Tech Stack

| Layer            | Technology                  |
| ---------------- | --------------------------- |
| Frontend         | React.js                    |
| Backend          | Spring Boot (Microservices) |
| Database         | PostgreSQL                  |
| Messaging        | Apache Kafka                |
| Schema           | Apache Avro                 |
| Authentication   | JWT                         |
| Containerization | Docker                      |

---

## 🏗️ Architecture

* Microservices-based system
* Independent services for authentication, jobs, applications, and AI
* Kafka for asynchronous communication
* REST APIs for frontend interaction
* Dockerized deployment

---

## ⚙️ Getting Started

### Prerequisites

* Java (JDK 17+)
* Node.js & npm
* Docker & Docker Compose
* PostgreSQL

### Installation

1. Clone repository
   git clone https://github.com/your-username/jobsetu.git
   cd jobsetu

2. Run backend services
   docker-compose up --build

3. Start frontend
   cd frontend
   npm install
   npm start

4. Access application
   http://localhost:3000

---

## 🔌 API Overview

* Authentication APIs (login, register, JWT validation)
* Job APIs (create, update, search jobs)
* Application APIs (apply, track status)
* Recruiter APIs (shortlist, schedule interviews)

---

## 🤖 AI Module

* Resume parsing to extract candidate details
* Job-candidate matching algorithm
* Score-based ranking system

Note: AI results depend on input quality and may not always be fully accurate.

---

## 🔐 Security

* JWT-based authentication
* Role-based access control
* Secure API communication
* Data privacy handling

---

## 🚀 Future Enhancements

* Advanced machine learning models
* Resume ranking and filtering system
* Real-time messaging/chat
* Mobile application
* Third-party integrations (LinkedIn, job APIs)

---

## 👨‍💻 Contributors

* Mukti Patel
* Hema Prajapati

---

## 📜 License

This project is developed for academic purposes and learning more .

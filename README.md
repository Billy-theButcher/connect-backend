# Connect 🔗

A full-featured Instagram-inspired social media backend built with Spring Boot, featuring JWT authentication, image uploads, social interactions, and real-time-style notifications.

## Features

- 🔐 **JWT Authentication** — Secure register/login with BCrypt password hashing
- 📸 **Posts** — Create, fetch, and delete posts with Cloudinary image hosting
- 👥 **Follow System** — Follow/unfollow users, view followers & following lists
- 📰 **Personalized Feed** — See posts from users you follow
- ❤️ **Likes** — Toggle likes on posts with live counts
- 💬 **Comments** — Add, view, and delete comments on posts
- 🙍 **Profile Management** — Update bio and profile picture, view full profile stats
- 🔍 **Search** — Find users by username
- 🔔 **Notifications** — Get notified on new followers, likes, comments, and posts
- 🐳 **Dockerized** — Fully containerized with Docker Compose (app + MySQL)
- 📖 **API Docs** — Interactive Swagger UI for testing every endpoint

## Tech Stack

- **Language:** Java 17
- **Framework:** Spring Boot 3.5
- **Database:** MySQL 8
- **ORM:** Spring Data JPA / Hibernate
- **Security:** Spring Security + JWT (jjwt)
- **Image Storage:** Cloudinary
- **API Docs:** springdoc-openapi (Swagger UI)
- **Containerization:** Docker & Docker Compose
- **Build Tool:** Maven

## Getting Started

### Prerequisites

- Java 17
- Maven
- MySQL (or Docker, see below)
- A [Cloudinary](https://cloudinary.com) account (free tier works)

### Setup

1. Clone the repository
```bash
   git clone https://github.com/Billy-theButcher/connect-backend.git
   cd connect-backend
```

2. Copy the example config and fill in your own values
```bash
   cp src/main/resources/application.properties.example src/main/resources/application.properties
```
Then edit `application.properties` with your MySQL credentials, JWT secret, and Cloudinary keys.

3. Run with Maven
```bash
   ./mvnw spring-boot:run
```

### Or run with Docker (recommended)

```bash
docker-compose up --build
```

This spins up both the MySQL database and the Spring Boot app in containers — no local MySQL install needed.

The app will be available at `http://localhost:8081`.

## API Documentation

Once running, explore and test every endpoint via Swagger UI:

http://localhost:8081/swagger-ui/index.html


## Project Structure

src/main/java/com/ansh/instagram_backend/
├── config/ # Security, Cloudinary, OpenAPI configuration
├── controller/ # REST API endpoints
├── dto/ # Request/response data shapes
├── exception/ # Global error handling
├── model/ # JPA entities
├── repository/ # Spring Data JPA repositories
├── security/ # JWT authentication filter
├── service/ # Business logic (Cloudinary, notifications)
└── util/ # JWT utility class


## Author

Built by [Ansh Kumar Agnihotri](https://github.com/Billy-theButcher) as a college project.
# Team Starter Project

A full-stack starter project using Spring Boot, React, and PostgreSQL.

## Tech Stack
- Backend: Java, Spring Boot
- Frontend: React, Vite
- Database: PostgreSQL
- Containerization: Docker Compose

## Project Structure
- `backend/` – Spring Boot application
- `frontend/` – React application
- `docker-compose.yml` – PostgreSQL configuration

## Running the Project

### Start PostgreSQL
```bash
docker compose up -d
```

### Start Backend
```bash
cd backend
./mvnw spring-boot:run
```

### Start Frontend
```bash
cd frontend
npm run dev
```

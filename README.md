# Pulse AI Backend

AI-Powered Growth Campaign Manager — Spring Boot backend with Neon PostgreSQL and Google Gemini AI integration.

## Tech Stack

- **Java 21** + **Spring Boot 3.2.5**
- **Spring Data JPA** + **Hibernate**
- **Neon PostgreSQL** (cloud database)
- **Google Gemini AI** (campaign intelligence)
- **Spring WebFlux** (reactive HTTP client)
- **Lombok** (boilerplate reduction)

## Setup

### 1. Clone the repo

```bash
git clone https://github.com/Mohith0222/Pulse-AI-Backend.git
cd Pulse-AI-Backend
```

### 2. Configure environment variables

Copy the example env file and fill in your values:

```bash
cp .env.example .env
```

Edit `.env` with your actual credentials:

```env
DATABASE_URL=jdbc:postgresql://your-neon-host.neon.tech/neondb?sslmode=require&channelBinding=require
DB_USERNAME=neondb_owner
DB_PASSWORD=your_neon_password
GEMINI_API_KEY=your_gemini_api_key
```

### 3. Run the application

```bash
./mvnw spring-boot:run
```

The backend starts on `http://localhost:8080`.

## API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/customers` | List all customers |
| GET | `/api/customers/{id}` | Get customer details |
| GET | `/api/orders` | List all orders |
| GET | `/api/campaigns` | List campaigns |
| POST | `/api/campaigns` | Create AI-powered campaign |
| GET | `/api/insights` | Get AI-driven insights |
| GET | `/actuator/health` | Health check |

## Project Structure

```
src/main/java/com/pulseai/
├── controller/     # REST controllers
├── dto/            # Data transfer objects
├── model/          # JPA entities
├── repository/     # Spring Data repositories
├── service/        # Business logic + AI services
└── PulseAiApplication.java
```

## License

MIT

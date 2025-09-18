# Petshop Microservices Application

This is a microservices-based pet shop application that provides functionality for managing pets and their owners.

## Project Structure

The application consists of four main modules:

### 1. Entities Module
- Contains shared DTOs and entity definitions
- Used by all other services as a dependency

### 2. Gateway Service
- Acts as the API gateway
- Handles authentication and authorization
- Routes requests to appropriate microservices
- Provides REST API endpoints for clients

### 3. Owner Service
- Manages owner-related operations
- Handles owner registration and profile management
- Stores owner information

### 4. Pet Service
- Manages pet-related operations
- Handles pet registration and updates
- Stores pet information and their relationships with owners

## Technologies Used

- Java
- Spring Boot
- Spring Security
- Apache Kafka for inter-service communication
- Maven for dependency management
- PostgreSQL (database)

## Getting Started

### Prerequisites
- Java 17 or higher
- Maven
- PostgreSQL
- Apache Kafka

### Building the Project

1. First, build the entities module:
```bash
cd entities
mvn clean install
```

2. Then build each service:
```bash
cd ../gateway-service
mvn clean install

cd ../owner-service
mvn clean install

cd ../pet-service
mvn clean install
```

### Running the Services

1. Start PostgreSQL
2. Start Kafka
3. Start each service in separate terminals:

```bash
# Gateway Service
cd gateway-service
mvn spring-boot:run

# Owner Service
cd owner-service
mvn spring-boot:run

# Pet Service
cd pet-service
mvn spring-boot:run
```

## API Documentation

The API documentation is available through Swagger UI when running the gateway service:
`http://localhost:8080/swagger-ui.html`

## Architecture

This application follows a microservices architecture pattern:
- Services communicate asynchronously using Kafka
- Each service has its own database
- The Gateway service handles authentication and routes requests
- Services are independently deployable and scalable

## Security

The application uses JWT-based authentication and authorization.

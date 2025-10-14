# TripEase

# Travel Management System

A Spring Boot web application for managing travel records with CRUD operations, search functionality, and responsive UI.

## Technology Stack

- **Java 17+**
- **Spring Boot 3.2.0**
- **Spring Web MVC**
- **Spring Data JPA**
- **Thymeleaf**
- **H2 Database** (development)
- **Bootstrap 5** (frontend)
- **Maven** (build tool)

## Features

- Add, view, edit, and delete trips
- Search and filter trips by destination and date
- Responsive web interface with Bootstrap 5
- Dashboard with travel statistics
- CSV export functionality
- Form validation and error handling

## Getting Started

### Prerequisites

- Java 17 or higher
- Maven 3.6 or higher

### Running the Application

1. Clone the repository
2. Navigate to the project directory
3. Run the application:
   ```bash
   mvn spring-boot:run
   ```
4. Open your browser and visit: http://localhost:8080

### H2 Database Console

Access the H2 database console at: http://localhost:8080/h2-console

- **JDBC URL**: `jdbc:h2:mem:travelDB`
- **Username**: `sa`
- **Password**: (leave empty)

## Project Structure

```
travel-management/
├── src/main/java/com/example/travel/
│   ├── TravelManagementApplication.java
│   ├── controller/          # Web controllers
│   ├── model/              # Entity classes
│   ├── repository/         # Data access layer
│   └── service/            # Business logic
├── src/main/resources/
│   ├── application.properties
│   ├── templates/          # Thymeleaf templates
│   └── static/            # CSS, JS, images
└── pom.xml
```

## Development

The application uses Spring Boot DevTools for automatic restart during development. Any changes to the code will trigger an automatic restart.
# TripEase - Travel Management System

A modern Spring Boot web application for managing personal travel records with comprehensive CRUD operations, advanced search capabilities, and real-time analytics.

## Features

- **Trip Management**: Create, read, update, and delete travel records
- **Advanced Search**: Filter trips by destination, dates, cost, and duration
- **Analytics Dashboard**: Visual statistics and travel insights
- **Data Export**: CSV export with filtering options
- **Security**: CSRF protection and input sanitization
- **Monitoring**: Health checks and application metrics
- **Responsive Design**: Mobile-first Bootstrap 5 interface

## Technology Stack

- **Backend**: Java 17, Spring Boot 3.2.0, Spring Security, Spring Data JPA
- **Frontend**: Thymeleaf, Bootstrap 5, Chart.js
- **Database**: H2 (development), PostgreSQL/MySQL (production)
- **Monitoring**: Spring Boot Actuator, Micrometer, Prometheus
- **Build**: Maven

## Quick Start

### Prerequisites
- Java 17 or higher
- Maven 3.6+
- (Optional) Docker for containerized deployment

### Running the Application

1. **Clone and navigate to the project**
   ```bash
   git clone <repository-url>
   cd travel-management-system
   ```

2. **Run with Maven**
   ```bash
   mvn spring-boot:run
   ```

3. **Access the application**
   - **Main App**: http://localhost:8080
   - **H2 Console**: http://localhost:8080/h2-console
   - **Monitoring**: http://localhost:8080/monitoring/dashboard
   - **Health Check**: http://localhost:8080/actuator/health

### H2 Database Console
- **URL**: `jdbc:h2:mem:travelDB`
- **Username**: `sa`
- **Password**: (leave empty)

## Docker Deployment

### Using Docker Compose (Recommended)
```bash
# Start all services (app + databases + monitoring)
docker-compose up -d

# View logs
docker-compose logs -f app

# Stop services
docker-compose down
```

### Services Available:
- **Application**: http://localhost:8080
- **PostgreSQL**: localhost:5432
- **MySQL**: localhost:3306
- **Prometheus**: http://localhost:9090
- **Grafana**: http://localhost:3000 (admin/admin)
- **pgAdmin**: http://localhost:5050
- **phpMyAdmin**: http://localhost:8081

### Single Container
```bash
# Build image
docker build -t travel-management .

# Run container
docker run -p 8080:8080 travel-management
```

## Production Configuration

### Environment Variables
| Variable | Description | Default |
|----------|-------------|---------|
| `SPRING_PROFILES_ACTIVE` | Active profile | `default` |
| `DATABASE_URL` | Database connection URL | H2 in-memory |
| `DATABASE_USERNAME` | Database username | `sa` |
| `DATABASE_PASSWORD` | Database password | (empty) |

### PostgreSQL Setup
```bash
# Set environment variables
export SPRING_PROFILES_ACTIVE=prod
export DATABASE_URL=jdbc:postgresql://localhost:5432/travel_management
export DATABASE_USERNAME=travel_user
export DATABASE_PASSWORD=your_password

# Run application
mvn spring-boot:run
```

## API Endpoints

### Web Interface
- `GET /` - Trip listing and dashboard
- `GET /add` - Add new trip form
- `GET /edit/{id}` - Edit trip form
- `POST /save` - Save trip
- `POST /delete/{id}` - Delete trip
- `GET /search` - Search trips
- `GET /export` - Export to CSV

### Monitoring
- `GET /actuator/health` - Application health
- `GET /actuator/metrics` - Application metrics
- `GET /monitoring/dashboard` - Web monitoring interface

## Development

### Running Tests
```bash
mvn test
```

### Building for Production
```bash
mvn clean package
java -jar target/travel-management-0.0.1-SNAPSHOT.jar
```

### Database Profiles
- **default**: H2 in-memory (development)
- **docker**: PostgreSQL with Docker Compose
- **prod**: External PostgreSQL/MySQL

## Project Structure

```
src/
├── main/java/com/example/travel/
│   ├── controller/          # Web controllers
│   ├── service/            # Business logic
│   ├── repository/         # Data access
│   ├── model/              # JPA entities
│   ├── config/             # Configuration
│   └── validation/         # Custom validators
├── main/resources/
│   ├── templates/          # Thymeleaf templates
│   ├── static/             # CSS, JS, images
│   └── db/migration/       # Database migrations
└── test/                   # Test classes
```

## Monitoring & Health

The application includes comprehensive monitoring:

- **Health Checks**: Database connectivity, disk space
- **Metrics**: Business metrics, performance counters
- **Logging**: Structured JSON logs with correlation IDs
- **Security**: Request monitoring and violation tracking

## Contributing

1. Fork the repository
2. Create a feature branch
3. Commit your changes
4. Push to the branch
5. Create a Pull Request

## License

This project is licensed under the MIT License.

---

**TripEase** - Making travel management simple and efficient! ✈️
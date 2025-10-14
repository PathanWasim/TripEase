# TripEase - Travel Management System

A comprehensive Spring Boot web application for managing personal travel records with advanced features including CRUD operations, search functionality, dashboard analytics, security, and monitoring.

## 🚀 Features

### Core Functionality
- ✅ **Trip Management**: Complete CRUD operations for travel records
- ✅ **Advanced Search**: Filter trips by destination, dates, cost, and duration
- ✅ **Dashboard Analytics**: Statistics, charts, and travel insights
- ✅ **CSV Export**: Export filtered trip data with custom formatting
- ✅ **Responsive Design**: Mobile-first UI with Bootstrap 5

### Security & Quality
- ✅ **Spring Security**: CSRF protection and security headers
- ✅ **Input Sanitization**: XSS and injection attack prevention
- ✅ **Validation**: Comprehensive form and data validation
- ✅ **Error Handling**: Global exception handling with user-friendly messages

### Monitoring & Operations
- ✅ **Application Monitoring**: Spring Boot Actuator with custom metrics
- ✅ **Structured Logging**: JSON logging with correlation IDs
- ✅ **Health Checks**: Database and system health monitoring
- ✅ **Performance Metrics**: Request timing and business metrics

### Database Support
- ✅ **H2 Database**: In-memory database for development
- ✅ **PostgreSQL**: Production database with Flyway migrations
- ✅ **MySQL**: Alternative production database option

## 🛠 Technology Stack

### Backend
- **Java 17+**
- **Spring Boot 3.2.0**
- **Spring Web MVC**
- **Spring Data JPA**
- **Spring Security**
- **Spring Boot Actuator**
- **Flyway** (database migrations)

### Frontend
- **Thymeleaf** (server-side templating)
- **Bootstrap 5** (responsive UI framework)
- **Chart.js** (data visualization)
- **Vanilla JavaScript** (client-side interactions)

### Monitoring & Observability
- **Micrometer** (metrics collection)
- **Prometheus** (metrics storage)
- **Grafana** (metrics visualization)
- **Logback** (structured logging)

### Build & Deployment
- **Maven** (build tool)
- **Docker** (containerization)
- **Docker Compose** (local development)
- **Kubernetes** (orchestration)

## 🚀 Quick Start

### Prerequisites
- Java 17 or higher
- Maven 3.6 or higher
- Docker (optional, for containerized deployment)

### Local Development

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd travel-management-system
   ```

2. **Run with Maven**
   ```bash
   mvn spring-boot:run
   ```

3. **Access the application**
   - Application: http://localhost:8080
   - H2 Console: http://localhost:8080/h2-console
   - Monitoring: http://localhost:8080/monitoring/dashboard
   - Health Check: http://localhost:8080/actuator/health

### Docker Development Environment

1. **Start all services**
   ```bash
   docker-compose up -d
   ```

2. **Access services**
   - Application: http://localhost:8080
   - Monitoring Dashboard: http://localhost:8080/monitoring/dashboard
   - Prometheus: http://localhost:9090
   - Grafana: http://localhost:3000 (admin/admin)
   - pgAdmin: http://localhost:5050 (admin@tripease.com/admin)
   - phpMyAdmin: http://localhost:8081

3. **View logs**
   ```bash
   docker-compose logs -f app
   ```

4. **Stop services**
   ```bash
   docker-compose down
   ```

## 📁 Project Structure

```
travel-management-system/
├── src/main/java/com/example/travel/
│   ├── TravelManagementApplication.java
│   ├── aspect/              # AOP logging aspects
│   ├── config/              # Configuration classes
│   ├── controller/          # Web controllers
│   ├── dto/                 # Data transfer objects
│   ├── exception/           # Exception handling
│   ├── model/               # JPA entities
│   ├── repository/          # Data access layer
│   ├── service/             # Business logic
│   └── validation/          # Custom validators
├── src/main/resources/
│   ├── application*.properties  # Configuration files
│   ├── db/migration/           # Flyway migrations
│   ├── templates/              # Thymeleaf templates
│   ├── static/                 # CSS, JS, images
│   └── logback-spring.xml      # Logging configuration
├── src/test/                   # Test classes
├── docker/                     # Docker configurations
├── k8s/                        # Kubernetes manifests
├── scripts/                    # Build and deployment scripts
├── docker-compose.yml          # Local development environment
├── Dockerfile                  # Container image definition
└── README.md
```

## 🔧 Configuration

### Application Profiles

- **default**: H2 in-memory database for development
- **docker**: PostgreSQL with Docker Compose
- **prod**: Production configuration with external database

### Environment Variables

| Variable | Description | Default |
|----------|-------------|---------|
| `SPRING_PROFILES_ACTIVE` | Active Spring profile | `default` |
| `DATABASE_URL` | Database connection URL | H2 in-memory |
| `DATABASE_USERNAME` | Database username | `sa` |
| `DATABASE_PASSWORD` | Database password | (empty) |
| `JAVA_OPTS` | JVM options | `-Xmx512m -Xms256m` |

### Database Configuration

#### H2 (Development)
```properties
spring.datasource.url=jdbc:h2:mem:travelDB
spring.datasource.username=sa
spring.datasource.password=
```

#### PostgreSQL (Production)
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/travel_management
spring.datasource.username=travel_user
spring.datasource.password=travel_password
```

## 🚢 Deployment

### Docker Build

```bash
# Build application
./scripts/build.sh

# Or manually
mvn clean package -DskipTests
docker build -t travel-management:latest .
```

### Local Deployment

```bash
# Using deployment script
./scripts/deploy.sh local

# Or using Docker Compose directly
docker-compose up -d
```

### Kubernetes Deployment

```bash
# Deploy to Kubernetes
./scripts/deploy.sh kubernetes

# Or manually
kubectl apply -f k8s/
```

### Production Deployment

1. **Build and tag image**
   ```bash
   docker build -t your-registry/travel-management:v1.0.0 .
   docker push your-registry/travel-management:v1.0.0
   ```

2. **Update production configuration**
   - Set environment variables
   - Configure external database
   - Set up SSL certificates
   - Configure monitoring

3. **Deploy with orchestration tool**
   - Kubernetes: Update image in deployment manifest
   - Docker Swarm: Update service with new image
   - Cloud platforms: Follow platform-specific deployment process

## 📊 Monitoring

### Application Metrics

The application exposes comprehensive metrics via Spring Boot Actuator:

- **Business Metrics**: Trips created/updated/deleted, searches performed
- **Performance Metrics**: Database operation times, search performance
- **Security Metrics**: Validation errors, security violations
- **System Metrics**: JVM, HTTP requests, database connections

### Endpoints

- `/actuator/health` - Application health status
- `/actuator/metrics` - Application metrics
- `/actuator/prometheus` - Prometheus-formatted metrics
- `/monitoring/dashboard` - Web-based monitoring dashboard

### Logging

Structured JSON logging with:
- Correlation IDs for request tracing
- Performance timing
- Security event logging
- Error tracking with stack traces

## 🔒 Security

### Implemented Security Features

- **CSRF Protection**: Enabled for all state-changing operations
- **Security Headers**: CSP, XSS protection, clickjacking prevention
- **Input Sanitization**: XSS and injection attack prevention
- **Session Security**: Secure session management
- **Rate Limiting**: Basic rate limiting for input validation

### Security Configuration

The application includes comprehensive security configuration:
- Spring Security with custom configuration
- Input sanitization service
- Security headers filter
- Request logging with security monitoring

## 🧪 Testing

### Running Tests

```bash
# Run all tests
mvn test

# Run specific test class
mvn test -Dtest=TripServiceTest

# Run with coverage
mvn test jacoco:report
```

### Test Categories

- **Unit Tests**: Service layer and utility classes
- **Integration Tests**: Repository and web layer tests
- **Security Tests**: Security configuration validation

## 📈 Performance

### Optimization Features

- **Connection Pooling**: Optimized database connections
- **Caching**: Thymeleaf template caching in production
- **Compression**: HTTP response compression
- **Async Processing**: Async logging and metrics collection

### Performance Monitoring

- Method-level timing with AOP
- Database query performance tracking
- HTTP request/response timing
- Custom business metrics

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/amazing-feature`)
3. Commit your changes (`git commit -m 'Add amazing feature'`)
4. Push to the branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

## 📄 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## 🆘 Support

### Common Issues

1. **Port already in use**: Change the port in `application.properties`
2. **Database connection issues**: Check database configuration and credentials
3. **Memory issues**: Adjust JVM heap size with `JAVA_OPTS`

### Getting Help

- Check the application logs in `/app/logs/`
- Use the monitoring dashboard at `/monitoring/dashboard`
- Check health status at `/actuator/health`

### Useful Commands

```bash
# Check application status
curl http://localhost:8080/actuator/health

# View application metrics
curl http://localhost:8080/actuator/metrics

# Check logs
docker-compose logs -f app

# Restart application
docker-compose restart app
```

---

**TripEase** - Making travel management simple and efficient! ✈️
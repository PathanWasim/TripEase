# Database Setup Guide for TripEase

This guide explains how to set up and configure databases for the TripEase Travel Management System.

## Supported Databases

- **H2** (Development/Testing) - In-memory database
- **MySQL 8.0+** (Production)
- **PostgreSQL 15+** (Production)

## Quick Start with Docker

### Prerequisites
- Docker and Docker Compose installed
- Ports 3306 (MySQL), 5432 (PostgreSQL), 8081 (phpMyAdmin), 5050 (pgAdmin) available

### Start Database Services
```bash
# Start all database services
docker-compose up -d

# Start only MySQL
docker-compose up -d mysql phpmyadmin

# Start only PostgreSQL
docker-compose up -d postgres pgadmin
```

### Database Access
- **MySQL**: localhost:3306
  - Username: `tripease_user`
  - Password: `tripease_password`
  - Database: `tripease_dev`
  - Web UI: http://localhost:8081 (phpMyAdmin)

- **PostgreSQL**: localhost:5432
  - Username: `tripease_user`
  - Password: `tripease_password`
  - Database: `tripease_dev`
  - Web UI: http://localhost:5050 (pgAdmin)
    - Email: admin@tripease.com
    - Password: admin

## Application Configuration

### Running with Different Databases

#### H2 (Default - Development)
```bash
mvn spring-boot:run
# or
java -jar target/travel-management-*.jar
```

#### MySQL
```bash
mvn spring-boot:run -Dspring.profiles.active=mysql
# or
java -jar target/travel-management-*.jar --spring.profiles.active=mysql
```

#### PostgreSQL
```bash
mvn spring-boot:run -Dspring.profiles.active=postgres
# or
java -jar target/travel-management-*.jar --spring.profiles.active=postgres
```

#### Production
```bash
mvn spring-boot:run -Dspring.profiles.active=prod
# or
java -jar target/travel-management-*.jar --spring.profiles.active=prod
```

## Environment Variables

### MySQL Production Configuration
```bash
export DATABASE_URL="jdbc:mysql://your-mysql-host:3306/tripease_prod?useSSL=true&serverTimezone=UTC"
export DATABASE_USERNAME="your_username"
export DATABASE_PASSWORD="your_password"
export SPRING_PROFILES_ACTIVE="prod"
```

### PostgreSQL Production Configuration
```bash
export DATABASE_URL="jdbc:postgresql://your-postgres-host:5432/tripease_prod"
export DATABASE_USERNAME="your_username"
export DATABASE_PASSWORD="your_password"
export SPRING_PROFILES_ACTIVE="postgres,prod"
```

### Additional Configuration Options
```bash
# Database Connection Pool
export DB_POOL_SIZE=20
export DB_POOL_MIN_IDLE=5
export DB_CONNECTION_TIMEOUT=30000

# Logging
export LOG_LEVEL=INFO
export SQL_LOG_LEVEL=WARN

# Application Features
export EXPORT_ENABLED=true
export DASHBOARD_ENABLED=true
export SEARCH_ENABLED=true
```

## Manual Database Setup

### MySQL Setup
```sql
-- Create database
CREATE DATABASE tripease_prod CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- Create user
CREATE USER 'tripease_user'@'%' IDENTIFIED BY 'your_secure_password';

-- Grant permissions
GRANT ALL PRIVILEGES ON tripease_prod.* TO 'tripease_user'@'%';
FLUSH PRIVILEGES;
```

### PostgreSQL Setup
```sql
-- Create user
CREATE USER tripease_user WITH PASSWORD 'your_secure_password';

-- Create database
CREATE DATABASE tripease_prod OWNER tripease_user;

-- Grant permissions
GRANT ALL PRIVILEGES ON DATABASE tripease_prod TO tripease_user;
```

## Database Migration

The application uses Flyway for database migrations. Migrations are automatically applied on startup.

### Migration Files Location
- **MySQL**: `src/main/resources/db/migration/`
- **PostgreSQL**: `src/main/resources/db/migration/postgresql/`

### Manual Migration Commands
```bash
# Run migrations manually
mvn flyway:migrate -Dflyway.url=jdbc:mysql://localhost:3306/tripease_dev -Dflyway.user=tripease_user -Dflyway.password=tripease_password

# Check migration status
mvn flyway:info -Dflyway.url=jdbc:mysql://localhost:3306/tripease_dev -Dflyway.user=tripease_user -Dflyway.password=tripease_password
```

## Health Checks

The application provides database health checks via Spring Boot Actuator:

```bash
# Check overall health
curl http://localhost:8080/actuator/health

# Check database-specific health
curl http://localhost:8080/actuator/health/db
```

## Performance Tuning

### MySQL Optimization
```properties
# Connection Pool Settings
spring.datasource.hikari.maximum-pool-size=20
spring.datasource.hikari.minimum-idle=5
spring.datasource.hikari.connection-timeout=30000

# MySQL-specific JPA settings
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.MySQLDialect
spring.jpa.properties.hibernate.jdbc.batch_size=25
```

### PostgreSQL Optimization
```properties
# Connection Pool Settings
spring.datasource.hikari.maximum-pool-size=20
spring.datasource.hikari.minimum-idle=5

# PostgreSQL-specific JPA settings
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.PostgreSQLDialect
spring.jpa.properties.hibernate.temp.use_jdbc_metadata_defaults=false
```

## Backup and Recovery

### MySQL Backup
```bash
# Create backup
mysqldump -u tripease_user -p tripease_prod > backup_$(date +%Y%m%d_%H%M%S).sql

# Restore backup
mysql -u tripease_user -p tripease_prod < backup_20241201_120000.sql
```

### PostgreSQL Backup
```bash
# Create backup
pg_dump -U tripease_user -h localhost tripease_prod > backup_$(date +%Y%m%d_%H%M%S).sql

# Restore backup
psql -U tripease_user -h localhost tripease_prod < backup_20241201_120000.sql
```

## Troubleshooting

### Common Issues

1. **Connection Refused**
   - Check if database service is running
   - Verify connection parameters (host, port, credentials)
   - Check firewall settings

2. **Migration Failures**
   - Check Flyway migration logs
   - Verify database user has sufficient privileges
   - Ensure migration files are properly formatted

3. **Performance Issues**
   - Monitor connection pool usage
   - Check database query performance
   - Review index usage and optimization

### Useful Commands

```bash
# Check application logs
tail -f logs/tripease.log

# Monitor database connections
# MySQL
SHOW PROCESSLIST;

# PostgreSQL
SELECT * FROM pg_stat_activity;

# Check table sizes
# MySQL
SELECT table_name, ROUND(((data_length + index_length) / 1024 / 1024), 2) AS 'Size (MB)' 
FROM information_schema.tables 
WHERE table_schema = 'tripease_prod';

# PostgreSQL
SELECT schemaname,tablename,attname,n_distinct,correlation 
FROM pg_stats 
WHERE schemaname = 'public';
```

## Security Considerations

1. **Use strong passwords** for database users
2. **Enable SSL/TLS** for database connections in production
3. **Restrict database access** to application servers only
4. **Regular security updates** for database software
5. **Monitor database access logs** for suspicious activity
6. **Use connection pooling** to prevent connection exhaustion attacks
7. **Implement proper backup encryption** for sensitive data
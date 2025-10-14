# TripEase Deployment Guide

This guide provides detailed instructions for deploying the Travel Management System in various environments.

## 📋 Prerequisites

### System Requirements

- **Java**: OpenJDK 17 or higher
- **Memory**: Minimum 512MB RAM, Recommended 1GB+
- **Storage**: 1GB free space for application and logs
- **Network**: HTTP/HTTPS access on configured ports

### Development Tools

- **Maven**: 3.6 or higher
- **Docker**: 20.10 or higher (for containerized deployment)
- **Docker Compose**: 2.0 or higher
- **kubectl**: Latest version (for Kubernetes deployment)

## 🚀 Deployment Options

### 1. Local Development

#### Quick Start
```bash
# Clone repository
git clone <repository-url>
cd travel-management-system

# Run with Maven
mvn spring-boot:run
```

#### With External Database
```bash
# Start PostgreSQL with Docker
docker run -d \
  --name postgres-dev \
  -e POSTGRES_DB=travel_management \
  -e POSTGRES_USER=travel_user \
  -e POSTGRES_PASSWORD=travel_password \
  -p 5432:5432 \
  postgres:15

# Run application with PostgreSQL profile
mvn spring-boot:run -Dspring-boot.run.profiles=prod \
  -Dspring-boot.run.arguments="--DATABASE_URL=jdbc:postgresql://localhost:5432/travel_management --DATABASE_USERNAME=travel_user --DATABASE_PASSWORD=travel_password"
```

### 2. Docker Deployment

#### Single Container
```bash
# Build image
docker build -t travel-management:latest .

# Run container
docker run -d \
  --name travel-management \
  -p 8080:8080 \
  -e SPRING_PROFILES_ACTIVE=prod \
  -e DATABASE_URL=jdbc:postgresql://host.docker.internal:5432/travel_management \
  -e DATABASE_USERNAME=travel_user \
  -e DATABASE_PASSWORD=travel_password \
  travel-management:latest
```

#### Docker Compose (Recommended)
```bash
# Start all services
docker-compose up -d

# View logs
docker-compose logs -f app

# Stop services
docker-compose down
```

### 3. Kubernetes Deployment

#### Prerequisites
- Kubernetes cluster (1.20+)
- kubectl configured
- Container registry access

#### Step-by-Step Deployment

1. **Build and Push Image**
   ```bash
   # Build image
   docker build -t your-registry/travel-management:v1.0.0 .
   
   # Push to registry
   docker push your-registry/travel-management:v1.0.0
   ```

2. **Update Kubernetes Manifests**
   ```bash
   # Update image in k8s/deployment.yaml
   sed -i 's|travel-management:latest|your-registry/travel-management:v1.0.0|g' k8s/deployment.yaml
   ```

3. **Deploy to Kubernetes**
   ```bash
   # Create namespace
   kubectl apply -f k8s/namespace.yaml
   
   # Deploy application
   kubectl apply -f k8s/
   
   # Check deployment status
   kubectl get pods -n travel-management
   kubectl rollout status deployment/travel-management-app -n travel-management
   ```

4. **Access Application**
   ```bash
   # Port forward for testing
   kubectl port-forward -n travel-management svc/travel-management-service 8080:80
   
   # Or access via NodePort
   kubectl get svc -n travel-management travel-management-nodeport
   ```

### 4. Cloud Platform Deployment

#### AWS ECS

1. **Create Task Definition**
   ```json
   {
     "family": "travel-management",
     "networkMode": "awsvpc",
     "requiresCompatibilities": ["FARGATE"],
     "cpu": "512",
     "memory": "1024",
     "executionRoleArn": "arn:aws:iam::account:role/ecsTaskExecutionRole",
     "containerDefinitions": [
       {
         "name": "travel-management",
         "image": "your-registry/travel-management:v1.0.0",
         "portMappings": [
           {
             "containerPort": 8080,
             "protocol": "tcp"
           }
         ],
         "environment": [
           {
             "name": "SPRING_PROFILES_ACTIVE",
             "value": "prod"
           }
         ],
         "logConfiguration": {
           "logDriver": "awslogs",
           "options": {
             "awslogs-group": "/ecs/travel-management",
             "awslogs-region": "us-east-1",
             "awslogs-stream-prefix": "ecs"
           }
         }
       }
     ]
   }
   ```

2. **Create Service**
   ```bash
   aws ecs create-service \
     --cluster your-cluster \
     --service-name travel-management \
     --task-definition travel-management:1 \
     --desired-count 2 \
     --launch-type FARGATE \
     --network-configuration "awsvpcConfiguration={subnets=[subnet-12345],securityGroups=[sg-12345],assignPublicIp=ENABLED}"
   ```

#### Google Cloud Run

```bash
# Build and deploy
gcloud run deploy travel-management \
  --image gcr.io/your-project/travel-management:v1.0.0 \
  --platform managed \
  --region us-central1 \
  --allow-unauthenticated \
  --set-env-vars SPRING_PROFILES_ACTIVE=prod \
  --memory 1Gi \
  --cpu 1 \
  --max-instances 10
```

#### Azure Container Instances

```bash
az container create \
  --resource-group myResourceGroup \
  --name travel-management \
  --image your-registry/travel-management:v1.0.0 \
  --cpu 1 \
  --memory 1 \
  --ports 8080 \
  --environment-variables SPRING_PROFILES_ACTIVE=prod \
  --dns-name-label travel-management-app
```

## 🔧 Configuration

### Environment Variables

| Variable | Description | Default | Required |
|----------|-------------|---------|----------|
| `SPRING_PROFILES_ACTIVE` | Active Spring profile | `default` | No |
| `DATABASE_URL` | Database connection URL | H2 in-memory | No |
| `DATABASE_USERNAME` | Database username | `sa` | No |
| `DATABASE_PASSWORD` | Database password | (empty) | No |
| `JAVA_OPTS` | JVM options | `-Xmx512m -Xms256m` | No |
| `SERVER_PORT` | Application port | `8080` | No |
| `MANAGEMENT_PORT` | Management port | `8081` | No |

### Database Configuration

#### PostgreSQL (Recommended)
```bash
# Environment variables
DATABASE_URL=jdbc:postgresql://localhost:5432/travel_management
DATABASE_USERNAME=travel_user
DATABASE_PASSWORD=secure_password

# Or in application-prod.properties
spring.datasource.url=jdbc:postgresql://localhost:5432/travel_management
spring.datasource.username=travel_user
spring.datasource.password=secure_password
```

#### MySQL
```bash
# Environment variables
DATABASE_URL=jdbc:mysql://localhost:3306/travel_management
DATABASE_USERNAME=travel_user
DATABASE_PASSWORD=secure_password

# Additional configuration
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.MySQLDialect
```

### SSL/TLS Configuration

#### Application-Level SSL
```properties
# application-prod.properties
server.ssl.enabled=true
server.ssl.key-store=classpath:keystore.p12
server.ssl.key-store-password=password
server.ssl.key-store-type=PKCS12
server.ssl.key-alias=tomcat
```

#### Reverse Proxy (Recommended)
Use nginx or cloud load balancer for SSL termination:

```nginx
server {
    listen 443 ssl;
    server_name travel.yourdomain.com;
    
    ssl_certificate /path/to/certificate.crt;
    ssl_certificate_key /path/to/private.key;
    
    location / {
        proxy_pass http://localhost:8080;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
    }
}
```

## 📊 Monitoring Setup

### Prometheus Configuration

1. **Add Prometheus scrape config**
   ```yaml
   scrape_configs:
     - job_name: 'travel-management'
       metrics_path: '/actuator/prometheus'
       static_configs:
         - targets: ['app:8081']
   ```

2. **Start Prometheus**
   ```bash
   docker run -d \
     --name prometheus \
     -p 9090:9090 \
     -v ./prometheus.yml:/etc/prometheus/prometheus.yml \
     prom/prometheus
   ```

### Grafana Dashboard

1. **Import Dashboard**
   - Use dashboard ID: 4701 (JVM Micrometer)
   - Or create custom dashboard with application metrics

2. **Configure Data Source**
   - URL: `http://prometheus:9090`
   - Access: Server (default)

### Log Aggregation

#### ELK Stack
```yaml
# docker-compose.yml addition
elasticsearch:
  image: docker.elastic.co/elasticsearch/elasticsearch:8.5.0
  environment:
    - discovery.type=single-node
    - xpack.security.enabled=false

logstash:
  image: docker.elastic.co/logstash/logstash:8.5.0
  volumes:
    - ./logstash.conf:/usr/share/logstash/pipeline/logstash.conf

kibana:
  image: docker.elastic.co/kibana/kibana:8.5.0
  ports:
    - "5601:5601"
```

## 🔒 Security Considerations

### Production Security Checklist

- [ ] **Database Security**
  - [ ] Use strong passwords
  - [ ] Enable SSL connections
  - [ ] Restrict network access
  - [ ] Regular backups

- [ ] **Application Security**
  - [ ] Enable HTTPS
  - [ ] Configure security headers
  - [ ] Set secure session cookies
  - [ ] Disable debug endpoints in production

- [ ] **Infrastructure Security**
  - [ ] Use non-root containers
  - [ ] Scan images for vulnerabilities
  - [ ] Network segmentation
  - [ ] Regular security updates

### Security Configuration

```properties
# application-prod.properties
# Security headers
server.servlet.session.cookie.secure=true
server.servlet.session.cookie.http-only=true
server.servlet.session.timeout=30m

# Actuator security
management.endpoints.web.exposure.include=health,info,metrics,prometheus
management.endpoint.health.show-details=never
management.security.enabled=true
```

## 🚨 Troubleshooting

### Common Issues

#### Application Won't Start
```bash
# Check logs
docker logs travel-management

# Common causes:
# 1. Port already in use
# 2. Database connection failure
# 3. Insufficient memory
# 4. Missing environment variables
```

#### Database Connection Issues
```bash
# Test database connectivity
docker exec -it postgres-container psql -U travel_user -d travel_management

# Check network connectivity
docker network ls
docker network inspect bridge
```

#### Memory Issues
```bash
# Increase JVM heap size
export JAVA_OPTS="-Xmx1g -Xms512m"

# Monitor memory usage
docker stats travel-management
```

#### Performance Issues
```bash
# Check application metrics
curl http://localhost:8080/actuator/metrics

# Monitor database performance
# Check slow query logs
# Analyze connection pool metrics
```

### Health Checks

```bash
# Application health
curl http://localhost:8080/actuator/health

# Database health
curl http://localhost:8080/actuator/health/db

# Detailed health (if enabled)
curl http://localhost:8080/actuator/health?show-details=true
```

### Log Analysis

```bash
# View application logs
docker logs -f travel-management

# Search for errors
docker logs travel-management 2>&1 | grep ERROR

# Monitor real-time logs
tail -f /app/logs/travel-management.log | grep ERROR
```

## 📈 Performance Tuning

### JVM Tuning

```bash
# Production JVM options
JAVA_OPTS="-Xmx1g -Xms512m -XX:+UseG1GC -XX:MaxGCPauseMillis=200 -XX:+HeapDumpOnOutOfMemoryError"
```

### Database Tuning

```sql
-- PostgreSQL optimization
ALTER SYSTEM SET shared_buffers = '256MB';
ALTER SYSTEM SET effective_cache_size = '1GB';
ALTER SYSTEM SET maintenance_work_mem = '64MB';
ALTER SYSTEM SET checkpoint_completion_target = 0.9;
ALTER SYSTEM SET wal_buffers = '16MB';
```

### Connection Pool Tuning

```properties
# HikariCP configuration
spring.datasource.hikari.maximum-pool-size=20
spring.datasource.hikari.minimum-idle=5
spring.datasource.hikari.idle-timeout=300000
spring.datasource.hikari.max-lifetime=600000
spring.datasource.hikari.connection-timeout=30000
```

## 🔄 Backup and Recovery

### Database Backup

```bash
# PostgreSQL backup
pg_dump -h localhost -U travel_user travel_management > backup.sql

# Automated backup script
#!/bin/bash
DATE=$(date +%Y%m%d_%H%M%S)
pg_dump -h localhost -U travel_user travel_management > "backup_${DATE}.sql"
```

### Application Data Export

```bash
# Export trips to CSV
curl "http://localhost:8080/export" -o trips_backup.csv
```

### Disaster Recovery

1. **Database Recovery**
   ```bash
   # Restore from backup
   psql -h localhost -U travel_user travel_management < backup.sql
   ```

2. **Application Recovery**
   ```bash
   # Redeploy application
   docker-compose up -d
   
   # Verify health
   curl http://localhost:8080/actuator/health
   ```

## 📞 Support

### Getting Help

1. **Check application logs**: `/app/logs/travel-management.log`
2. **Monitor health endpoint**: `/actuator/health`
3. **Review metrics**: `/monitoring/dashboard`
4. **Check system resources**: CPU, memory, disk space

### Useful Commands

```bash
# Application status
docker ps | grep travel-management

# Resource usage
docker stats travel-management

# Network connectivity
docker exec travel-management curl -f http://localhost:8080/actuator/health

# Database connectivity
docker exec postgres-container pg_isready -U travel_user
```

---

For additional support, refer to the main [README.md](README.md) and [API.md](API.md) documentation.
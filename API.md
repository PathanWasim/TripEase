# TripEase API Documentation

This document describes the REST endpoints and web interface of the Travel Management System.

## Base URL

- **Local Development**: `http://localhost:8080`
- **Docker**: `http://localhost:8080`
- **Production**: `https://your-domain.com`

## Web Interface Endpoints

### Trip Management

| Method | Endpoint | Description | Parameters |
|--------|----------|-------------|------------|
| GET | `/` | Home page with trip list | `page`, `size`, `sort` |
| GET | `/add` | Add new trip form | - |
| POST | `/save` | Save new trip | Trip form data |
| GET | `/edit/{id}` | Edit trip form | `id` - Trip ID |
| POST | `/update/{id}` | Update existing trip | `id` - Trip ID, Trip form data |
| POST | `/delete/{id}` | Delete trip | `id` - Trip ID |

### Search and Filtering

| Method | Endpoint | Description | Parameters |
|--------|----------|-------------|------------|
| GET | `/search` | Search trips | `destination`, `startDate`, `endDate`, `minCost`, `maxCost` |
| GET | `/filter` | Advanced filtering | Multiple filter criteria |

### Dashboard and Analytics

| Method | Endpoint | Description | Parameters |
|--------|----------|-------------|------------|
| GET | `/dashboard` | Analytics dashboard | - |
| GET | `/statistics` | Trip statistics | - |

### Export Functionality

| Method | Endpoint | Description | Parameters |
|--------|----------|-------------|------------|
| GET | `/export` | Export trips to CSV | Search/filter parameters |
| GET | `/export/csv` | Direct CSV download | Search/filter parameters |

### Monitoring and Health

| Method | Endpoint | Description | Parameters |
|--------|----------|-------------|------------|
| GET | `/monitoring/dashboard` | System monitoring dashboard | - |
| GET | `/monitoring/health` | Health check (JSON) | - |
| GET | `/monitoring/metrics` | Application metrics (JSON) | - |
| GET | `/monitoring/status` | System status for load balancers | - |

## Actuator Endpoints

### Health and Status

| Method | Endpoint | Description | Response Format |
|--------|----------|-------------|-----------------|
| GET | `/actuator/health` | Application health | JSON |
| GET | `/actuator/info` | Application information | JSON |
| GET | `/actuator/metrics` | Available metrics | JSON |
| GET | `/actuator/metrics/{name}` | Specific metric | JSON |

### Monitoring

| Method | Endpoint | Description | Response Format |
|--------|----------|-------------|-----------------|
| GET | `/actuator/prometheus` | Prometheus metrics | Text/Plain |
| GET | `/actuator/loggers` | Logger configuration | JSON |
| GET | `/actuator/env` | Environment properties | JSON |

## Data Models

### Trip Entity

```json
{
  "id": 1,
  "destination": "Paris, France",
  "startDate": "2024-06-15",
  "endDate": "2024-06-22",
  "cost": 1500.00,
  "createdAt": "2024-01-15T10:30:00",
  "updatedAt": "2024-01-15T10:30:00"
}
```

### Trip Statistics

```json
{
  "totalTrips": 25,
  "totalCost": 15000.00,
  "averageCost": 600.00,
  "costByDestination": {
    "Paris, France": 3000.00,
    "Tokyo, Japan": 2500.00
  },
  "tripCountByDestination": {
    "Paris, France": 2,
    "Tokyo, Japan": 1
  },
  "tripsByMonth": {
    "1": 3,
    "2": 2,
    "3": 4
  },
  "mostExpensiveDestination": "Paris, France",
  "mostVisitedDestination": "Paris, France",
  "highestTripCost": 2000.00,
  "lowestTripCost": 200.00
}
```

### Health Check Response

```json
{
  "status": "UP",
  "components": {
    "db": {
      "status": "UP",
      "details": {
        "database": "H2",
        "validationQuery": "isValid()"
      }
    },
    "diskSpace": {
      "status": "UP",
      "details": {
        "total": 250685575168,
        "free": 71384104960,
        "threshold": 10485760,
        "exists": true
      }
    }
  }
}
```

## Form Data Formats

### Trip Form

```html
<form method="POST" action="/save">
  <input type="hidden" name="_csrf" value="${_csrf.token}">
  <input type="text" name="destination" required>
  <input type="date" name="startDate" required>
  <input type="date" name="endDate" required>
  <input type="number" name="cost" step="0.01" min="0" required>
</form>
```

### Search Form

```html
<form method="GET" action="/search">
  <input type="text" name="destination" placeholder="Destination">
  <input type="date" name="startDate" placeholder="Start Date">
  <input type="date" name="endDate" placeholder="End Date">
  <input type="number" name="minCost" placeholder="Min Cost">
  <input type="number" name="maxCost" placeholder="Max Cost">
</form>
```

## Error Responses

### Validation Errors

```json
{
  "timestamp": "2024-01-15T10:30:00.000+00:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "path": "/save",
  "errors": [
    {
      "field": "destination",
      "message": "Destination is required"
    },
    {
      "field": "cost",
      "message": "Cost must be a positive value"
    }
  ]
}
```

### Not Found Error

```json
{
  "timestamp": "2024-01-15T10:30:00.000+00:00",
  "status": 404,
  "error": "Not Found",
  "message": "Trip not found with ID: 999",
  "path": "/edit/999"
}
```

## Security

### CSRF Protection

All state-changing operations (POST, PUT, DELETE) require CSRF tokens:

```html
<meta name="_csrf" content="${_csrf.token}">
<meta name="_csrf_header" content="${_csrf.headerName}">
```

### Security Headers

The application automatically adds security headers:

- `Content-Security-Policy`
- `X-Content-Type-Options: nosniff`
- `X-Frame-Options: DENY`
- `X-XSS-Protection: 1; mode=block`
- `Strict-Transport-Security`

### Input Sanitization

All user inputs are automatically sanitized to prevent:
- XSS attacks
- SQL injection
- HTML injection
- Script injection

## Rate Limiting

Basic rate limiting is implemented:
- Maximum 100 requests per minute per client IP
- Applies to input validation operations
- Returns HTTP 429 when limit exceeded

## Monitoring Metrics

### Business Metrics

- `trips.created` - Counter of trips created
- `trips.updated` - Counter of trips updated
- `trips.deleted` - Counter of trips deleted
- `searches.performed` - Counter of search operations
- `exports.csv` - Counter of CSV exports

### Performance Metrics

- `database.operations` - Timer for database operations
- `search.operations` - Timer for search operations
- `export.csv.operations` - Timer for CSV export operations
- `http.server.requests` - HTTP request metrics

### Security Metrics

- `validation.errors` - Counter of validation errors
- `security.violations` - Counter of security violations

## Usage Examples

### Create a New Trip

```bash
curl -X POST http://localhost:8080/save \
  -H "Content-Type: application/x-www-form-urlencoded" \
  -d "destination=Tokyo, Japan&startDate=2024-07-01&endDate=2024-07-10&cost=2500.00&_csrf=TOKEN"
```

### Search Trips

```bash
curl "http://localhost:8080/search?destination=Paris&startDate=2024-01-01&endDate=2024-12-31"
```

### Export to CSV

```bash
curl "http://localhost:8080/export?destination=Paris" -o trips.csv
```

### Check Health

```bash
curl http://localhost:8080/actuator/health
```

### Get Metrics

```bash
curl http://localhost:8080/actuator/metrics/trips.created
```

## Integration Examples

### JavaScript AJAX with CSRF

```javascript
// Get CSRF token
const token = document.querySelector('meta[name="_csrf"]').getAttribute('content');
const header = document.querySelector('meta[name="_csrf_header"]').getAttribute('content');

// Make secure AJAX request
fetch('/api/trips', {
  method: 'POST',
  headers: {
    'Content-Type': 'application/json',
    [header]: token
  },
  body: JSON.stringify(tripData)
});
```

### Monitoring Integration

```bash
# Prometheus scraping configuration
scrape_configs:
  - job_name: 'travel-management'
    metrics_path: '/actuator/prometheus'
    static_configs:
      - targets: ['localhost:8080']
```

## Browser Compatibility

- Chrome 90+
- Firefox 88+
- Safari 14+
- Edge 90+

## Mobile Support

The application is fully responsive and supports:
- Touch interactions
- Mobile-optimized forms
- Responsive tables
- Mobile navigation

---

For more information, see the main [README.md](README.md) file.
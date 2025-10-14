# 🌟 TripEase - Travel Management System

A modern, professional Spring Boot web application for managing personal travel records with comprehensive analytics, Indian currency support, and beautiful UI design.

## ✨ Key Features

### 🎯 Core Functionality
- **Complete Trip Management**: Create, read, update, and delete travel records
- **Indian Currency Support**: Native ₹ formatting with lakhs and crores display
- **Persistent Data Storage**: File-based H2 database - your data survives restarts!
- **Realistic Pricing**: Support for trip costs up to ₹1 crore
- **Professional Dashboard**: Real-time analytics and travel insights

### 📊 Analytics & Insights
- **Dynamic Statistics**: Total spending, destinations, days traveled
- **Monthly Trends**: Spending patterns over time
- **Destination Analytics**: Top destinations by visits and spending
- **Cost Distribution**: Budget, moderate, and premium trip categories
- **Travel Efficiency**: Cost per day and trip duration analysis

### 🎨 Modern UI/UX
- **Professional Design**: Modern color scheme with excellent contrast
- **Responsive Layout**: Perfect on desktop, tablet, and mobile
- **Interactive Elements**: Smooth animations and hover effects
- **Indian Localization**: Currency symbols, number formatting
- **Intuitive Navigation**: Clean, user-friendly interface

## 🛠️ Technology Stack

- **Backend**: Java 17, Spring Boot 3.2.0, Spring Security, Spring Data JPA
- **Frontend**: Thymeleaf, Bootstrap 5, Bootstrap Icons
- **Database**: H2 File-based (persistent), PostgreSQL/MySQL (production)
- **Styling**: Custom CSS with CSS Variables, Professional Color Scheme
- **Monitoring**: Spring Boot Actuator, Micrometer, Prometheus
- **Build**: Maven
- **Validation**: Custom Indian currency validators

## 🚀 Quick Start

### Prerequisites
- **Java 17** or higher
- **Maven 3.6+**
- (Optional) Docker for containerized deployment

### 📋 Step-by-Step Setup

1. **Clone the Repository**
   ```bash
   git clone <repository-url>
   cd TripEase
   ```

2. **Create Data Directory** (for persistent storage)
   ```bash
   mkdir data
   ```

3. **Run the Application**
   ```bash
   mvn spring-boot:run
   ```
   
   Or alternatively:
   ```bash
   mvn clean package
   java -jar target/travel-management-0.0.1-SNAPSHOT.jar
   ```

4. **Access the Application**
   - 🏠 **Main App**: http://localhost:8080
   - 🗄️ **H2 Console**: http://localhost:8080/h2-console
   - 📊 **Health Check**: http://localhost:8080/actuator/health

### 🗄️ Database Configuration

**File-based H2 Database** (Data Persists!)
- **URL**: `jdbc:h2:file:./data/travelDB`
- **Username**: `sa`
- **Password**: (leave empty)
- **Location**: `./data/travelDB.mv.db` (created automatically)

> ✅ **Your trip data will now survive application restarts!**

## 🎨 UI Features & Design

### Modern Professional Theme
- **Primary Color**: Modern Blue (#3b82f6)
- **Success Color**: Fresh Green (#10b981) 
- **Clean Backgrounds**: Light grays with excellent contrast
- **Professional Shadows**: Subtle depth and hover effects
- **Responsive Design**: Perfect on all screen sizes

### Indian Localization
- **Currency Display**: ₹ symbol with proper formatting
- **Large Numbers**: Automatic lakhs (L) and crores (Cr) formatting
- **Realistic Pricing**: Support for trips up to ₹1 crore
- **Number Formatting**: Indian numbering system

### Interactive Elements
- **Smooth Animations**: Hover effects and transitions
- **Modern Cards**: Clean design with subtle shadows
- **Professional Forms**: Floating labels and validation
- **Intuitive Navigation**: Clear breadcrumbs and navigation

## 🐳 Docker Deployment (Optional)

### Using Docker Compose
```bash
# Start all services
docker-compose up -d

# View logs
docker-compose logs -f app

# Stop services
docker-compose down
```

### Single Container
```bash
# Build and run
docker build -t tripease .
docker run -p 8080:8080 -v $(pwd)/data:/app/data tripease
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

## 🌐 Application Routes

### Main Features
- 🏠 `GET /` - **Home Page** with statistics and recent trips
- ➕ `GET /add` - **Add New Trip** form
- ✏️ `GET /edit/{id}` - **Edit Trip** form
- 💾 `POST /save` - **Save Trip** (create/update)
- 🗑️ `POST /delete/{id}` - **Delete Trip**
- 📋 `GET /trips` - **All Trips** list with pagination
- 📊 `GET /dashboard` - **Analytics Dashboard**

### System Monitoring
- ❤️ `GET /actuator/health` - Application health status
- 📈 `GET /actuator/metrics` - Performance metrics
- 🗄️ `GET /h2-console` - Database console (development)

## 💰 Sample Data & Pricing

The application comes with realistic sample data:

### International Trips
- **Paris, France**: ₹1.85L (7 days)
- **Tokyo, Japan**: ₹2.20L (10 days)  
- **Sydney, Australia**: ₹2.85L (15 days)
- **New York, USA**: ₹1.65L (7 days)

### Domestic India Trips
- **Goa, India**: ₹35K (7 days)
- **Kerala, India**: ₹28K (5 days)
- **Rajasthan, India**: ₹42K (8 days)
- **Himachal Pradesh**: ₹38K (9 days)

### Regional Trips
- **Dubai, UAE**: ₹95K (8 days)
- **Bali, Indonesia**: ₹75K (11 days)

## 🔧 Development & Testing

### Running Tests
```bash
mvn test
```

### Building for Production
```bash
mvn clean package
java -jar target/travel-management-0.0.1-SNAPSHOT.jar
```

### Development Tips
- **Hot Reload**: Use `mvn spring-boot:run` for automatic restart
- **Database**: Data persists in `./data/` directory
- **Logs**: Check console for detailed request/response logs
- **Validation**: Test with various currency amounts up to ₹1Cr

### Database Profiles
- **default**: H2 file-based (persistent)
- **docker**: PostgreSQL with Docker Compose  
- **prod**: External PostgreSQL/MySQL

## 🎯 Usage Guide

### Adding Your First Trip
1. Click **"Add Trip"** button
2. Enter destination (e.g., "Goa, India")
3. Select travel dates
4. Enter cost in ₹ (supports up to ₹1 crore)
5. Click **"Save Trip"**

### Viewing Analytics
1. Navigate to **Dashboard**
2. View key metrics: total trips, spending, destinations
3. Check monthly trends and top destinations
4. Analyze cost distribution and efficiency

### Data Persistence
- ✅ All data automatically saved to file
- ✅ Survives application restarts
- ✅ Database file: `./data/travelDB.mv.db`
- ✅ No data loss on system reboot

## 📁 Project Structure

```
TripEase/
├── src/main/java/com/example/travel/
│   ├── controller/          # Web controllers (TripController)
│   ├── service/            # Business logic (TripService, IndianCurrencyService)
│   ├── repository/         # Data access (TripRepository)
│   ├── model/              # JPA entities (Trip, TripStatus)
│   ├── dto/                # Data transfer objects (TravelStatistics)
│   ├── config/             # Configuration classes
│   └── validation/         # Indian currency validators
├── src/main/resources/
│   ├── templates/          # Thymeleaf HTML templates
│   │   ├── trips/          # Trip-related pages
│   │   └── fragments/      # Reusable components
│   ├── static/
│   │   ├── css/           # Custom CSS with modern color scheme
│   │   └── js/            # JavaScript files
│   └── db/migration/       # Database schema and sample data
├── data/                   # H2 database files (auto-created)
└── target/                 # Compiled classes and JAR
```

## 🚨 Troubleshooting

### Common Issues

**Data Not Persisting?**
- Ensure `./data/` directory exists
- Check database URL in `application.properties`
- Verify write permissions

**Application Won't Start?**
- Check Java version (requires Java 17+)
- Ensure port 8080 is available
- Run `mvn clean install` first

**UI Looks Different?**
- Clear browser cache
- Check if CSS files are loading
- Verify Bootstrap CDN connection

**Currency Validation Errors?**
- Maximum trip cost: ₹1 crore
- Minimum trip cost: ₹0.01
- Use numeric values only

## 📊 Monitoring & Health

The application includes comprehensive monitoring:

- **Health Checks**: Database connectivity, disk space
- **Metrics**: Business metrics, performance counters  
- **Logging**: Structured JSON logs with correlation IDs
- **Security**: Request monitoring and validation tracking

## 🎉 What's New in Latest Version

### ✅ Recent Improvements
- **Persistent Data Storage**: File-based H2 database
- **Modern UI Design**: Professional color scheme and animations
- **Indian Currency Support**: Native ₹ formatting with lakhs/crores
- **Realistic Pricing**: Support for trips up to ₹1 crore
- **Enhanced Analytics**: Comprehensive dashboard with insights
- **Improved UX**: Better forms, navigation, and responsive design

### 🔄 Migration from Previous Version
If upgrading from an in-memory database version:
1. Your old data will be lost (was temporary anyway)
2. New data will persist automatically
3. Enjoy the improved UI and features!

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/amazing-feature`)
3. Commit your changes (`git commit -m 'Add amazing feature'`)
4. Push to the branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

## 📄 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## 🙏 Acknowledgments

- **Spring Boot** for the excellent framework
- **Bootstrap** for responsive UI components
- **H2 Database** for easy development setup
- **Thymeleaf** for server-side templating

---

## 🌟 **TripEase** - Making travel management simple, beautiful, and efficient! ✈️

**Happy Traveling! 🎒✈️🌍**
# Allomed - Online Patient Management Application

[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.4.6-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![Java](https://img.shields.io/badge/Java-17-orange.svg)](https://www.oracle.com/java/)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-12+-blue.svg)](https://www.postgresql.org/)
[![License](https://img.shields.io/badge/License-Apache%202.0-blue.svg)](https://opensource.org/licenses/Apache-2.0)

Allomed is a comprehensive online patient management application built with Spring Boot that provides a platform for healthcare professionals and patients to manage appointments, consultations, medical records, and professional profiles.

## 🚀 Quick Start

### Prerequisites
- Java 17+
- Maven 3.6+
- PostgreSQL 12+
- Elasticsearch 8.x running locally (default: `http://localhost:9200`)

### Installation

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd allomed
   ```

2. **Setup PostgreSQL database**
   ```sql
   CREATE DATABASE allomed;
   CREATE USER postgres WITH PASSWORD 'postgres';
   GRANT ALL PRIVILEGES ON DATABASE allomed TO postgres;
   ```

3. **Run the application**
   ```bash
   ./mvnw spring-boot:run
   ```

4. **Initialize data**
   ```bash
   # Seed reference data
   curl -X GET http://localhost:8080/api/seeders/all
   
   # Create admin user
   curl -X GET http://localhost:8080/api/seeders/admin
   ```

5. **Access the application**
   - API Base URL: `http://localhost:8080/api`
   - Swagger UI: `http://localhost:8080/api/swagger-ui.html`
   - Test Endpoint: `http://localhost:8080/api/test/hello`

## 📋 Features

### 🏥 Healthcare Management
- **Multi-role Support**: Admin, Doctor, Dentist, Veterinarian, Other Medical Professionals, Business, Patient
- **Appointment Scheduling**: Complete booking and management system
- **Medical Consultations**: Digital consultation records with file attachments
- **Professional Profiles**: Education, experience, expertise, and availability management

### 🔐 Security & Authentication
- **JWT Authentication**: Secure token-based authentication
- **Role-based Access Control**: Granular permission system
- **Email Verification**: Automated account verification
- **Password Security**: BCrypt encryption with reset functionality

### 📁 File Management
- **Profile Files**: Profile pictures and documents
- **Consultation Files**: Medical documents and reports
- **User File System**: Personal file storage with folder structure
- **Secure Upload**: File validation and access control

### 🔍 Search & Discovery
- **Advanced Search**: Find medical professionals by specialty and location
- **Availability Search**: Real-time availability checking
- **Location-based Results**: Geographic filtering

## 🏗️ Architecture

### Technology Stack
- **Backend**: Spring Boot 3.4.6, Spring Security, Spring Data JPA
- **Database**: PostgreSQL with Hibernate ORM
- **Search**: Elasticsearch integration
- **Realtime**: WebSocket/STOMP for chat
- **Authentication**: JWT-based authentication
- **Documentation**: SpringDoc OpenAPI (Swagger) 2.7.0
- **Email**: Spring Mail with Thymeleaf templates (Mailtrap for dev)
- **Build Tool**: Maven

### Project Structure
```
src/main/java/com/api/allomed/
├── configs/          # Configuration classes
├── dtos/            # Data Transfer Objects
├── entities/        # JPA Entities
├── enums/           # Enumeration classes
├── exceptions/      # Custom exceptions
├── externals/       # External service integrations
├── mappers/         # Entity-DTO mappers
├── repository/      # JPA Repositories
├── security/        # Security configuration
├── services/        # Business logic layer
├── utils/           # Utility classes
├── web/            # REST Controllers
└── documents/      # Elasticsearch document models (REQUIRED)
```

### Elasticsearch Documents (Required)
- Folder: `src/main/java/com/api/allomed/documents/`
- Contains Spring Data Elasticsearch `@Document` models such as:
  - `UserDocument`, `SpecialityDocument`, `RoleDocument`, `FileProfileDocument`
- Do not rename or remove this folder; the search services and repositories depend on it.
- Indices are created/managed by Spring Data Elasticsearch based on these models at runtime.

## 📚 API Documentation

The application provides a comprehensive REST API with the following main endpoints:

### Authentication
- `POST /api/login` - User authentication
- `POST /api/register` - User registration
- `POST /api/verifyEmail/{token}` - Email verification

### User Management
- `GET /api/user/all` - Get all users (Admin)
- `POST /api/user` - Create user
- `PUT /api/user` - Update user profile

### Appointments
- `GET /api/appointment/all/{userId}` - Get user appointments
- `POST /api/appointment` - Create appointment
- `PUT /api/appointment` - Update appointment

### Professional Profiles
- `GET /api/educational/all/{userId}` - Get education records
- `GET /api/experience/all/{userId}` - Get experience records
- `GET /api/expertise/all/{userId}` - Get expertise areas

### File Management
- `POST /api/file-profile` - Upload profile files
- `POST /api/file-consultation` - Upload consultation files
- `POST /api/file-user/upload` - Upload user files

### Doctor-Secretary Management
`GET /api/doctor-secretary/doctor/{doctorId}/secretaries` - Get secretaries for a doctor
`GET /api/doctor-secretary/secretary/{secretaryId}/doctors` - Get doctors for a secretary
`POST /api/doctor-secretary/assign` - Assign secretary to doctor

### Search
`POST /api/search/medical` - Search for medical professionals

For complete API documentation, visit the Swagger UI at `/api/swagger-ui.html` when the application is running.

## 🔧 Configuration

### Server Configuration
```properties
server.servlet.context-path=/api
server.port=8080
```

### Database Configuration
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/allomed
spring.datasource.username=postgres
spring.datasource.password=postgres
```

### Email Configuration
```properties
spring.mail.host=smtp.mailtrap.io
spring.mail.port=2525
spring.mail.username=YOUR_MAILTRAP_USERNAME
spring.mail.password=YOUR_MAILTRAP_PASSWORD
spring.mail.properties.mail.smtp.auth=true
spring.mail.properties.mail.smtp.starttls.enable=true
```

### File Upload Configuration
```properties
spring.servlet.multipart.max-file-size=5MB
spring.servlet.multipart.max-request-size=5MB
```

### Elasticsearch Configuration
```properties
spring.elasticsearch.uris=http://localhost:9200
spring.elasticsearch.username=elastic
spring.elasticsearch.password=elastic
```

## 🐳 Docker Support

Build and run with Docker:

```bash
# Build image
docker build -t allomed .

# Run container (configure env vars as needed)
docker run -p 8080:8080 \
  -e SPRING_DATASOURCE_URL="jdbc:postgresql://host.docker.internal:5432/allomed" \
  -e SPRING_DATASOURCE_USERNAME=postgres \
  -e SPRING_DATASOURCE_PASSWORD=postgres \
  allomed
```

### Full Stack with Docker Compose
From the repository root, run backend and frontend together:
```bash
docker compose up --build
```
- Backend API: `http://localhost:8080/api`
- Frontend UI: `http://localhost:4200/`

#### Services in docker-compose.yml
- **postgres (5432)**: PostgreSQL database with persisted volume `postgres_data`. Env: `POSTGRES_DB`, `POSTGRES_USER`, `POSTGRES_PASSWORD`.
- **elasticsearch (9200)**: Single-node Elasticsearch, security disabled for local dev. Volume: `elasticsearch_data`.
- **kibana (5601)**: UI for Elasticsearch. Depends on healthy Elasticsearch.
- **logstash (5000, 9600)**: Optional Logstash; mounts `./logstash/pipeline` for pipelines.
- **backend (8080)**: Spring Boot app built from `allomed/Dockerfile` (target `dev`). Depends on Postgres/Elasticsearch/Logstash. Env wired to services (JDBC and `SPRING_ELASTICSEARCH_URIS`). Source mounted for live reload; watches `src` and `pom.xml`.
- **frontend-dev (4100)**: Angular dev server from `allomed-front/Dockerfile.dev` with live reload; depends on backend.
- **frontend (80)**: Nginx serving production build from `allomed-front/Dockerfile`; depends on backend.
- **adminer (8081)**: Database admin UI for Postgres.

Notes:
- Ensure ports `5432`, `9200`, `5601`, `5000`, `9600`, `8080`, `4100`, `80`, `8081` are free.
- For Windows users, replace `~/.m2` path if needed.
- Healthchecks are defined; containers start in dependency order.

## 🧪 Testing

Run tests with Maven:

```bash
# Run all tests
./mvnw test

# Run with coverage
./mvnw test jacoco:report
```

## 📖 Documentation

For detailed documentation, see `docs/`:
- Backend docs index: [`allomed/docs/README.md`](docs/README.md)
- Swagger/OpenAPI: [`SWAGGER_CONFIGURATION_GUIDE.md`](SWAGGER_CONFIGURATION_GUIDE.md)
- Doctor-Secretary API: [`DOCTOR_SECRETARY_API_GUIDE.md`](DOCTOR_SECRETARY_API_GUIDE.md)
- Extended docs: [`Allomed-Documentation.html`](Allomed-Documentation.html)

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/amazing-feature`)
3. Commit your changes (`git commit -m 'Add some amazing feature'`)
4. Push to the branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

## 📄 License

This project is licensed under the Apache License 2.0 - see the [LICENSE](LICENSE) file for details.

## 📞 Support

For support and questions:
- Email: nazirmvuh69@gmail.com
- Documentation: [HELP.md](HELP.md)
- API Docs: Swagger UI at `/api/swagger-ui.html`

## 🙏 Acknowledgments

- Spring Boot team for the excellent framework
- PostgreSQL community for the robust database
- All contributors and users of the Allomed application

---

**Allomed** - Empowering healthcare through technology 🏥✨

# AlloMed Frontend - Project Documentation

## Overview
AlloMed Frontend is the Angular application for the AlloMed platform. It provides clinic dashboards, appointments, doctors and patients management, and integrations with the AlloMed backend API.

## Technology Stack
- **Framework**: Angular (standalone)
- **UI**: Bootstrap/SCSS, Angular CDK
- **State**: NgRx
- **Maps**: Google Maps, Leaflet
- **Calendar**: FullCalendar
- **Auth**: JWT (backend-issued)
- **Containerization**: Docker

## Project Structure
Modular architecture with standalone components:

### Core Modules
- **Authentication**: Handles user login and session management
- **Layouts**: Contains layout components (sidebar, header, etc.)
- **Common**: Shared utilities and services

### Feature Modules
- **Dashboards**: Main dashboard views including clinic dashboard
- **Hospital**: Doctor profiles, appointments, and medical records
- **Users**: User management for doctors and patients
- **Apps**: Chat, calendar, and search functionality
- **Ecommerce**: Product management and ordering
- **Invoice**: Billing and payment tracking

## Routing Structure
The application uses lazy-loaded routes for better performance:
- `/dashboards/clinic`: Main clinic dashboard
- `/hospital/appointments`: Appointment management
- `/hospital/doctors-details`: Doctor profile management
- `/users/doctors`: Doctors listing
- `/users/patients`: Patients listing
- `/apps/chat`: Messaging system
- `/apps/calendar`: Calendar view for appointments

## Key Components
- **DoctorsDetailsComponent**: Doctor profile management
- **ClinicComponent**: Main clinic dashboard
- **SidebarComponent**: Navigation menu
- **ProfileCardComponent**: User profile display
- **AppointmentsComponent**: Appointment management

## Development Setup
1. **Prerequisites**
   - Node.js 18+
   - Angular CLI installed globally

2. **Install**
   ```bash
   npm ci
   ```

3. **Serve**
   ```bash
   npm start
   # or: ng serve
   ```
   App: `http://localhost:4200/`

4. **Build**
   ```bash
   npm run build
   ```
   Output: `dist/`

## Docker Support
- **Production**
  ```bash
  docker build -t allomed-frontend .
  docker run -p 80:80 allomed-frontend
  ```

- **Development**
  ```bash
  docker build -f Dockerfile.dev -t allomed-frontend-dev .
  docker run -p 4100:4100 allomed-frontend-dev
  ```

## Code Generation
```bash
ng generate component component-name
ng generate service service-name
ng generate directive directive-name
```

## Styling
SCSS theming and component styles. See `public/assets/scss/` for theme and plugin styles.

## Authentication
JWT with role-based access control (doctors, patients, admins). Tokens provided by backend and sent via Authorization header.

## Deployment
Host contents of `dist/` behind a reverse proxy or use Docker.

See backend: `../allomed/README.md`. Compose both via root `docker-compose.yml`.

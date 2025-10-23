# AlloMed Frontend (Angular)

## Overview
AlloMed Frontend is an Angular-based healthcare management interface for the AlloMed platform. It provides dashboards for clinicians and patients, appointment management, profile management, chat, calendar, and more.

## Technology Stack
- **Framework**: Angular (standalone components)
- **UI**: Bootstrap/SCSS, Angular CDK
- **State**: NgRx
- **Maps**: Google Maps, Leaflet
- **Calendar**: FullCalendar
- **Auth**: JWT (integrates with AlloMed backend)
- **Containerization**: Docker

## Project Structure
The application follows a modular architecture with standalone components:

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
- Doctors details and profile management
- Clinic dashboard
- Sidebar/topbar layout components
- Appointments management

## Development Setup
1. **Prerequisites**
   - Node.js 18+
   - Angular CLI 17+ installed globally: `npm i -g @angular/cli`

2. **Install dependencies**
   ```bash
   npm ci
   ```

3. **Run in development**
   ```bash
   npm start
   # or
   ng serve
   ```
   App runs at `http://localhost:4200/`.

4. **Environment configuration**
   - API base URL is configured in `src/app/environments/` (`environment.ts`).
   - Default backend base: `http://localhost:8080/api`.

5. **Build for production**
   ```bash
   npm run build
   ```
   Artifacts are generated in `dist/`.

## Docker Support
- **Production build**
  ```bash
  docker build -t allomed-frontend .
  docker run -p 80:80 allomed-frontend
  ```

- **Development container**
  ```bash
  docker build -f Dockerfile.dev -t allomed-frontend-dev .
  docker run -p 4100:4100 allomed-frontend-dev
  ```

## Code Generation
Use Angular CLI:
```bash
ng generate component component-name
ng generate service service-name
ng generate directive directive-name
```

## Styling
SCSS-based styling with theme variables and per-component styles. Third-party plugin styles are under `public/assets/scss/plugins/`.

## Authentication
JWT-based authentication with role-based access control (doctors, patients, admins). Tokens are stored in browser storage and attached to API requests.

## Deployment
Serve the contents of `dist/` behind a reverse proxy (Nginx/Apache) or use the provided Dockerfile for containerized deployment.

---

For the backend service, see `../allomed/README.md`. To run both with Docker, use the root `docker-compose.yml`.

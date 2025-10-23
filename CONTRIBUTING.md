# Contributing to AlloMed

Thank you for considering contributing to AlloMed! This document explains how to propose changes, set up the project, and follow our conventions.

## Getting Started
- Fork the repository and create a feature branch from `main`.
- Ensure you can build and run both projects locally:
  - Backend: `allomed/`
  - Frontend: `allomed-front/`

## Development Setup
### Backend (Java)
- Java 17+, Maven 3.6+
- PostgreSQL running locally
- Commands:
  - Build: `./mvnw clean install`
  - Run: `./mvnw spring-boot:run`

### Frontend (Angular)
- Node.js 18+, Angular CLI
- Commands:
  - Install: `npm ci`
  - Start: `npm start`
  - Build: `npm run build`

## Branching Strategy
- Use feature branches: `feature/<short-description>`
- Use fix branches: `fix/<short-description>`
- Use chore branches: `chore/<short-description>`

## Commit Messages
- Follow Conventional Commits:
  - `feat: add appointment filtering`
  - `fix: correct JWT header handling`
  - `docs: update frontend README`
  - `chore: bump springdoc version`

## Code Style
- Backend: Follow existing formatting and naming; add explicit types.
- Frontend: Follow Angular style guide; prefer standalone components.
- Add tests where reasonable.

## Pull Requests
- Describe what changed and why.
- Include screenshots for UI changes.
- Reference related issues (e.g., `Closes #123`).
- Ensure CI (if configured) is green.

## Security
- Never commit secrets.
- Report vulnerabilities privately (see `SECURITY.md`).

## Documentation
- Update relevant docs (`README.md`, guides) when you change behavior.

Thanks for helping improve AlloMed!

# AlloMed Monorepo

This repository contains the AlloMed backend (Java/Spring Boot) and frontend (Angular) projects, along with a docker-compose setup for local development.

## Projects
- Backend: `allomed/` — Spring Boot API and business logic
- Frontend: `allomed-front/` — Angular application

## Quick Start (docker-compose)
```bash
docker compose up --build
```
- Backend API: `http://localhost:8080/api`
- Frontend (dev): `http://localhost:4100/`
- Frontend (prod container): `http://localhost/`
- PostgreSQL: `localhost:5432`
- Elasticsearch: `http://localhost:9200`
- Kibana: `http://localhost:5601`
- Adminer (DB UI): `http://localhost:8081`

### Services in docker-compose.yml
- postgres (5432): PostgreSQL database with volume `postgres_data`
- elasticsearch (9200): Single-node ES with security disabled for local dev; volume `elasticsearch_data`
- kibana (5601): Elasticsearch UI; depends on ES
- logstash (5000, 9600): Optional Logstash; mounts `./logstash/pipeline`
- backend (8080): Spring Boot app; depends on Postgres/Elasticsearch; env wired via service names
- frontend-dev (4100): Angular dev server with live reload
- frontend (80): Nginx serving production build
- adminer (8081): DB admin UI for Postgres

## Local Development
- See `allomed/README.md` for backend setup and docs
- See `allomed-front/README.md` for frontend setup and docs

## Contributing & Security
- Contribution guidelines: `CONTRIBUTING.md`
- Code of Conduct: `CODE_OF_CONDUCT.md`
- Security policy: `SECURITY.md`

## Changelog
See `CHANGELOG.md` for notable changes.

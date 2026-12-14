# Marsa: Local Marketplace Backend

A REST API for **Marsa**, a local UAE marketplace where people can post items for sale, post requests for items they want, and connect with each other to complete a deal. Built solo with Spring Boot, PostgreSQL and Docker, and deployed behind Caddy with a CI/CD pipeline.

> **Status:** no longer in active development. This repo contains the backend only.

## Features

- **Two kinds of listings:** *post* listings (selling an item) and *request* listings (looking for an item), with categories, condition, price and location filters, plus search and pagination
- **Candidacy flow:** users apply to a listing; the owner accepts or dismisses candidates
- **Messaging:** a conversation per candidacy, with unread tracking
- **Interactions and reviews:** both sides confirm a completed deal, then leave a review
- **Image uploads:** images are sanitized server-side and stored in Cloudflare R2, served through a CDN
- **Accounts:** Google OAuth 2.0 sign-in, stateless JWT auth, profile updates and full account erasure

## Tech stack

| Area | Tools |
|---|---|
| Language / framework | Java 21, Spring Boot 4, Spring Security, Spring Data JPA |
| Auth | Google OAuth 2.0, JWT (jjwt) |
| Database | PostgreSQL 16, SQL migrations |
| Storage | Cloudflare R2 (S3-compatible API) |
| Infrastructure | Docker, Docker Compose, Caddy (automatic HTTPS) |
| CI/CD | GitHub Actions: build, push image, deploy over SSH |
| Testing | JUnit, Testcontainers (real Postgres in integration tests) |

## Architecture

```
Client (SPA) ──HTTPS──> Caddy (TLS, security headers) ──> Spring Boot app ──> PostgreSQL
                                                              └──> Cloudflare R2 (images, DB backups)
```

The code is layered as **controllers → services → repositories**, with request/response DTOs and mappers keeping the JPA entities out of the API.

## Security and reliability

- **Rate limiting** per client on reads and writes, using the client IP that Caddy sets (so callers can't spoof it)
- **Origin allow-list** for CORS and the post-login redirect, so tokens are only ever handed to known frontends
- **Secrets are never in the repo:** everything arrives as environment variables from a root-owned `.env` on the server (see `.env.example`)
- **Nightly database backups** shipped off the server to R2, with a matching restore script (`scripts/`)
- HSTS and other security headers set at the proxy

## Running locally

**Requirements:** Docker and Docker Compose (Java 21 + Maven if running the app outside Docker).

```bash
cp .env.example .env        # fill in the values
docker compose up -d        # starts Postgres, the app and Caddy
```

To run the backend on its own:

```bash
cd tbd
./mvnw spring-boot:run
```

Tests (Docker must be running, because Testcontainers starts Postgres):

```bash
cd tbd
./mvnw test
```

## Project structure

```
.github/workflows/   CI/CD pipeline
scripts/             database backup and restore
tbd/                 Spring Boot application
  ├─ src/main/java/.../controllers    REST endpoints
  ├─ src/main/java/.../services       business logic
  ├─ src/main/java/.../repositories   data access
  ├─ src/main/java/.../security       JWT, OAuth, rate limiting, origin filter
  └─ db/                              SQL migrations
Caddyfile            reverse proxy and TLS
docker-compose.yml   production stack
```

## What I learned

- Designing a REST API around a real domain (listings, candidacies, deals and reviews)
- Stateless authentication with OAuth 2.0 and JWT, and the security details around it (redirect allow-lists, rate limiting behind a proxy)
- Moving from AWS (EC2, RDS, Secrets Manager) to a simpler self-hosted Docker setup, including owning backups
- Writing integration tests against a real database with Testcontainers

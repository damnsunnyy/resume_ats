# Resume ATS

[![Java CI](https://github.com/damnsunnyy/resume_ats/actions/workflows/ci.yml/badge.svg?branch=main)](https://github.com/damnsunnyy/resume_ats/actions/workflows/ci.yml)

> **Project focus:** Java 21 / Spring Boot resume-screening application using Thymeleaf, Spring Security, JPA, MySQL and Apache Tika.

A Java 21 / Spring Boot application for resume screening. The Maven configuration includes Spring MVC, Thymeleaf, Spring Security, Spring Data JPA, MySQL, Apache Tika, PDFBox, WebFlux, Google Drive API integration and Spring Boot tests.

## Requirements

- Java 21
- MySQL configured for the application

## Run locally

Linux / macOS:
```bash
./mvnw spring-boot:run
```

Windows PowerShell:
```powershell
.\mvnw.cmd spring-boot:run
```

## Build and tests

```bash
./mvnw test
./mvnw package
```

Configure database and external-service settings before starting. Never commit API credentials, database passwords, private keys or uploaded resumes.

## Security and deployment

The CI workflow runs the Maven `verify` lifecycle, including the test suite and package checks. See [CONTRIBUTING.md](CONTRIBUTING.md) and [SECURITY.md](SECURITY.md) before changing authentication, file uploads, or external integrations.

Review Spring Security rules, file upload limits, Apache Tika parsing behaviour, database migrations and Google Drive credential handling before exposing the application publicly. No public demo or Lighthouse score is claimed.

No license file was present when this README was added.
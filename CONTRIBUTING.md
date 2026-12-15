# Contributing

Resume ATS is a Spring Boot application for resume ingestion and screening workflows. Changes must preserve authentication, upload validation, and privacy boundaries around candidate documents.

## Local checks

```bash
./mvnw -B test
./mvnw -B verify
```

Requirements: Java 21 and a configured MySQL database for integration workflows.

## Engineering guidelines

- Validate upload size and content type before parsing.
- Treat uploaded documents as untrusted input; do not trust file extensions.
- Keep Apache Tika parsing bounded and handle malformed documents safely.
- Enforce authorization on candidate and recruiter data endpoints.
- Keep Google Drive credentials and database secrets outside source control.
- Never log raw resume contents, access tokens, or personal data.

## Pull requests

Describe affected routes, authorization changes, upload/parser behaviour, migrations, and tests performed.

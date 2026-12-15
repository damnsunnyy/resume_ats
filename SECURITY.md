# Security policy

Report vulnerabilities privately to **shubham.meghani.work@gmail.com**. Do not attach resumes, personal candidate data, access tokens, or private keys.

## High-risk areas

- Resume uploads and Apache Tika/PDFBox parsing
- Spring Security authentication and authorization
- MySQL persistence and candidate data access
- Google Drive API credentials and document transfer

## Handling requirements

- Enforce upload size limits and validate actual file content.
- Store secrets in environment variables or a managed secret store.
- Never commit database passwords, Google service credentials, OAuth tokens, or private keys.
- Avoid logging resume text or personally identifiable information.
- Review authorization checks before exposing candidate or recruiter records.

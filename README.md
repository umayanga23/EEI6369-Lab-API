# EEI6369 AWS Lab API

This repository contains the Java 17 Spring Boot API, Docker setup, and GitHub Actions workflow for the AWS lab.

- Application and setup instructions: [`app/README.md`](app/README.md)
- CI/CD workflow: [`.github/workflows/devsecops.yml`](.github/workflows/devsecops.yml)

Before pushing, review the files and make sure no `.env`, RDS password, key, or certificate has been added. `.env.example` contains placeholder values for local development only.

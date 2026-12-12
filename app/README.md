# EEI6369 Lab API

Java 17 / Spring Boot REST CRUD API with PostgreSQL persistence. The API image uses a multi-stage build and runs as UID 10001, not root. Spring Boot Actuator exposes `/actuator/health`; the database component status is visible without disclosing connection details.

Spring Boot 4.1.3 provides the patched Spring Framework, Tomcat, Jackson, and PostgreSQL dependencies needed by the security scan, while retaining Java 17. The runtime image also applies Alpine package security updates during its build.

## API routes

| Method | Path | Result |
|---|---|---|
| GET | `/api/records` | List records |
| GET | `/api/records/{id}` | Read one record |
| POST | `/api/records` | Create a record (returns 201 and `Location`) |
| PUT | `/api/records/{id}` | Replace title and description |
| DELETE | `/api/records/{id}` | Delete one record (returns 204) |
| GET | `/actuator/health` | Service and database health status |

Request example:

```json
{"title":"First lab record","description":"Saved through the REST API"}
```

## Run locally with Docker Compose

1. Copy `.env.example` to `.env` and set a local-only password in both password fields.
2. From this directory, run `docker compose up --build`.
3. Open `http://localhost:8080/actuator/health`, then send requests to `http://localhost:8080/api/records`.
4. Stop the containers with `docker compose down`. Add `-v` only when you also want to remove the local database volume and its data.

The Compose database is local development only. It is not the RDS database.

## Connect the EC2 container to RDS

Build and copy the image to the EC2 host through the configured ECR pipeline, or build it on EC2 for the lab. Keep the RDS instance private and keep its security group restricted to App-SG on TCP 5432. Obtain the AWS RDS global CA bundle on the EC2 host and mount it read-only at `/run/secrets/global-bundle.pem`. Set environment values on the host; do not put a database password in the image or Git:

```text
DB_URL=jdbc:postgresql://<RDS-ENDPOINT>:5432/postgres?sslmode=verify-full&sslrootcert=/run/secrets/global-bundle.pem
DB_USERNAME=<database-user>
DB_PASSWORD=<database-password>
```

Store these values in a root-owned environment file with restrictive permissions on EC2, then pass it to Docker with `--env-file`. Run the container with port 8080 bound only as required for the lab. The current App-SG rule exposes 8080 publicly; tighten that rule when public access is not needed.

The app uses Hibernate `ddl-auto=update` for this lab so the table is created at startup. For production, replace that setting with versioned database migrations and a separate least-privilege migration role.

## GitHub Actions and DevSecOps configuration

`.github/workflows/devsecops.yml` builds the app, runs Maven's `verify` lifecycle, runs SonarCloud analysis when configured, builds the container, and tests its health, JSON responses, CRUD persistence, validation, and 404 handling against a disposable PostgreSQL database. Trivy then scans the image, and a SHA-tagged image is pushed to ECR from pushes to `main` only after the checks pass. The CI database password is a public, test-only value and must never be reused for a deployed database.

Add these repository variables in GitHub Settings → Secrets and variables → Actions → Variables:

| Variable | Example / meaning |
|---|---|
| `AWS_REGION` | `ap-southeast-2` |
| `AWS_ACCOUNT_ID` | AWS account ID |
| `AWS_ROLE_ARN` | IAM role trusted for this repository's GitHub OIDC subject |
| `ECR_REPOSITORY` | Existing ECR repository name |
| `SONAR_ORGANIZATION` | SonarCloud organization key |
| `SONAR_PROJECT_KEY` | SonarCloud project key |

Add `SONAR_TOKEN` under repository Actions secrets. The Sonar step is skipped when its variables or token are absent; configure them and make the Quality Gate a required branch check before treating Sonar as enforced.

Create the ECR repository before enabling publishing. Configure an IAM OIDC provider for `token.actions.githubusercontent.com`, and scope the role trust to the exact GitHub organization/repository and `refs/heads/main`. Grant only the ECR upload permissions required for that repository. The workflow uses OIDC temporary credentials; do not add long-lived AWS access keys to GitHub secrets.

For pull requests and non-main events, the workflow builds and scans but does not push to ECR. ECR publishing also stays skipped until the AWS variables are configured.

## Current setup limits

- This workspace did not contain an existing application repository. This is a new `app/` project scaffold and workflow, not a deployed application.
- Java, Maven, and Docker were not installed in the local workspace at the time these files were created, so local compilation, container build, API CRUD, and RDS integration are still unverified.
- The workflow is installed in `umayanga23/EEI6369-Lab-API`. SonarCloud and ECR results require their corresponding GitHub settings; a green build with those steps skipped does not verify analysis or publishing.
- Container behavior is checked by `.github/scripts/smoke-test.py` in CI. RDS connectivity and EC2 deployment require separate verification against the AWS environment.

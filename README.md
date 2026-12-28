# Franchise API

Reactive REST API to manage franchises, their branches and the products each branch offers.

Built with Java 17, Spring WebFlux, R2DBC and PostgreSQL, following the [Bancolombia Clean Architecture scaffold](https://bancolombia.github.io/scaffold-clean-architecture/). It runs on AWS ECS Fargate and is provisioned with Terraform.

**Live demo:** http://franchise-api-dev-459455975.us-east-2.elb.amazonaws.com/swagger-ui.html

## Requirements

- Docker with Docker Compose
- JDK 17, to run the tests or start the API with Gradle
- For the cloud deployment only: AWS CLI and Terraform 1.11 or later

Gradle is not required: the project includes its wrapper.

## Run locally

1. Clone the repository:

   ```bash
   git clone https://github.com/mfsanchezg/franchise-nequi.git
   cd franchise-nequi
   ```

2. Create a `.env` file with a password for the local database. Git ignores this file.

   ```bash
   echo "DB_PASSWORD=choose_a_local_password" > .env
   ```

3. Build and start the API and PostgreSQL. The tables are created automatically.

   ```bash
   docker compose up -d --build --wait
   ```

4. Open <http://localhost:8080/swagger-ui.html> to explore and try the API.

To run the API with Gradle instead of Docker, start only the database:

```bash
docker compose up -d --wait postgres
set -a; source .env; set +a
./gradlew :app-service:bootRun
```

To stop everything and delete the local data: `docker compose down`

## Endpoints

Base path: `/api/v1`

| Method | Path | Description |
|---|---|---|
| POST | `/franchises` | Create a franchise |
| PATCH | `/franchises/{franchiseId}/name` | Rename a franchise |
| POST | `/franchises/{franchiseId}/branches` | Add a branch to a franchise |
| GET | `/franchises/{franchiseId}/top-stock-products` | Get the product with the highest stock of each branch |
| PATCH | `/branches/{branchId}/name` | Rename a branch |
| POST | `/branches/{branchId}/products` | Add a product to a branch |
| DELETE | `/branches/{branchId}/products/{productId}` | Remove a product from a branch |
| PATCH | `/products/{productId}/stock` | Update the stock of a product |
| PATCH | `/products/{productId}/name` | Rename a product |

Example:

```bash
curl -X POST http://localhost:8080/api/v1/franchises \
  -H 'Content-Type: application/json' \
  -d '{"name": "Nequi Foods"}'
```

Errors share one format, for example `{"code": "NOT_FOUND", "message": "Franchise not found"}`:

| Status | When |
|---|---|
| 400 | The body is missing, malformed or has invalid values |
| 404 | The franchise, branch or product does not exist |
| 409 | The name is already in use |
| 500 | Unexpected error |
| 503 | The database is unavailable |

When two products of a branch share the highest stock, the first one by name is returned. Branches without products are omitted.

## Architecture

```text
domain/model          Entities and ports (interfaces)
domain/usecase        Business rules
infrastructure/
  driven-adapters/    PostgreSQL adapter and resilience
  entry-points/       Routes, handlers and DTOs
applications/         Spring Boot startup and configuration
deployment/           Dockerfile
infra/terraform/      AWS infrastructure
```

Dependencies always point to the domain, which does not know about Spring, HTTP or the database.

### Resilience

Every database operation goes through `DatabaseResilience`:

- **Timeout:** 2 seconds per attempt.
- **Circuit breaker:** opens for 10 seconds when at least 50% of the recent calls fail.
- **Retry:** up to 3 attempts with exponential backoff, only for reads. Repeating a write that timed out could apply it twice.

## Tests

Docker must be running, because the integration tests start a PostgreSQL container.

```bash
./gradlew build                # compile and run every test
./gradlew jacocoMergedReport   # coverage report in build/reports
```

- **Unit tests:** use cases and adapters with JUnit 5, Mockito and `StepVerifier`.
- **Route tests:** `WebTestClient` with mocked use cases.
- **Integration tests:** the complete API against PostgreSQL with Testcontainers.
- **Architecture tests:** fail if the code calls `block()`, uses Java Streams or `@RestController`, or if the domain depends on infrastructure.

## Deploy to AWS

The infrastructure has an application load balancer, ECS Fargate with auto scaling, a private RDS PostgreSQL database, ECR, Secrets Manager and IAM roles with minimum permissions. **It creates billable resources.**

The default region is `us-east-2`. To use another one, change it in `infra/terraform/versions.tf`, `infra/terraform/variables.tf`, `infra/terraform/bootstrap/variables.tf` and the ECR login command below.

1. Configure your credentials with `aws configure`, and create the bucket that stores the Terraform state (only once):

   ```bash
   cd infra/terraform/bootstrap
   terraform init && terraform apply
   export STATE_BUCKET=$(terraform output -raw state_bucket)
   ```

2. Create the image repository of the environment:

   ```bash
   cd ..
   terraform init -backend-config="bucket=$STATE_BUCKET" -backend-config="key=dev/terraform.tfstate"
   export TF_VAR_image_tag=$(git rev-parse --short HEAD)
   terraform apply -var-file=environments/dev.tfvars -target=module.ecr
   export REPO=$(terraform output -raw ecr_repository_url)
   ```

3. Build and publish the image from the root of the repository:

   ```bash
   cd ../..
   aws ecr get-login-password --region us-east-2 | docker login --username AWS --password-stdin ${REPO%%/*}
   docker build --platform linux/amd64 -f deployment/Dockerfile -t $REPO:$TF_VAR_image_tag .
   docker push $REPO:$TF_VAR_image_tag
   ```

4. Deploy and get the public URL:

   ```bash
   cd infra/terraform
   terraform apply -var-file=environments/dev.tfvars
   terraform output -raw api_url
   ```

For `staging` or `prod`, use their `.tfvars` file and their own state key, adding `-reconfigure` to `terraform init`.

To delete the environment and its data: `terraform destroy -var-file=environments/dev.tfvars`

### Secrets

The database username and password are stored in Secrets Manager. Terraform generates the password and never writes it to the state. The container receives only the name of the secret, and the application reads it at startup with its IAM role.

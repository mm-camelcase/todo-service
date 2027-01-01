<h1 align="center">todo-service</h1>

<p align="center">
  <strong>A small todos API for testing pipelines.</strong><br>
  A Spring Boot service made for testing CI/CD pipelines and deployments. It is the second service deployed by <a href="https://github.com/mm-camelcase/aws-infra-demo">aws-infra-demo</a>.
</p>

<p align="center">
  <img alt="Java" src="https://img.shields.io/badge/Java-orange?logo=openjdk&logoColor=white">
  <img alt="Spring Boot" src="https://img.shields.io/badge/Spring_Boot-6DB33F?logo=springboot&logoColor=white">
  <img alt="Gradle" src="https://img.shields.io/badge/Gradle-02303A?logo=gradle&logoColor=white">
</p>

<p align="center">
  <a href="#run-it">Run it</a> ·
  <a href="#profiles">Profiles</a> ·
  <a href="#pipeline">Pipeline</a> ·
  <a href="#scope">Scope</a> ·
  <a href="AGENTS.md">For agents</a>
</p>

**Status:** working demo. It runs on your machine, and the default and `noauth` profiles need nothing else set up.

**Stack:** Java 17, Spring Boot 3.3, Spring Data JPA, Spring Security, H2, PostgreSQL, Gradle, Docker.

## What it shows

- **Three modes from one build.** With no profile set it uses an H2 in-memory database and refuses `/api/**` calls without a valid token. With the `noauth` profile it uses the same database and has authentication disabled. With the `demo` profile it uses PostgreSQL and checks Keycloak tokens. See [Profiles](#profiles).
- **Roles from the token.** [`CustomJwtAuthenticationConverter`](src/main/java/com/mm/todo/config/CustomJwtAuthenticationConverter.java) reads the client roles from the Keycloak token. [`TodoController`](src/main/java/com/mm/todo/controller/TodoController.java) lets `api-viewer` and `api-editor` read, and only `api-editor` write.
- **A pipeline that publishes only from `main`, after an approval.** [`build-and-deploy.yml`](.github/workflows/build-and-deploy.yml) builds and tests on every push and pull request to `main`. Only a push to `main` pushes a Docker image, and it waits for the repo owner's approval first.

## Run it

You need Java 17 or above. The Gradle wrapper (`./gradlew`) is in the project, so you do not need Gradle installed.

```bash
./gradlew bootRun --args='--spring.profiles.active=noauth'
```

The app is at http://localhost:8080. It is a basic CRUD API under `/api/todos`. The home page has a button that opens Swagger UI.

| Home page | Swagger UI |
| --- | --- |
| ![Home page of the service with a button that opens Swagger UI](.artifacts/index.png) | ![Swagger UI listing the GET, PUT, DELETE and POST endpoints under /api/todos](.artifacts/swagger.png) |

<details>
<summary><strong>Other Gradle commands</strong></summary>

```bash
./gradlew bootRun --args='--spring.profiles.active=demo'   # run with the demo profile
./gradlew bootRun --debug-jvm                               # run in debug mode
./gradlew build                                             # build the project and package it into a JAR
./gradlew test                                              # run the unit tests
./gradlew clean                                             # remove the build directory
./gradlew bootJar                                           # package the application as an executable JAR
./gradlew dependencies                                      # show the dependency tree
./gradlew clean build --refresh-dependencies                # refresh the Gradle dependencies
```

</details>

## Profiles

Set in [`application.yml`](src/main/resources/application.yml). `noauth` is set in [`DefaultSecurityConfig`](src/main/java/com/mm/todo/config/DefaultSecurityConfig.java).

| Profile | Database | Authentication |
| --- | --- | --- |
| default | H2, in memory | `/api/**` needs a token. No token issuer is set, so every call is refused. |
| `noauth` | H2, in memory | Off. All requests are allowed. For local runs only. |
| `devenv` | PostgreSQL at `db-devenv-postgresql` | `/api/**` needs a token, but the file sets no token issuer. |
| `demo` | PostgreSQL, from `RDS_*` environment variables | Keycloak tokens (JWT), realm `demo-realm`. |

## Pipeline

A GitHub Actions workflow, [`build-and-deploy.yml`](.github/workflows/build-and-deploy.yml), runs on pushes and pull requests to `main`:

1. **Build**: Gradle builds the JAR and runs the tests.
2. **Approval**: the run waits until the repo owner approves it.
3. **Docker**: a Docker image is built from the JAR and pushed to Docker Hub and Amazon ECR.

A pull request runs step 1 only. Step 3 publishes, so steps 2 and 3 run only on a push to `main`.

## Scope

- **A todos API in three modes.** The default and `noauth` profiles run with nothing else set up. The `demo` profile uses a PostgreSQL database and a Keycloak realm.
- **Tests on H2.** They run in the default set-up and need no outside service.
- **A Docker image from the pipeline.** A push to `main` publishes it after the owner's approval. The Helm chart is in [`helm/`](helm/).

## Work on it

```bash
make check
```

`make check` runs `./gradlew build`: it compiles the code, runs the tests and packages the JAR. It needs no Docker, Helm or cloud account. The build step of the pipeline runs the same Gradle command.

Coding agents: read [`AGENTS.md`](AGENTS.md) first. It has the commands, the layering rules and the rules for the pipeline.

## Related

- [aws-infra-demo](https://github.com/mm-camelcase/aws-infra-demo): the AWS infrastructure that deploys this service.

## Licence

[MIT](LICENSE)

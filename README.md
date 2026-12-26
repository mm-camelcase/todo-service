# todo-service

This is the second service deployed by [aws-infra-demo](https://github.com/mm-camelcase/aws-infra-demo).

This project is a simple Spring Boot application designed for testing CI/CD pipelines & deployments. The application behavior varies based on the active profile:

- **Default Profile:** Uses an H2 in-memory database and has authentication disabled.

- **Demo Profile:** Uses PostgreSQL and has authentication enabled via Spring Security with Keycloak tokens

## Requirements

- **Java 17 or above**
- **Gradle** (Optional if using the Gradle wrapper provided in the project)

## Project Structure

This project includes a basic CRUD API implemented using ``spring-boot-starter-data-jpa``, with an H2 in-memory database for local development. It can be executed locally using the Gradle wrapper (``./gradlew``) provided in the project.


| ![Home page of the service with a button that opens Swagger UI](.artifacts/index.png) | ![Swagger UI listing the GET, PUT, DELETE and POST endpoints under /api/todos](.artifacts/swagger.png) |
|--------------------------------------|------------------------------------------|
| **Index Page**                          | **API Page**                            |


## Common Gradle Commands

Here are some commonly used Gradle commands for managing your Spring Boot project:

``./gradlew bootRun`` - Runs the Spring Boot application. App available at http://localhost:8080     
``./gradlew bootRun  --args='--spring.profiles.active=demo'`` - Run with demo profile     
``./gradlew bootRun --debug-jvm`` - Run in debug mode   
``./gradlew build`` - Builds the project and packages it into a JAR.  
``./gradlew test`` - Runs the unit tests.  
``./gradlew clean`` - Cleans the project by removing the build directory.  
``./gradlew bootJar`` - Packages the application as an executable JAR.  
``./gradlew dependencies`` - Displays the dependency tree for your project.  
``./gradlew clean build --refresh-dependencies`` - Refresh the Gradle dependencies (useful for build or dependency 
issues).  
``make check`` - The one check command. It runs ``./gradlew build``.  



## CI/CD Pipeline

A GitHub Actions workflow runs on pushes and pull requests to `main`:

1. **Build**: Gradle builds the JAR and runs the tests.
2. **Docker**: a Docker image is built from the JAR and pushed to Docker Hub and Amazon ECR.

A pull request runs step 1 only. Step 2 publishes, so it runs only on a push to `main`.

The repo has a Helm chart in `helm/`. The workflow does not publish it.

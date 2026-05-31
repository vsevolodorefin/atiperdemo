# GitHub Repository API

A Spring Boot 4 application that exposes a REST API for retrieving GitHub repositories and their branches for a given user.

## Features

* Retrieves all non-fork repositories for a GitHub user
* Returns repository name, owner login and branch information
* Returns a custom JSON error response when the GitHub user does not exist
* Uses GitHub REST API as a data source
* Includes integration tests using WireMock

## Technology Stack

* Java 25
* Spring Boot 4
* Spring RestClient
* JUnit 5
* WireMock
* Gradle Kotlin DSL

## Prerequisites

Before running the application, ensure the following software is installed:

* Java 25
* Gradle 9+ (optional, Gradle Wrapper is included)

## Configuration

Application configuration is located in `src/main/resources/application.yml`.

```yaml
github:
  api-url: https://api.github.com
```

## Running the Application

### Using Gradle Wrapper

Linux/macOS:

```bash
./gradlew bootRun
```

Windows:

```cmd
gradlew.bat bootRun
```

### Build the Application

```bash
./gradlew build
```

### Run the Generated JAR

```bash
java -jar build/libs/atiperdemo-0.0.1-SNAPSHOT.jar
```

The application starts on:

```text
http://localhost:8080
```

## API

### Get User Repositories

Request:

```http
GET /repo?user={username}
```

Example:

```http
GET /repo?user=octocat
```

### Successful Response

```json
[
  {
    "name": "Hello-World",
    "userLogin": "octocat",
    "branches": [
      {
        "name": "main",
        "sha": "7fd1a60b01f91b314f59951f9a97c354825e7f3f"
      }
    ]
  }
]
```

Only repositories with `"fork": false` are returned.

### User Not Found

Response:

```http
404 Not Found
```

Body:

```json
{
  "status": 404,
  "message": "User not found: unknown-user"
}
```

## Manual Testing with cURL

### Existing User

```bash
curl "http://localhost:8080/repo?user=octocat"
```

Example response:

```json
[
  {
    "name": "Hello-World",
    "userLogin": "octocat",
    "branches": [
      {
        "name": "main",
        "sha": "7fd1a60b01f91b314f59951f9a97c354825e7f3f"
      }
    ]
  }
]
```

### Non-Existing User

```bash
curl -i "http://localhost:8080/repo?user=this-user-does-not-exist"
```

Expected response:

```http
HTTP/1.1 404 Not Found
```

```json
{
  "status": 404,
  "message": "User not found: this-user-does-not-exist"
}
```

## Running Tests

Run all tests:

```bash
./gradlew test
```

Integration tests use WireMock to simulate GitHub API responses and do not require access to the real GitHub service.

## Design Decisions

* Spring RestClient is used as the HTTP client because it is the modern synchronous HTTP client provided by Spring.
* GitHub API base URL is externalized to configuration to simplify testing and environment-specific configuration.
* Integration tests use WireMock to avoid dependencies on external services.
* Fork repositories are filtered out according to the assignment requirements.
* Custom exception handling is implemented via `@RestControllerAdvice`.

## Project Structure

```text
src
├── main
│   ├── java
│   └── resources
└── test
    ├── java
    └── resources
```

## Notes

* GitHub API is accessed anonymously.
* Anonymous GitHub API requests are subject to GitHub rate limits.
* Branch information is retrieved using the GitHub branches endpoint for each repository.
* The application is intended as a demonstration project and does not implement caching or authentication.

```
```

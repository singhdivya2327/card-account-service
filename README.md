# Card Account API

A small Spring Boot REST service that I'm building step by step to refresh my
Java backend skills after a career break. It's a work in progress, and I add a
layer at a time as I finish each topic.

## Tech stack
- Java 21
- Spring Boot 4.1.2 (Spring Web MVC, Validation)
- Spring Security (OAuth2 resource server, JWT)
- Spring Data JPA (Hibernate) with MySQL
- JUnit 5, Mockito and MockMvc
- Gradle

## Run locally
Requires JDK 21 and MySQL, with a database `card_account_db` and a user `card_app`
that has access to it.

The API is secured with JWT bearer tokens. Set both variables before running:

```powershell
$env:JWT_SECRET="your-secret-at-least-32-characters-long"
$env:DB_PASSWORD="your-database-password"
.\gradlew.bat bootRun
```

Choose a profile before running: `$env:SPRING_PROFILES_ACTIVE="dev"` (or `"prod"`).

The app starts on http://localhost:8080.

## Endpoints
| Method | Path                                | Required scope   | Description                                                    |
|--------|-------------------------------------|------------------|----------------------------------------------------------------|
| GET    | /health                             | any valid token  | Returns a simple status text                                   |
| GET    | /accounts?page=0&size=10&sort=id    | `accounts.read`  | Returns a page of accounts (max page size 50)                  |
| GET    | /accounts/{id}                      | `accounts.read`  | Returns one account, or 404 if it doesn't exist                |
| POST   | /accounts                           | `accounts.write` | Creates an account and returns 201 (400 on invalid input)      |
| POST   | /accounts/transfer                  | `accounts.write` | Moves an amount between two ACTIVE accounts in one transaction |
| GET    | /whoami                             | any valid token  | Returns the caller's subject, scope and expiry                 |

Requests without a valid token get 401. A valid token without the required scope gets 403.
A transfer that breaks a rule (same account, inactive account, insufficient balance) gets 422.

## Error responses
| Status | When |
|--------|------|
| 400    | Invalid fields, or a body that is not valid JSON |
| 401    | No valid token |
| 403    | Token lacks the required scope |
| 404    | Account not found |
| 415    | Content-Type is not supported |
| 422    | A transfer breaks a rule (same account, inactive account, insufficient balance) |
| 500    | Unexpected error |

## Testing

```powershell
.\gradlew.bat test
```

These tests need no MySQL or secrets.

- Service unit tests: transfer and account closing rules
- Controller tests: responses and error bodies
- Security tests: 401, 403 and scope rules, including the transfer endpoint

## Status
Done:
- Project setup, package structure, health endpoint
- Card account model, service layer, and accounts endpoints (in-memory data)
- POST /accounts with request validation (400 on invalid input)
- Security: JWT bearer token validation with scope-based access
- Global exception handling (consistent JSON errors for 400, 404 and 500)
- MySQL with Spring Data JPA, and transactions
- Transfer and the rollback test
- Transactions and Pagination
- Unit, controller and security tests

Planned (in this order):
- Actuator, profiles and configuration properties
- Caching
- Integration tests, Docker and microservices

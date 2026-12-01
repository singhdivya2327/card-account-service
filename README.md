# Card Account API

A small Spring Boot REST service that I'm building step by step to refresh my
Java backend skills after a career break. It's a work in progress, and I add a
layer at a time as I finish each topic.

## Tech stack
- Java 21
- Spring Boot 4.1.2 (Spring Web MVC, Validation)
- Spring Security (OAuth2 resource server, JWT)
- Gradle

## Run locally
Requires JDK 21.

The API is secured with OAuth2 (JWT bearer tokens), so a secret is required at startup.
Set `JWT_SECRET` (at least 32 characters) before running:

```powershell
$env:JWT_SECRET="your-secret-at-least-32-characters-long"
.\gradlew.bat bootRun
```

The app starts on http://localhost:8080.

Requires MySQL with a database card_account_db. Set DB_PASSWORD as well as JWT_SECRET before running.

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

Planned (in this order):
- Unit tests, Docker, and splitting into microservices

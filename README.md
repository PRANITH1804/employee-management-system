# Employee Management System

A Spring Boot REST API for managing employees, with JWT authentication and role-based access control (ADMIN and USER).

## Features
- Employee CRUD: create, read, update and delete employees
- Search, department filter and sorting on the employee list
- JWT login and registration (stateless, tokens expire after 1 hour)
- Role-based access: USER and ADMIN can read employees; only ADMIN can create, update or delete
- Request validation with clear per-field error messages
- Consistent JSON error responses (401, 403, 404, 409, 400) through a global exception handler
- Duplicate email and duplicate username detection

## Tech stack
Java 17, Spring Boot 4.1.3, Spring Web, Spring Data JPA (Hibernate), Spring Security, Bean Validation, jjwt 0.12.6, Maven, H2 in-memory database (MySQL driver included)

## Run locally
Requires JDK 17.

```bash
./mvnw spring-boot:run        # Windows: .\mvnw.cmd spring-boot:run
```
The API starts at `http://localhost:8080`. The H2 database is in memory, so data resets on every restart.

**Default admin (local demo only):** username `admin`, password `Admin@12345`.
Override with the `ADMIN_PASSWORD` and `JWT_SECRET` environment variables. The values committed in `application.properties` are placeholders and must not be used in production.

## API endpoints

| Method | Endpoint | Access | Description |
|--------|----------|--------|-------------|
| POST | `/api/auth/register` | Public | Register a new user (role USER) |
| POST | `/api/auth/login` | Public | Log in and receive a JWT |
| GET | `/api/employees` | USER, ADMIN | List employees (search, department filter, sorting) |
| GET | `/api/employees/{id}` | USER, ADMIN | Get one employee |
| POST | `/api/employees` | ADMIN | Create an employee (201) |
| PUT | `/api/employees/{id}` | ADMIN | Update an employee |
| DELETE | `/api/employees/{id}` | ADMIN | Delete an employee (204) |

Send the token on protected endpoints as `Authorization: Bearer <token>`.

## Example usage

Log in:
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"Admin@12345"}'
```

Create an employee (replace `<token>`):
```bash
curl -X POST http://localhost:8080/api/employees \
  -H "Authorization: Bearer <token>" \
  -H "Content-Type: application/json" \
  -d '{"name":"Asha Raman","email":"asha@example.com","department":"Engineering","designation":"Software Engineer","salary":650000}'
```

## Error response format
```json
{
  "timestamp": "2026-12-08T10:44:48",
  "status": 400,
  "message": "Validation failed",
  "errors": { "salary": "Salary must be greater than 0" }
}
```

## Author
Pranith N. [LinkedIn](https://linkedin.com/in/pranith18) | [GitHub](https://github.com/PRANITH1804)
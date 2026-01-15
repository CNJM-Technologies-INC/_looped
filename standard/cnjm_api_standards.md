# CNJM Technologies INC
## API Standards & Conventions
### Author: James Mwangi Njenga (Camresh)
### Version: v1.0.0
---

## PURPOSE
This document outlines API-level architectural, security, and formatting standards to ensure consistency, scalability, and maintainability across all projects (POS, CRM, HRM, etc).

---

## TECHNOLOGY STACK
- **Backend Framework**: Java (default), FastAPI (preferred), Flask, CherryPy (for micro-use cases)
- **Frontend Clients**: Svelte, Vue, Vite, HTML
- **Transport Protocol**: REST (default), WebSocket (when real-time is necessary), GraphQL (rare)
- **Database**: PostgreSQL

---

## GENERAL DESIGN PRINCIPLES
- Stateless (Each API call is independent)
- RESTful structure
- Secure-by-default (zero trust)
- Versioned
- Response times should target < 200ms at 95th percentile
- Always write for **scale** (assume 1 billion+ users)

---

## ROUTING CONVENTIONS
- All routes must be **lowercase**, words separated by `/`
- Use **nouns** for resources, **verbs** for actions
- Prefix routes with version: `/api/v1/`

### Examples:
```http
GET    /api/v1/users
POST   /api/v1/users
GET    /api/v1/users/{user_id}
PATCH  /api/v1/users/{user_id}
POST   /api/v1/auth/login
GET    /api/v1/settings
````

---

## HTTP METHODS

* `GET`    → Read data
* `POST`   → Create new data
* `PATCH`  → Partially update data
* `PUT`    → Replace entire resource
* `DELETE` → Remove data

---

## REQUEST / RESPONSE FORMAT

* **Content-Type**: `application/json`
* **Accept**: `application/json`

### Request Sample:

```json
{
  "username": "camresh",
  "password": "secure_password123"
}
```

### Response Standard:

```json
{
  "status": true,
  "message": "User created successfully.",
  "data": {
    "user_id": 123,
    "username": "camresh"
  },
  "errors": null
}
```

### On Error:

```json
{
  "status": false,
  "message": "Validation failed",
  "data": null,
  "errors": {
    "email": "Email is already taken"
  }
}
```

---

## SECURITY

* HTTPS only (mandatory)
* Use OAuth2 + JWT for authentication
* Refresh tokens on `/api/v1/auth/refresh`
* Protect all sensitive routes with scopes (RBAC or ABAC)
* Rate-limiting required per IP/user
* Log every login, token usage, or password reset

---

## AUTHENTICATION & AUTHORIZATION

* JWT stored in HTTP-only cookie (preferred)
* Scopes like: `admin:read`, `sales:create`, `pos:read`
* Custom role-based access handled in decorators

---

## PAGINATION, SORTING, FILTERING

* Pagination: `?page=1&limit=20`
* Sorting: `?sort_by=created_at&order=desc`
* Filtering: `?gender=male&status=active`

---

## FILE UPLOADS

* Multipart form with file + metadata JSON
* Limit: 25MB unless specifically overridden

---

## LOGGING & AUDIT

* All sensitive routes/actions should log:

  * user\_id
  * IP address
  * action taken
  * affected resource
  * status code

---

## NOTIFICATIONS & WEBSOCKETS

* WebSockets allowed only for:

  * Real-time POS sync
  * Live notification feeds
* Use fallback polling endpoints for reliability

---

## VERSIONING

* Always include version in route prefix
* Deprecated versions must be announced 60 days prior

---

## MONITORING

* Set up Prometheus-compatible metrics endpoint at:
  `/api/v1/metrics`
* Log all 4xx/5xx requests with context
* Health check at `/api/v1/health` returns:

```json
{ "status": "ok", "time": "2025-05-31T19:22:04+03:00" }
```

---

## NAMING CONVENTIONS

* Resource names: plural (`users`, `products`)
* JSON keys: `snake_case`
* Avoid acronyms, keep keys descriptive

---

## TESTING & MOCKING

* Every endpoint must have:

  * Success test
  * Validation error test
  * Unauthorized test
* Use FastAPI’s `TestClient` or `pytest` for mocks

---

## DOCUMENTATION

* All APIs documented via **OpenAPI (Swagger)** at:
  `/api/v1/docs`
* If exposing to third-party: Publish an external doc (versioned)

---

## OPEN QUESTIONS TO CONSIDER

* Should services be multi-tenant?
* Should we use background workers (Celery, RQ) for POS queues?
* Should audit logs also emit to a central logging DB?

---

**End of API Standards**

```
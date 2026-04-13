# Hotel Reservation System RESTful API

> **EPL425 – Internet Technologies · University of Cyprus · Spring 2025-2026**  
> Homework 2: RESTful API served with Spring Boot


---

## Table of Contents

1. [Overview](#overview)
2. [Tech Stack](#tech-stack)
3. [Project Structure](#project-structure)
4. [Database Setup](#database-setup)
5. [Running the Application](#running-the-application)
6. [API Reference](#api-reference)
7. [Authentication & Authorization](#authentication--authorization)
8. [Test Credentials](#test-credentials)
9. [HRS Dashboard Integration](#hrs-dashboard-integration)
10. [Implemented Features](#implemented-features)

---

## Overview

A fully RESTful API for a **Hotel Reservation System (HRS)** that supports:

- Full **CRUD** operations on `persons` and `reservations`
- Role-based access control (**GUEST** / **MANAGER**) via HTTP Basic Authentication
- Optional query-parameter filtering (city search, date range, validity)
- Seamless integration with the provided **HRS Dashboard** (Postman / browser)

---

## Tech Stack

| Layer       | Technology                     |
|-------------|--------------------------------|
| Framework   | Spring Boot 3.4.4              |
| Language    | Java 21                        |
| Build tool  | Maven                          |
| ORM         | Spring Data JPA (Hibernate)    |
| Security    | Spring Security 6 (Basic Auth) |
| Database    | MariaDB / MySQL (via XAMPP)    |
| Serialiser  | Jackson (ISO-8601 dates)       |


---

## Database Setup

### 1. Start XAMPP

Launch **Apache** and **MySQL** from the XAMPP Control Panel.

### 2. Import the schema

Open **phpMyAdmin** (`http://localhost/phpmyadmin/`) and import the provided `hrs.sql` file.  
This creates the `hrs` database with three tables (`roles`, `persons`, `reservations`) and seeds
the two roles (`GUEST`, `MANAGER`).

### 3. Verify

You should see the `hrs` database with these tables:

| Table         | Key columns                                              |
|---------------|----------------------------------------------------------|
| `roles`       | id, name                                                 |
| `persons`     | id, role\_id, username, password, firstname, lastname, city, date\_of\_birth |
| `reservations`| id, person\_id, start\_date, end\_date, valid            |

> **Default credentials:** root / *(empty password)* – matching `application.properties`.

---

## Running the Application

```bash
# From the project root
mvn spring-boot:run
```

Or build a JAR and run it:

```bash
mvn clean package -DskipTests
java -jar target/HRS-0.0.1-SNAPSHOT.jar
```

The API starts on **`http://localhost:8080`**.

### First-run seed

On first startup, `DataInitializer` automatically inserts the four mandatory test users
(with BCrypt-encoded passwords) into an empty `persons` table. No manual SQL is needed.

---

## API Reference

### Persons

| Method   | Endpoint                          | Auth       | Description                          |
|----------|-----------------------------------|------------|--------------------------------------|
| `GET`    | `/api/persons`                    | MANAGER    | List all persons (optional `?city=`) |
| `GET`    | `/api/persons/{id}`               | Any        | Get person by id                     |
| `POST`   | `/api/persons/roleid/{rid}`       | **Public** | Register new person                  |
| `PUT`    | `/api/persons/{id}/roleid/{rid}`  | MANAGER    | Update person                        |
| `DELETE` | `/api/persons`                    | MANAGER    | Delete all persons                   |
| `DELETE` | `/api/persons/{id}`               | MANAGER    | Delete person by id                  |

**Query parameters for `GET /api/persons`:**

| Parameter | Type   | Description                                          |
|-----------|--------|------------------------------------------------------|
| `city`    | String | Partial, case-insensitive match on the `city` field  |

**POST / PUT body example:**

```json
{
  "username":    "jsmith",
  "password":    "epl42$",
  "firstname":   "John",
  "lastname":    "Smith",
  "city":        "London",
  "dateOfBirth": "2020-03-04"
}
```

> `password` is **write-only**: it is accepted in requests but never returned in responses.

---

### Reservations

| Method   | Endpoint                            | Auth          | Description                  |
|----------|-------------------------------------|---------------|------------------------------|
| `GET`    | `/api/reservations`                 | MANAGER       | List all (optional filters)  |
| `GET`    | `/api/reservations/{id}`            | GUEST/MANAGER | Get reservation by id        |
| `POST`   | `/api/reservations/persons/{pid}`   | GUEST/MANAGER | Create for person `pid`      |
| `PUT`    | `/api/reservations/{id}`            | GUEST/MANAGER | Update reservation           |
| `DELETE` | `/api/reservations`                 | MANAGER       | Delete all reservations      |
| `DELETE` | `/api/reservations/{id}`            | MANAGER       | Delete reservation by id     |

**Query parameters for `GET /api/reservations`:**

| Parameter   | Type    | Description                                                              |
|-------------|---------|--------------------------------------------------------------------------|
| `startDate` | Date    | ISO-8601 (`YYYY-MM-DD`). Lower bound (inclusive). Defaults to today if `endDate` is also absent. |
| `endDate`   | Date    | ISO-8601 (`YYYY-MM-DD`). Upper bound (inclusive).                        |
| `valid`     | Boolean | `true` / `false`. Omit to return both.                                   |

**POST body example:**

```json
{
  "startDate": "2026-06-01",
  "endDate":   "2026-06-08",
  "valid":     true
}
```

**GET response example:**

```json
{
  "id": 1,
  "person": {
    "id": 2,
    "username": "dalves",
    "role": { "id": 2, "name": "MANAGER" },
    "firstname": "Dany",
    "lastname":  "Alves",
    "city":      "Rome",
    "dateOfBirth": "2019-09-22"
  },
  "startDate": "2026-06-01",
  "endDate":   "2026-06-08",
  "valid":     true
}
```

---

### HTTP Response Codes

| Code | Meaning                                                     |
|------|-------------------------------------------------------------|
| 200  | OK – successful GET or PUT                                  |
| 201  | Created – successful POST                                   |
| 204  | No Content – successful DELETE, or empty result set         |
| 401  | Unauthorized – missing or invalid credentials               |
| 403  | Forbidden – authenticated but insufficient role             |
| 404  | Not Found – resource or path variable not found             |
| 500  | Internal Server Error                                       |

---

## Authentication & Authorization

All endpoints use **HTTP Basic Authentication** except `POST /api/persons/roleid/{rid}`.

| Action                          | GUEST | MANAGER |
|---------------------------------|:-----:|:-------:|
| Register (POST person)          | ✓ (public) | ✓ (public) |
| Retrieve single person          | ✓     | ✓       |
| Retrieve all persons            |       | ✓       |
| Update person                   |       | ✓       |
| Delete person(s)                |       | ✓       |
| Create reservation              | ✓     | ✓       |
| Retrieve single reservation     | ✓     | ✓       |
| Retrieve all reservations       |       | ✓       |
| Update reservation              | ✓     | ✓       |
| Delete reservation(s)           |       | ✓       |

---

## Test Credentials

These four users are automatically seeded on first startup:

| Username  | Password | Role    | Firstname | Lastname | City   | DOB        |
|-----------|----------|---------|-----------|----------|--------|------------|
| `jsmith`  | `epl42$` | GUEST   | John      | Smith    | London | 2020-03-04 |
| `dalves`  | `secure` | MANAGER | Dany      | Alves    | Rome   | 2019-09-22 |
| `atrevor` | `letmein`| GUEST   | Andrew    | Trevor   | London | 2021-12-11 |
| `mgarcia` | `!234$`  | MANAGER | Mikel     | Garcia   | Geneva | 2020-08-31 |

---

## HRS Dashboard Integration

1. Extract `HRSDashboard.zip` into `C:\xampp\htdocs\hrs\`
2. Open `hrs/js/script.js` — if the API runs on localhost:8080 the default values are correct
3. Access the dashboard at `http://localhost/hrs`

> **CORS** is pre-configured in `SecurityConfig` to allow all origins, so the dashboard can
> communicate with the API without browser CORS errors.

---

## Implemented Features

- [x] Full CRUD for `persons` (GET all/one, POST, PUT, DELETE all/one)
- [x] Full CRUD for `reservations` (GET all/one, POST, PUT, DELETE all/one)
- [x] HTTP Basic Authentication via Spring Security 6
- [x] Role-based authorization (GUEST / MANAGER)
- [x] Custom JSON responses for 401 Unauthorized and 403 Forbidden
- [x] `GET /api/persons?city=` – partial, case-insensitive city filter
- [x] `GET /api/reservations?startDate=&endDate=&valid=` – date-range and validity filter
- [x] Password write-only (`@JsonProperty(access = WRITE_ONLY)`)
- [x] Reservations excluded from person response (`@JsonIgnore`)
- [x] BCrypt password encoding for all stored passwords
- [x] Automatic first-run seeding of 4 mandatory test users
- [x] CORS configured for HRS Dashboard compatibility
- [x] Professional package structure and Javadoc comments
- [x] Bonus feature implemented

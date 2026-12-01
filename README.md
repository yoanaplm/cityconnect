# CityConnect

CityConnect is a web platform where people create an account, see the activities and groups in the city they live in, and join them. Sign-ups for activities are handled by a separate microservice, `participation-service`, which enforces the capacity and keeps a waiting list.

## Features

- Registration and login with validation (Spring Security, BCrypt, roles `USER` and `ADMIN`)
- Admin: create and list activities (restricted to the `ADMIN` role)
- Users see upcoming activities in their own city
- Join and cancel an activity through the microservice, with CONFIRMED or WAITLISTED status
- Groups: create a group in your city, join it and leave it, see its members
- Global error handling with friendly pages, including when the microservice is unavailable
- Logging in every service
- Caching of the upcoming activities list
- Two scheduled jobs: a daily digest (cron) and a periodic cache eviction (fixed rate)

## Tech stack

Java 21, Spring Boot 4.0.10, Spring MVC with Thymeleaf, Spring Data JPA, Spring Security, OpenFeign, Spring Cache, Bean Validation, MySQL, Maven.

## Architecture

The code is organised by feature (`user`, `activity`, `group`, `participation`) with a `web` package for controllers and DTOs, plus `config`, `exception` and `scheduling`. Controllers only delegate to services. Services hold the business rules and use repositories. The Feign client in `participation.client` talks to the microservice, which owns all registration data and has its own database.

The microservice repository: https://github.com/yoanaplm/participation-svc.git

## Pages

Home, login, registration, activities, my activities, groups, group creation, group details, admin activities, admin activity form, and an error page.

## Scheduled jobs

- Daily digest (cron, every day at 08:00): logs the activities that start within the next 24 hours.
- Cache eviction (fixed rate, every 5 minutes): clears the cached activity lists so that activities that already started disappear.

Both schedules are configured in `application.properties`.

## Running the application

1. Start MySQL locally and set your username and password in `src/main/resources/application.properties`.
2. Start `participation-service` first (it runs on port 8081).
3. Start this application:
   ```
   ./mvnw spring-boot:run
   ```
4. Open http://localhost:8080.
5. If your MySQL user has a password, set it in the environment variable DB_PASSWORD.

An admin account is created at startup from the `app.admin.*` properties (default: username `admin`, password `12345678`). It is for local development only.

## Tests

```
./mvnw test
```

Unit tests with Mockito cover the user, activity, group and participation services. Line coverage is about 71%.
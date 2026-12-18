# TravelEase: Tourism & Travel Management System

Database Systems project. **Frontend** (HTML, CSS, JavaScript) -> **Spring Boot** (Java) -> **MySQL** (MySQL Workbench 8.0).
Every button runs SQL on MySQL. The database is the main part of the project.

## What you need
- MySQL Server 8.0 and MySQL Workbench 8.0
- JDK (the version in `pom.xml`, `java.version` = 25; change that number if your JDK is older)
- VS Code with the Java and Spring Boot extensions, or Maven

## Run it (4 steps)
1. **Create the database.** In MySQL Workbench open `database/TravelEase_setup.sql` and run all of it (lightning button). It creates `TravelEaseDB` with 12 tables, sample data, 2 views, 2 procedures and a trigger. Running it again resets the database.
2. **Set your password.** Open `src/main/resources/application.properties` and replace `YOUR_MYSQL_PASSWORD` with your MySQL password. Do this on your own computer only.
3. **Start the application.** In VS Code open `TraveleaseApplication.java` and click Run, or in a terminal in this folder run `mvn spring-boot:run`.
4. **Open** http://localhost:8080 in your browser. To check the database connection open http://localhost:8080/api/test-db.

If the page says it cannot reach the server, the application is not running. If you get "Access denied", the password in step 2 is wrong. Open the pages through http://localhost:8080, not by double-clicking the HTML files.

## Folders
| Path | Content |
|---|---|
| `database/TravelEase_setup.sql` | tables, constraints, sample data, views, procedures, trigger |
| `database/queries_behind_buttons.sql` | every query behind every button, runnable in Workbench |
| `database/constraint_tests.sql` | 17 wrong-data statements that MySQL must reject, plus a default-values test |
| `database/alter_drop_demo.sql` | ALTER TABLE and DROP demonstration on a practice table |
| `docs/Project_Report_Notes.md` | relationships, 1NF/2NF/3NF, constraints, button-to-SQL map, viva questions |
| `src/main/java/com/tourism/travelease` | Spring Boot backend |
| `src/main/resources/static` | the 7 frontend pages |

## Backend files
- One controller per table (`CustomerController`, `HotelController`, ...): list, insert, update and delete with `JdbcTemplate`.
- `BookingRequestController`: the New Booking form, saved as one transaction in 3 tables.
- `QueryCatalog` and `QueryController`: all search, filter, report and advanced queries. The SQL text lives in `QueryCatalog`.
- `ApiExceptionHandler`: turns MySQL errors (foreign key, duplicate, CHECK, wrong type, trigger) into short messages shown on screen.
- `ReportController` and `SearchController` from your earlier version were replaced by `QueryController`, so every query is written in one place.

## Live deployment (Vercel)

- **URL:** https://travelease-azure.vercel.app
- **Hosting:** Vercel Container Runtime (Fluid compute). `Dockerfile.vercel` builds the Spring Boot jar with Maven + JDK 25 and runs it on `eclipse-temurin:25-jre`. The app listens on `PORT` (Vercel routes to port 80 by default). Pushing to `main` redeploys automatically.
- **Database:** free shared MySQL 8 at filess.io (10 MB, 5 connections). `database/TravelEase_setup_cloud.sql` is the same tables, sample data, views and stored procedures, without `DROP/CREATE DATABASE` (the host provides the database) and without the two `Payment` triggers: filess.io has binary logging on and does not grant the `SUPER` privilege that MySQL requires to create triggers. The same over-payment rule is enforced in `PaymentController.checkNotOverpaid`, and the local database still uses the original trigger-based setup.
- **Vercel environment variables** (Production and Preview):
  - `SPRING_DATASOURCE_URL` = `jdbc:mysql://<host>:<port>/<database>?sslMode=REQUIRED&allowPublicKeyRetrieval=true&connectionTimeZone=UTC`
  - `SPRING_DATASOURCE_USERNAME`
  - `SPRING_DATASOURCE_PASSWORD`
- `application.properties` limits the Hikari pool to 3 connections (`minimum-idle=0`) because the free database allows only 5 connections in total.

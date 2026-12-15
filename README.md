# Smart Agriculture Management System

A runnable Java full-stack starter application built with Spring Boot, Thymeleaf, Spring Data JPA and H2. It uses a server-rendered responsive website (no separate Node/React setup required).

## Requirements
- Java 17 or newer
- Maven 3.8+ (or use the included Windows `run.bat` if Maven is installed)
- Internet for the first Maven dependency download

## Run on Windows
1. Extract this ZIP.
2. Open the extracted folder.
3. Double-click `run.bat`, or open PowerShell in this folder and run:
   `mvn spring-boot:run`
4. Open http://localhost:8080
5. Choose a dashboard role to enter the demo app.

## Run on macOS/Linux
`mvn spring-boot:run`

## Included modules
- Five role views: Admin, Farmer, Agriculture Officer, Inventory Manager, Field Worker (role selector is a demo switch, not production authentication).
- Dashboard summary and low-stock alerts.
- Farmer records: create/list/delete.
- Crop plans: create/list/delete.
- Inventory: create/list/delete with reorder-level alert.
- Farm tasks: create/list/delete.
- Smart advisory pages with general crop, plant-health, irrigation, fertilizer and market-tracking guidance.
- Summary API: http://localhost:8080/api/summary
- H2 console: http://localhost:8080/h2-console (JDBC URL: `jdbc:h2:file:./data/smartagri`, user `sa`, blank password).

## Database
By default the app uses a local file-based H2 database in `./data`, so no MySQL or Docker installation is required. To use MySQL, create a database named `smartagri`, then set these environment variables before starting:
- `SPRING_PROFILES_ACTIVE=mysql`
The provided `application-mysql.properties` contains example connection settings; update username/password for your machine.

## Important scope notes
This is a complete runnable academic starter with working persistence and CRUD workflows. It is not production-hardened. The role selector does not enforce authorization, and there is no password-based authentication. Weather, live mandi pricing, AI crop prediction, image-based disease diagnosis, SMS/email notifications and external AI integrations are not connected. Advisory pages provide general educational guidance only. Add Spring Security, validated real data providers and expert-reviewed agronomy logic before real farm deployment.

# SmartHR – Employee Management & Leave Tracking

## Stack
HTML5, CSS3, Bootstrap 5, JavaScript, Java 17, Spring Boot 3, Spring Data JPA, MySQL, Maven.

## Included working modules
- Employee create, list, delete and update API (update endpoint available)
- Attendance check-in and check-out
- Leave application and approval/rejection
- Dashboard summary counts

## Important learning-project limitation
This starter is a local development MVP. It does **not** yet implement real login, password storage, or server-enforced role-based authorization. The “Admin demo” label is only a UI label. Do not deploy it publicly or use real employee personal data until authentication, authorization, audit logging, privacy controls and production security have been implemented and tested.

## Requirements
- JDK 17+
- Maven 3.8+
- MySQL 8+
- VS Code or IntelliJ IDEA
- Live Server extension (or another static file server)

## Database setup
1. Start MySQL.
2. Open `backend/src/main/resources/application.properties`.
3. Replace `CHANGE_ME` with your local MySQL password.
4. Run `database/schema.sql` in MySQL Workbench if you prefer to create the database manually. The JDBC URL also creates it if missing and your MySQL user has permission.

## Run backend
From the `backend` folder:
```bash
mvn spring-boot:run
```
Backend base URL: http://localhost:8080

## Run frontend
Open the `frontend` folder in VS Code and use Live Server on `index.html`.
Expected frontend origin: http://127.0.0.1:5500

## Main API endpoints
- GET/POST `/api/employees`
- GET/PUT/DELETE `/api/employees/{id}`
- GET `/api/attendance`
- POST `/api/attendance/check-in/{employeeId}`
- PUT `/api/attendance/check-out/{attendanceId}`
- GET/POST `/api/leaves`
- PUT `/api/leaves/{id}/decision?status=APPROVED`
- GET `/api/dashboard`

## Notes
- JPA creates the entity tables automatically with `ddl-auto=update`.
- This is a starter codebase. Test every endpoint locally and extend it with authentication/authorization before presenting it as a production-ready HR platform.

# Student Attendance Management System

A Spring MVC web app (Spring Boot + Thymeleaf + Spring Data JPA + MySQL) that lets a
teacher manage students, mark daily attendance, view history, and see monthly
attendance percentages. Includes student photo upload.

## Features
- **Add / Edit / Delete / View Student** (CRUD) with photo upload
- **Mark Attendance** for the whole class on a given date (Present / Absent / Late)
- **View Attendance History** per student
- **Monthly Attendance Percentage** report per student
- **One-to-Many relationship**: one `Student` has many `Attendance` records

## Tech Stack
- Java 17, Spring Boot 3.3 (Spring MVC, Spring Data JPA, Validation)
- Thymeleaf (server-rendered views) + Bootstrap 5 (CDN, no build step needed)
- MySQL (via MySQL Workbench)
- Maven

## Project Structure
```
src/main/java/com/attendance/
  ├── AttendanceApplication.java     # main class
  ├── config/WebConfig.java          # serves uploaded photos at /uploads/**
  ├── entity/Student.java            # "one" side of relationship
  ├── entity/Attendance.java         # "many" side of relationship
  ├── entity/AttendanceStatus.java   # PRESENT / ABSENT / LATE enum
  ├── repository/                    # Spring Data JPA repositories
  ├── service/                       # business logic (CRUD, photo storage, % calc)
  └── controller/                    # Spring MVC controllers
src/main/resources/
  ├── application.properties         # <-- put your MySQL credentials here
  └── templates/                     # Thymeleaf views
database.sql                         # optional manual schema for MySQL Workbench
uploads/photos/                      # uploaded student photos are stored here
```

## 1. Set up MySQL (MySQL Workbench)
You have two options — pick whichever you prefer:

**Option A (recommended, zero SQL needed):**
Just make sure a MySQL server is running and you know your username/password.
The app is configured with `createDatabaseIfNotExist=true` and
`spring.jpa.hibernate.ddl-auto=update`, so it will create the `attendance_db`
database and the `students` / `attendance` tables automatically on first run.

**Option B (manual):**
Open MySQL Workbench, connect to your server, and run the script in
`database.sql`. It creates the same schema Hibernate would create.

## 2. Add your database credentials
Open `src/main/resources/application.properties` and replace:
```properties
spring.datasource.username=YOUR_MYSQL_USERNAME
spring.datasource.password=YOUR_MYSQL_PASSWORD
```
with your actual MySQL Workbench username and password. If your MySQL server
isn't on `localhost:3306`, also update `spring.datasource.url`.

## 3. Run the project
```bash
mvn spring-boot:run
```
Or import it as a Maven project into IntelliJ IDEA / Eclipse / VS Code and run
`AttendanceApplication.java` directly.

The app starts on **http://localhost:8080** and redirects to the student list.

## 4. Using the app
1. **Students** page (`/students`) — add students with name, roll number, class,
   email, phone, and an optional photo.
2. **Mark Attendance** (`/attendance/mark`) — pick a date, then mark each
   student Present/Absent/Late and save. Re-visiting the same date lets you
   correct that day's attendance (it updates rather than duplicates).
3. **History** — from the student list, click "History" to see a student's
   full attendance log.
4. **Monthly Report** (`/attendance/monthly-report`) — pick a student, year,
   and month to see their attendance percentage for that month
   (`present days / total marked days × 100`).

## Notes on photo upload
- Photos are saved to the `uploads/photos/` folder (configurable via
  `app.upload.dir` in `application.properties`), each renamed with a random
  UUID prefix to avoid filename collisions.
- Only the filename is stored in the `students.photo_path` column — the file
  itself lives on disk, not in the database.
- `WebConfig` maps `/uploads/**` to that folder so `<img>` tags can display
  the photos directly.
- Max upload size is 5MB (adjustable via `spring.servlet.multipart.max-file-size`).

## Extending it further
- Add Spring Security for teacher login
- Add class/section filtering on the student list
- Export monthly report to PDF/Excel
- Add a dashboard with charts (e.g. Chart.js) summarizing class-wide attendance

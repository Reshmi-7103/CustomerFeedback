# Customer Feedback - Spring Boot Project

A simple full-stack project based on the supplied customer feedback assignment.

## What it does

- Customer registration: username, email, password, confirm password.
- Login/logout for a customer or administrator.
- A customer can create one feedback, view it, and edit it.
- The administrator can create feedback for a registered customer who has not submitted one, read all feedback, edit and delete feedback.
- Feedback includes created and last-updated dates.
- A PostgreSQL database saves the data across restarts.

## 1. Which software do I need?

- JDK **17 or 21**.
- Maven **3.9+** (or the Maven integration included with Eclipse/STS).
- Eclipse IDE with Maven support (m2e), Spring Tool Suite, or IntelliJ IDEA.
- A web browser.
- PostgreSQL server and optionally pgAdmin 4.

The first build downloads Maven dependencies, so an internet connection is needed. The project uses Spring Boot 3.5.8, Java 17, Thymeleaf, Spring MVC, Spring Data JPA, PostgreSQL and Spring Security.

## 1A. Set up PostgreSQL (before running)

1. Start your local PostgreSQL service. Open pgAdmin and connect to your server.
2. In the `postgres` database, open Query Tool and execute:

```sql
CREATE DATABASE customer_feedback;
```

3. Open `src/main/resources/application.properties`. Change the password placeholder to your PostgreSQL password, or set the `DB_PASSWORD` environment variable in Eclipse Run Configurations > Environment.
4. The default username is `postgres`, port is `5432`, and host is `localhost`. Change the properties or their environment variables if your installation differs.
5. Start Spring Boot. Hibernate automatically creates the `app_users` and `feedback` tables inside the database. No manual table creation is needed.

To check the records in pgAdmin, select the new database, open Query Tool and run:

```sql
SELECT id, username, email, role FROM app_users;
SELECT * FROM feedback;
```

Do not share your database password or commit it to a public repository.

**Note:** The PostgreSQL database password and the application admin login password are different.


## 2. Run in Eclipse / Spring Tool Suite

1. Extract the ZIP.
2. In Eclipse: **File > Import > Maven > Existing Maven Projects**.
3. Select the extracted `CustomerFeedback` folder (it contains `pom.xml`).
4. Select the project and press **Finish**. Wait for Maven to download dependencies.
5. Check the project uses a JDK (17 or 21): **Window > Preferences > Java > Installed JREs**.
6. Open `src/main/java/com/example/feedback/CustomerFeedbackApplication.java`.
7. Right-click > **Run As > Java Application** (or **Spring Boot App** in Spring Tool Suite).
8. Open **http://localhost:8080**.

If port 8080 is busy, change `server.port` in `src/main/resources/application.properties` to 8081 and open http://localhost:8081.

## 3. Run from terminal (alternative)

Open terminal inside CustomerFeedback:

```sh
mvn clean spring-boot:run
```

Run automated tests (optional): first create a **separate** PostgreSQL database named `customer_feedback_test` in pgAdmin. The test uses the same host, port and database credentials, and automatically creates and drops its test tables. Never use a database containing real data for tests.

```sql
CREATE DATABASE customer_feedback_test;
```

Then run:

```sh
mvn test
```

Build an executable application (skip tests if you have not created the separate test database):

```sh
mvn clean package -DskipTests
java -jar target/customer-feedback-1.0.0.jar
```

## 4. Login credentials

### Customer

First, click **Create an account**. For example:

| Field | Sample |
|---|---|
| Username | gaurav |
| Email | gaurav@example.com |
| Password | DemoUser123 |
| Confirm password | DemoUser123 |

Register, log in, add feedback, view the saved feedback, and then edit it.

### Administrator (local demo only)

- Username: **admin**
- Password: **Admin@12345**

The admin account is created automatically on the first run. The password is hashed with BCrypt. To use your own password, set an environment variable **APP_ADMIN_PASSWORD** before the first run (in Eclipse: Run Configurations > Environment). If the database already contains an admin, changing this variable does not reset that account. The supplied default is only for the local classroom project. Do not deploy it publicly with a known password.

## 5. Folder structure

```
CustomerFeedback/
├── pom.xml
├── README.md
├── database_setup.sql
└── src/
    ├── main/
    │   ├── java/com/example/feedback/
    │   │   ├── CustomerFeedbackApplication.java
    │   │   ├── config/
    │   │   │   ├── SecurityConfig.java
    │   │   │   └── AdminInitializer.java
    │   │   ├── model/
    │   │   │   ├── AppUser.java
    │   │   │   └── Feedback.java
    │   │   ├── repository/
    │   │   │   ├── UserRepository.java
    │   │   │   └── FeedbackRepository.java
    │   │   ├── service/
    │   │   │   ├── UserService.java
    │   │   │   └── FeedbackService.java
    │   │   └── controller/
    │   │       ├── AuthController.java
    │   │       ├── FeedbackController.java
    │   │       └── AdminController.java
    │   └── resources/
    │       ├── application.properties
    │       ├── templates/ (9 HTML files)
    │       └── static/css/style.css
    └── test/java/com/example/feedback/
        └── FeedbackFlowTest.java
```

## 6. Code understanding: execution flow (easy Hinglish)

### Spring Boot start kaise hota hai?

`CustomerFeedbackApplication.main()` → `SpringApplication.run()` → Spring Boot controller, services, repositories aur configuration classes detect karta hai → embedded web server start hota hai → Hibernate PostgreSQL database tables ready karta hai → `AdminInitializer` first-time admin banata hai.

### Registration

Browser: `register.html` form sends POST /register
→ `AuthController.register()` parameters receive karta hai
→ `UserService.register()` username, email, duplicate user aur password validate karta hai
→ BCrypt password hash banata hai
→ `UserRepository.save(user)` DB mein record insert karta hai
→ Login page par redirect.

### Login

Browser: `login.html` sends POST /login
→ Spring Security automatically request handle karta hai
→ `UserService.loadUserByUsername()` database se user fetch karta hai
→ BCrypt password verify hota hai
→ Successful login par /home
→ `AuthController.home()` role check karta hai
→ USER: /feedback | ADMIN: /admin/dashboard.

### Add feedback

`GET /feedback/add` → `FeedbackController.addPage()` → form page.
Submit: `POST /feedback/add` → `FeedbackController.add()` → logged-in user ID session se milti hai → `FeedbackService.add()` checks one feedback per customer → `FeedbackRepository.save()` → database INSERT → /feedback.

### Edit feedback

`GET /feedback/edit` → controller existing feedback find karta hai → textarea prefilled.
Submit: `POST /feedback/edit` → `FeedbackService.updateForUser()` old feedback ka message change karta hai → repository save → UPDATE → dashboard.

### Admin CRUD

Admin login → /admin/dashboard → `AdminController.dashboard()` → `FeedbackService.getAll()` → `FeedbackRepository.findAllByOrderByUpdatedAtDesc()` → table.

- **Create:** select eligible customer, enter feedback → `FeedbackService.add()` → INSERT.
- **Read:** select View → `FeedbackService.getById()` → SELECT → details page.
- **Update:** select Edit, submit → `FeedbackService.updateById()` → UPDATE.
- **Delete:** select Delete, confirm → POST → `FeedbackService.delete()` → DELETE.

### What do the layers mean?

| Layer | Simple explanation |
|---|---|
| HTML (Thymeleaf) | User interface, displays content and collects form data |
| Controller | Receives HTTP request and calls the service |
| Service | Business rules and validation |
| Repository | Database operations using Spring Data JPA |
| Entity/model | Java objects that map to database tables |
| Security | Login, roles, password hashing and CSRF protection |

### Important annotations

| Annotation | Meaning |
|---|---|
| @SpringBootApplication | Starts Spring Boot and scans application classes |
| @Controller | MVC controller returns a view name |
| @GetMapping | Handles GET (display a page) |
| @PostMapping | Handles POST (submit a form / change data) |
| @RequestParam | Reads a submitted form field |
| @PathVariable | Reads a value from the URL, e.g. feedback ID |
| @Service | Business logic bean |
| @Entity | Maps a Java class to a DB table |
| @Id | Primary key |
| @GeneratedValue | Automatically generates IDs |
| @OneToOne | Each feedback belongs to exactly one customer |
| @Transactional | Runs database changes inside a transaction |
| @Bean | Registers a Spring-managed object |

## 7. URL mapping

| Method | URL | Purpose |
|---|---|---|
| GET | /login | Login form |
| POST | /login | Spring Security authentication |
| GET / POST | /register | Registration |
| GET | /home | Role-based redirect |
| GET | /feedback | View own feedback |
| GET / POST | /feedback/add | Add own feedback |
| GET / POST | /feedback/edit | Edit own feedback |
| GET | /admin/dashboard | All feedback |
| GET / POST | /admin/feedback/add | Admin create |
| GET | /admin/feedback/{id} | Admin read |
| GET / POST | /admin/feedback/{id}/edit | Admin update |
| POST | /admin/feedback/{id}/delete | Admin delete |
| POST | /logout | Logout |

## 8. Database structure

```
APP_USERS                         FEEDBACK
----------------                 -----------------------
id           PK  ─────────────── user_id  FK, UNIQUE
username     UNIQUE               id       PK
email        UNIQUE               message
password     BCrypt hash          created_at
role         USER / ADMIN         updated_at
```

The unique foreign key means a user can have at most one feedback. Hibernate creates both tables automatically. PostgreSQL stores the data in the customer_feedback database. Restarting Spring Boot does not delete your data. The development setting ddl-auto=update creates or updates the schema; do not use create-drop on your actual database.

## 9. Manual test checklist

1. Register a new user and log in. Wrong password must fail.
2. Add feedback, see it on the dashboard, then edit it.
3. Register another user. They should not see the first user's feedback.
4. Log in as admin, view all feedback, add one for the new user, edit, then delete it.
5. Try to access /admin/dashboard as a customer: it should be forbidden.
6. Restart the server; the existing user and feedback should remain.

## Design decisions

- The assignment implies one feedback per user; that rule is enforced in the service and database.
- Both roles use the same login page, and the role decides which dashboard to open.
- PostgreSQL is used exclusively for application data and the integration test. The database must be running before the app starts.
- Admin creation is limited to registered users without feedback.
- The page layouts are original and follow the assignment's fields and actions.
- This is a local learning project, not a production deployment. The server listens only on localhost.

## 10. Verification performed

- The Java code compiled and the complete Spring Boot integration scenario passed against a real PostgreSQL 16.16 database.
- Registration, password hashing, authentication, role redirects, customer feedback create/read/edit, duplicate feedback prevention, administrator CRUD, access restrictions, CSRF protection and logout were exercised.
- The test used a separate temporary PostgreSQL database. The supplied application is configured for a persistent local PostgreSQL database, not the temporary test database.
- The reduced Java 21 test environment required Maven compiler source/target 17 instead of --release 17. A standard JDK 17 or 21 should use the ordinary Maven commands.
- HTML templates were rendered through the application during the integration test. Visual layout was not re-inspected for the PostgreSQL-only change.

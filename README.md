# Student Feedback System

Mini project from the **Full Stack Development** internship (SkillDzire / APSCHE) by Tejaswini Jetti,
University College of Engineering Narasaraopet, JNTUK.

Students submit ratings and comments for a course and faculty through an online form. Every response is
stored in MySQL. **Only the logged-in administrator can read the feedback**, see the average rating per
course, and export everything to CSV.

## Architecture (three-tier)

| Layer | What | Technology |
|---|---|---|
| Front end | Feedback form, result pages, DOM validation | HTML5, CSS3, JavaScript, JSP + JSTL |
| Controller | `SubmitFeedbackServlet`, `ViewFeedbackServlet`, `SummaryServlet`, `ExportCsvServlet`, `LoginServlet`, `LogoutServlet` | Java Servlets |
| Security | `AdminAuthFilter` (guards all admin URLs), `PasswordHasher` (PBKDF2), `AdminDAO` | Servlet Filter, JDK crypto |
| Model | `Feedback` (fields, server-side validation, average rating) | Core Java / OOP |
| Data access | `FeedbackDAO`, `AdminDAO`, `DBConnection` (PreparedStatement only) | JDBC |
| Database | `students`, `feedback`, `admins` tables | MySQL |
| Server | Runs the WAR | Apache Tomcat 9 |

## URLs

| Method | URL | Purpose |
|---|---|---|
| GET | `/index.jsp` | Feedback form |
| POST | `/submitFeedback` | Validate, save, show confirmation or error |
| GET / POST | `/login` | Admin login form / check password |
| POST | `/logout` | End the admin session |
| GET | `/viewFeedback` | **Admin only.** All feedback (`?sort=date\|course\|rating`) |
| GET | `/summary` | **Admin only.** Average rating per course |
| GET | `/exportCsv` | **Admin only.** Download all feedback as a CSV file |

Public URLs: `/index.jsp`, `/submitFeedback`, `/login`. Everything else redirects to the login page.

## Project layout

```
StudentFeedbackSystem/
├── pom.xml
├── sql/schema.sql                      database + tables + sample rows
└── src/main
    ├── java/com/ucen/feedback/
    │   ├── model/Feedback.java
    │   ├── dao/{FeedbackDAO,AdminDAO}.java
    │   ├── util/{DBConnection,PasswordHasher}.java
    │   ├── filter/AdminAuthFilter.java
    │   └── servlet/{SubmitFeedback,ViewFeedback,Summary,ExportCsv,Login,Logout}Servlet.java
    └── webapp/
        ├── index.jsp                    public feedback form (edit course/faculty lists at the top)
        ├── css/style.css   js/validate.js
        └── WEB-INF/
            ├── web.xml
            └── views/                   not reachable by URL, only through servlets
                ├── login.jsp  success.jsp  viewFeedback.jsp  summary.jsp
                └── fragments/{header-public,header-admin,footer}.jspf
```

## Setup and run (Appendix B checklist)

1. Install **JDK 11+**, **Apache Tomcat 9.x** (not 10+, the code uses `javax.servlet`), **MySQL 8**, and **Maven**; set `JAVA_HOME`.
2. Create the database: `mysql -u root -p < sql/schema.sql`
3. **Create the admin account** (there is no default password). After step 4 below has built the project, run
   `java -cp target/classes com.ucen.feedback.util.PasswordHasher admin YourPassword@123`
   and run the INSERT statement it prints in MySQL Workbench. Use the same command to reset a password.
   (Password: at least 8 characters.)
4. Set the database login in `util/DBConnection.java`, or set the environment variables
   `DB_URL`, `DB_USER`, `DB_PASSWORD` (defaults: `root` / `root` on `localhost:3306/feedback_db`).
5. Build: `mvn clean package` -> `target/StudentFeedbackSystem.war`
   (the MySQL connector and JSTL are bundled into `WEB-INF/lib` automatically).
6. Copy the WAR into Tomcat's `webapps/` folder and start Tomcat.
7. Open <http://localhost:8080/StudentFeedbackSystem/> and submit a test entry.
8. Check `SELECT * FROM feedback;` in MySQL and log in at `/login` to open the **View Feedback** and **Summary** pages.
9. Commit and push to GitHub.

**Eclipse:** File > Import > Existing Maven Projects, then Run on Server (Tomcat 9).
**VS Code:** Maven for Java + Community Server Connectors extensions.

## Validation rules (client and server)

- Name, roll number, email, course, faculty required; email format checked
- Roll number: 3-20 letters/digits
- Each of the four ratings must be 1-5 (0 and 6 rejected)
- Comments optional, max 1000 characters
- One submission per student per course + faculty (repeat is refused)

## Changing the course and faculty lists

Open `src/main/webapp/index.jsp`. At the top, edit the two comma-separated lists `courseList` and `facultyList`.

## Security notes

- **Admin-only access:** `AdminAuthFilter` blocks `/viewFeedback`, `/summary` and `/exportCsv` for anyone not logged in
  (they are redirected to `/login` and no data is read). The pages themselves sit in `WEB-INF/views`, so they cannot be opened by typing their file name.
- Passwords are stored as salted PBKDF2-HMAC-SHA256 hashes, never in plain text.
- 5 wrong logins lock that user + IP for 15 minutes. Sessions expire after 30 minutes, use an HttpOnly cookie,
  and are renewed at login. Admin pages are sent with `no-store`, so Back after logout shows nothing.
- All SQL uses `PreparedStatement`, so injection strings are stored as plain text.
- All output in JSPs goes through `<c:out>`, so HTML in comments is escaped.
- CSV export neutralises cells starting with `=`, `+`, `-` or `@` so Excel does not run them as formulas.
- Login is not encrypted unless Tomcat is served over HTTPS. Fine on `localhost`; use HTTPS if it is ever put on a network.

## Test cases from the report (all supported)

TC-1 form loads - TC-2 valid submit - TC-3 empty name - TC-4 rating 0/6 - TC-5 bad email - TC-6 special characters -
TC-7 row in DB - TC-8 view page - TC-9 summary page - TC-10 MySQL stopped gives a friendly error page - TC-11 SQL injection string - TC-12 mobile layout at 360 px.

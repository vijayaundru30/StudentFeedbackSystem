# Deploying for free (Docker on Render + free cloud MySQL)

Needs: a GitHub account. The app is built from the `Dockerfile` in this folder.

## 1. Database (TiDB Cloud Starter, free, MySQL-compatible)
Aiven's free MySQL plan has been retired, so use TiDB Cloud Starter.
1. Create a Starter instance, click **Connect**, and note host, port (4000), user and password.
2. In the SQL editor run `CREATE DATABASE feedback_db;`, then `USE feedback_db;`, then the contents of `sql/schema-cloud.sql`.
3. Create the admin account. On your PC (JDK installed), from this folder:
   ```
   javac -d out src/main/java/com/ucen/feedback/util/PasswordHasher.java
   java -cp out com.ucen.feedback.util.PasswordHasher admin YourStrongPassword@123
   ```
   Copy the printed INSERT, **replace `feedback_db.` with your database name**, and run it.

## 2. Push to GitHub
```
git init && git add . && git commit -m "Student Feedback System"
git branch -M main && git remote add origin https://github.com/<you>/StudentFeedbackSystem.git && git push -u origin main
```

## 3. Web service (Render free tier)
1. render.com -> New -> Web Service -> connect the GitHub repo. Runtime: **Docker** (auto-detected). Plan: Free.
2. Environment variables:
   - `DB_URL`  = `jdbc:mysql://HOST:4000/feedback_db?sslMode=VERIFY_IDENTITY&serverTimezone=UTC`
   - `DB_USER`, `DB_PASSWORD`
3. Deploy. First build takes a few minutes. Your site: `https://<name>.onrender.com/`, admin login at `/login`.

Free-tier notes: Render free services sleep after ~15 min idle (first request takes ~30-60 s to wake).

## Test locally first (needs Docker)
`docker compose up --build`  ->  http://localhost:8080/  (create admin with step 3 above, database `feedback_db`).

## Before sharing the link
- Never commit real DB passwords; use the env vars above (the defaults in `DBConnection.java` are for local use only).
- Behind the host's proxy, all users share one IP, so the login lockout (5 tries / user + IP) behaves per username only.
- The host provides HTTPS, so the admin login is encrypted.

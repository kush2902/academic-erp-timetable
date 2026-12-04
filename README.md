# Academic ERP Timetable

A student timetable application with a PostgreSQL database, a Spring Boot REST API, and a React frontend. Users sign in with Google. Students can view their own timetable; administrators can search timetables by roll number.

## Requirements

- PostgreSQL with `psql`
- Java 21 and Maven
- Node.js compatible with Vite 8 (Node.js 20.19+ or 22.12+)
- A Google OAuth web client ID configured for the frontend origin `http://localhost:5173`

The backend verifies Google ID tokens using Google's public keys, so it also needs network access to Google.

## Database setup

The following commands create a **fresh development database** and load demo data. The create script drops and recreates the timetable tables; do not run it against a database whose data you need to keep.

From the repository root:

```sh
createdb erp
psql -X -d erp -v ON_ERROR_STOP=1 -f database/create_timetable.sql
psql -X -d erp -v ON_ERROR_STOP=1 -f database/alter_timetable.sql
psql -X -d erp -v ON_ERROR_STOP=1 \
  -v admin_email='admin@example.com' \
  -v student_email='student@example.com' \
  -f database/insert_timetable.sql
```

Use two different email addresses that you can sign in to with Google. The admin email is granted the `ADMIN` role; the student email is granted the `USER` role. The demo data creates students `MT2026049` (enrolled in sample courses) and `MT2026999` (no courses selected). Replace the example addresses with your own before seeding if you want to use Google sign-in.

To inspect the sample timetable, run:

```sh
psql -X -d erp -v ON_ERROR_STOP=1 -f database/verify_timetable.sql
```

That verification query is read-only and currently targets roll number `MT2026049`.

## Configure and run the backend

Set the environment variables in the terminal where you will run the backend. `DB_USER` defaults to `postgres`; set `DB_PASSWORD` to the password for your PostgreSQL user. Use the same Google client ID configured for the frontend. `JWT_SECRET` must be at least 32 characters; use a long, random value and do not commit it.

```sh
export DB_USER=postgres
export DB_PASSWORD='your-postgres-password'
export GOOGLE_CLIENT_ID='your-client-id.apps.googleusercontent.com'
export JWT_SECRET='replace-with-a-long-random-secret-of-at-least-32-characters'
cd backend
mvn spring-boot:run
```

The API starts at `http://localhost:8080`. Hibernate validates the database schema on startup; the SQL scripts, not Hibernate, create and modify tables.

## Configure and run the frontend

In another terminal, from the repository root:

```sh
cd frontend
cp .env.example .env.local
```

Edit `frontend/.env.local` and set `VITE_GOOGLE_CLIENT_ID` to the same Google client ID used by the backend. `VITE_API_URL` defaults to `http://localhost:8080`. Then run:

```sh
npm ci
npm run dev
```

Open the Vite URL shown in the terminal (normally `http://localhost:5173`). The backend currently allows browser requests from `http://localhost:5173`; update its CORS configuration if you use a different frontend origin.

## API routes and access

- `POST /auth/google` — exchange a Google ID token for an application token.
- `GET /api/students/me/timetable` — `USER` role; returns the signed-in student's timetable.
- `GET /api/students/{rollNumber}/timetable` — `ADMIN` role; returns the requested student's timetable.

The API rejects missing or invalid authentication, and validates roll-number format. A student with no selected courses receives empty `courses` and `slots` arrays. Missing room or faculty details are represented as `"To be announced"`, and overlapping scheduled classes are flagged.

## Checks

Run the backend build and tests:

```sh
cd backend
mvn test
mvn package
```

Run the frontend production build:

```sh
cd frontend
npm ci
npm run build
```

The project currently has no automated backend test sources. The frontend package currently provides a production build command but no automated test command.

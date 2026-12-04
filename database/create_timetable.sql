-- create_timetable.sql : tables, columns, primary keys, NOT NULL and CHECK rules
-- WARNING: running this again deletes these tables and all their data.

DROP TABLE IF EXISTS specialisation_course, course_faculty, course_schedule, enrollment,
    student, specialisation, course, employee, domain, app_user CASCADE;

CREATE TABLE app_user (
    id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    email       VARCHAR(254) NOT NULL CHECK (email = lower(email)),
    google_sub  VARCHAR(255),
    role        VARCHAR(10)  NOT NULL CHECK (role IN ('ADMIN', 'USER'))
);

CREATE TABLE domain (
    id       BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    program  VARCHAR(50) NOT NULL,
    batch    INTEGER     NOT NULL CHECK (batch BETWEEN 2000 AND 2100)
);

CREATE TABLE student (
    id           BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    roll_number  VARCHAR(10) NOT NULL CHECK (roll_number ~ '^[A-Z]{2,3}[0-9]{7}$'),
    first_name   VARCHAR(50) NOT NULL,
    last_name    VARCHAR(50),
    user_id      BIGINT      NOT NULL,
    domain_id    BIGINT      NOT NULL
);

CREATE TABLE employee (
    id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    first_name  VARCHAR(50)  NOT NULL,
    last_name   VARCHAR(50),
    email       VARCHAR(254) NOT NULL,
    title       VARCHAR(50)
);

CREATE TABLE course (
    id           BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    course_code  VARCHAR(10)  NOT NULL,
    name         VARCHAR(100) NOT NULL,
    description  VARCHAR(500),
    credits      INTEGER      NOT NULL CHECK (credits > 0),
    year         INTEGER      NOT NULL CHECK (year BETWEEN 2000 AND 2100),
    term         VARCHAR(20)  NOT NULL
);

CREATE TABLE specialisation (
    id           BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    code         VARCHAR(10)  NOT NULL,
    name         VARCHAR(100) NOT NULL,
    description  VARCHAR(500)
);

CREATE TABLE enrollment (
    id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    student_id  BIGINT NOT NULL,
    course_id   BIGINT NOT NULL
);

CREATE TABLE course_schedule (
    id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    course_id   BIGINT      NOT NULL,
    day         VARCHAR(9)  NOT NULL CHECK (day IN
        ('MONDAY','TUESDAY','WEDNESDAY','THURSDAY','FRIDAY','SATURDAY','SUNDAY')),
    start_time  TIME        NOT NULL,
    end_time    TIME        NOT NULL,
    room        VARCHAR(20),
    building    VARCHAR(50),
    CHECK (end_time > start_time)
);

CREATE TABLE course_faculty (
    course_id    BIGINT NOT NULL,
    employee_id  BIGINT NOT NULL,
    PRIMARY KEY (course_id, employee_id)
);

CREATE TABLE specialisation_course (
    specialisation_id  BIGINT NOT NULL,
    course_id          BIGINT NOT NULL,
    PRIMARY KEY (specialisation_id, course_id)
);

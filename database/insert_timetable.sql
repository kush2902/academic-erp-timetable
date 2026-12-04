-- insert_timetable.sql : demo data
-- Run with:  -v admin_email=you@gmail.com -v student_email=other@gmail.com
-- Faculty, courses and the second student are made-up sample data.
BEGIN;

INSERT INTO app_user (email, role) VALUES
    (lower(:'admin_email'),   'ADMIN'),
    (lower(:'student_email'), 'USER'),
    ('nocourses@example.com', 'USER');

INSERT INTO domain (program, batch) VALUES ('MTech CSE', 2026);

INSERT INTO student (roll_number, first_name, last_name, user_id, domain_id)
SELECT v.roll, v.first_name, v.last_name, u.id, d.id
FROM (VALUES
        ('MT2026049', 'Demo',  'Student', lower(:'student_email')),
        ('MT2026999', 'Empty', 'Student', 'nocourses@example.com')
     ) AS v(roll, first_name, last_name, email)
JOIN app_user u ON u.email = v.email
JOIN domain d   ON d.program = 'MTech CSE' AND d.batch = 2026;

INSERT INTO employee (first_name, last_name, email, title) VALUES
    ('Anita', 'Rao',    'anita.rao@example.com',    'Professor'),
    ('Vikram', 'Shah',  'vikram.shah@example.com',  'Associate Professor'),
    ('Meera', 'Iyer',   'meera.iyer@example.com',   'Assistant Professor');

INSERT INTO course (course_code, name, credits, year, term) VALUES
    ('CS501', 'Enterprise Software Design', 4, 2026, 'TERM1'),
    ('CS502', 'Operating Systems',          4, 2026, 'TERM1'),
    ('CS503', 'Machine Learning',           4, 2026, 'TERM1'),
    ('CS504', 'Algorithms',                 4, 2026, 'TERM1'),
    ('CS505', 'Research Seminar',           2, 2026, 'TERM1'),
    ('CS506', 'Computer Networks',          4, 2026, 'TERM1');

INSERT INTO specialisation (code, name) VALUES
    ('TS', 'Theory and Systems'),
    ('DS', 'Data Science');

INSERT INTO specialisation_course (specialisation_id, course_id)
SELECT s.id, c.id
FROM (VALUES ('TS','CS501'), ('TS','CS502'), ('TS','CS504'), ('TS','CS506'),
             ('DS','CS503'), ('DS','CS504')) AS v(spec, code)
JOIN specialisation s ON s.code = v.spec
JOIN course c         ON c.course_code = v.code;

-- CS505 deliberately has no faculty
INSERT INTO course_faculty (course_id, employee_id)
SELECT c.id, e.id
FROM (VALUES ('CS501','anita.rao@example.com'),
             ('CS502','vikram.shah@example.com'),
             ('CS503','meera.iyer@example.com'),
             ('CS504','anita.rao@example.com'),
             ('CS506','vikram.shah@example.com')) AS v(code, email)
JOIN course c   ON c.course_code = v.code
JOIN employee e ON e.email = v.email;

-- CS503 and CS504 clash on Monday; CS504 Thursday has no room; CS505 has no schedule
INSERT INTO course_schedule (course_id, day, start_time, end_time, room, building)
SELECT c.id, v.day, v.s::time, v.e::time, v.room, v.building
FROM (VALUES
    ('CS501','TUESDAY',  '09:30','11:00','R101','Academic Block'),
    ('CS501','THURSDAY', '09:30','11:00','R101','Academic Block'),
    ('CS502','WEDNESDAY','11:15','12:45','R102','Academic Block'),
    ('CS502','FRIDAY',   '11:15','12:45','R102','Academic Block'),
    ('CS503','MONDAY',   '14:00','15:30','R201','Academic Block'),
    ('CS504','MONDAY',   '15:00','16:30','R202','Academic Block'),
    ('CS504','THURSDAY', '14:00','15:30', NULL,  NULL),
    ('CS506','FRIDAY',   '14:00','15:30','R103','Academic Block')
) AS v(code, day, s, e, room, building)
JOIN course c ON c.course_code = v.code;

-- MT2026049 selects five courses; MT2026999 selects none
INSERT INTO enrollment (student_id, course_id)
SELECT s.id, c.id
FROM student s
JOIN course c ON c.course_code IN ('CS501','CS502','CS503','CS504','CS505')
WHERE s.roll_number = 'MT2026049';

COMMIT;

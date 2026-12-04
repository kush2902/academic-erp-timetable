-- alter_timetable.sql : unique rules, foreign keys and indexes
BEGIN;

-- Unique constraints
ALTER TABLE app_user       ADD CONSTRAINT uq_app_user_email       UNIQUE (email);
ALTER TABLE app_user       ADD CONSTRAINT uq_app_user_google_sub  UNIQUE (google_sub);
ALTER TABLE domain         ADD CONSTRAINT uq_domain_program_batch UNIQUE (program, batch);
ALTER TABLE student        ADD CONSTRAINT uq_student_roll_number  UNIQUE (roll_number);
ALTER TABLE student        ADD CONSTRAINT uq_student_user         UNIQUE (user_id);
ALTER TABLE employee       ADD CONSTRAINT uq_employee_email       UNIQUE (email);
ALTER TABLE course         ADD CONSTRAINT uq_course_code          UNIQUE (course_code);
ALTER TABLE specialisation ADD CONSTRAINT uq_specialisation_code  UNIQUE (code);
ALTER TABLE enrollment     ADD CONSTRAINT uq_enrollment           UNIQUE (student_id, course_id);

-- Foreign keys
ALTER TABLE student ADD CONSTRAINT fk_student_user
    FOREIGN KEY (user_id) REFERENCES app_user (id);
ALTER TABLE student ADD CONSTRAINT fk_student_domain
    FOREIGN KEY (domain_id) REFERENCES domain (id);
ALTER TABLE enrollment ADD CONSTRAINT fk_enrollment_student
    FOREIGN KEY (student_id) REFERENCES student (id) ON DELETE CASCADE;
ALTER TABLE enrollment ADD CONSTRAINT fk_enrollment_course
    FOREIGN KEY (course_id) REFERENCES course (id);
ALTER TABLE course_schedule ADD CONSTRAINT fk_schedule_course
    FOREIGN KEY (course_id) REFERENCES course (id) ON DELETE CASCADE;
ALTER TABLE course_faculty ADD CONSTRAINT fk_cf_course
    FOREIGN KEY (course_id) REFERENCES course (id) ON DELETE CASCADE;
ALTER TABLE course_faculty ADD CONSTRAINT fk_cf_employee
    FOREIGN KEY (employee_id) REFERENCES employee (id) ON DELETE CASCADE;
ALTER TABLE specialisation_course ADD CONSTRAINT fk_sc_specialisation
    FOREIGN KEY (specialisation_id) REFERENCES specialisation (id) ON DELETE CASCADE;
ALTER TABLE specialisation_course ADD CONSTRAINT fk_sc_course
    FOREIGN KEY (course_id) REFERENCES course (id) ON DELETE CASCADE;

-- Indexes for lookups made while building a timetable
CREATE INDEX idx_schedule_course ON course_schedule (course_id);
CREATE INDEX idx_sc_course       ON specialisation_course (course_id);

COMMIT;

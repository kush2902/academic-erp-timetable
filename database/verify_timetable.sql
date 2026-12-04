-- verify_timetable.sql : read-only checks
SELECT c.course_code, cs.day, cs.start_time, cs.end_time, cs.room,
       e.first_name || ' ' || e.last_name AS faculty,
       string_agg(sp.code, ', ' ORDER BY sp.code) AS specialisations
FROM student s
JOIN enrollment en                 ON en.student_id = s.id
JOIN course c                      ON c.id = en.course_id
LEFT JOIN course_schedule cs       ON cs.course_id = c.id
LEFT JOIN course_faculty cf        ON cf.course_id = c.id
LEFT JOIN employee e               ON e.id = cf.employee_id
LEFT JOIN specialisation_course sc ON sc.course_id = c.id
LEFT JOIN specialisation sp        ON sp.id = sc.specialisation_id
WHERE s.roll_number = 'MT2026049'
GROUP BY c.course_code, cs.id, cs.day, cs.start_time, cs.end_time, cs.room, e.id
ORDER BY array_position(ARRAY['MONDAY','TUESDAY','WEDNESDAY','THURSDAY','FRIDAY','SATURDAY','SUNDAY']::varchar[], cs.day),
         cs.start_time;

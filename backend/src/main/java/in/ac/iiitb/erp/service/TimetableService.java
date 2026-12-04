package in.ac.iiitb.erp.service;

import in.ac.iiitb.erp.dto.*;
import in.ac.iiitb.erp.entity.*;
import in.ac.iiitb.erp.exception.NotFoundException;
import in.ac.iiitb.erp.repository.*;
import java.util.*;
import java.util.stream.Stream;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TimetableService {
    private static final String TBA = "To be announced";

    private final StudentRepository students;
    private final EnrollmentRepository enrollments;

    public TimetableService(StudentRepository students, EnrollmentRepository enrollments) {
        this.students = students;
        this.enrollments = enrollments;
    }

    @Transactional(readOnly = true)
    public TimetableResponse forRollNumber(String rollNumber) {
        Student student = students.findByRollNumber(rollNumber)
                .orElseThrow(() -> new NotFoundException("Student not found: " + rollNumber));
        return build(student);
    }

    @Transactional(readOnly = true)
    public TimetableResponse forEmail(String email) {
        Student student = students.findByUserEmail(email)
                .orElseThrow(() -> new NotFoundException("No student record for this account"));
        return build(student);
    }

    private TimetableResponse build(Student student) {
        List<Course> courses = enrollments.findByStudentId(student.getId()).stream()
                .map(Enrollment::getCourse)
                .sorted(Comparator.comparing(Course::getCourseCode))
                .toList();

        List<CourseSchedule> schedules = courses.stream()
                .flatMap(c -> c.getSchedules().stream())
                .sorted(Comparator.comparing(CourseSchedule::getDay)
                        .thenComparing(CourseSchedule::getStartTime))
                .toList();

        String name = Stream.of(student.getFirstName(), student.getLastName())
                .filter(Objects::nonNull)
                .reduce((a, b) -> a + " " + b)
                .orElse("");
        String domain = student.getDomain().getProgram() + " " + student.getDomain().getBatch();

        return new TimetableResponse(student.getRollNumber(), name, domain,
                courses.stream().map(this::toDetail).toList(),
                schedules.stream().map(s -> toSlot(s, schedules)).toList());
    }

    private CourseDetail toDetail(Course c) {
        List<String> faculty = c.getFaculty().stream()
                .map(e -> e.getLastName() == null
                        ? e.getFirstName() : e.getFirstName() + " " + e.getLastName())
                .sorted().toList();
        List<String> specialisations = c.getSpecialisations().stream()
                .map(Specialisation::getName)
                .sorted().toList();
        return new CourseDetail(c.getCourseCode(), c.getName(), c.getCredits(),
                orTba(faculty), orTba(specialisations));
    }

    private ClassSlot toSlot(CourseSchedule s, List<CourseSchedule> all) {
        boolean clash = all.stream().anyMatch(other -> other != s && overlaps(s, other));
        return new ClassSlot(s.getCourse().getCourseCode(), s.getCourse().getName(),
                s.getDay(), s.getStartTime(), s.getEndTime(),
                Objects.requireNonNullElse(s.getRoom(), TBA),
                Objects.requireNonNullElse(s.getBuilding(), TBA),
                clash);
    }

    // Two classes clash if they are on the same day and each starts before the other ends
    private boolean overlaps(CourseSchedule a, CourseSchedule b) {
        return a.getDay() == b.getDay()
                && a.getStartTime().isBefore(b.getEndTime())
                && b.getStartTime().isBefore(a.getEndTime());
    }

    private List<String> orTba(List<String> values) {
        return values.isEmpty() ? List.of(TBA) : values;
    }
}

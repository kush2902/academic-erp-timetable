package in.ac.iiitb.erp.entity;

import jakarta.persistence.*;
import java.util.HashSet;
import java.util.Set;

@Entity
public class Course {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "course_code")
    private String courseCode;
    private String name;
    private String description;
    private int credits;
    private int year;
    private String term;

    @OneToMany(mappedBy = "course")
    private Set<CourseSchedule> schedules = new HashSet<>();

    @ManyToMany
    @JoinTable(name = "course_faculty",
            joinColumns = @JoinColumn(name = "course_id"),
            inverseJoinColumns = @JoinColumn(name = "employee_id"))
    private Set<Employee> faculty = new HashSet<>();

    @ManyToMany
    @JoinTable(name = "specialisation_course",
            joinColumns = @JoinColumn(name = "course_id"),
            inverseJoinColumns = @JoinColumn(name = "specialisation_id"))
    private Set<Specialisation> specialisations = new HashSet<>();

    protected Course() {}

    public String getCourseCode() { return courseCode; }
    public String getName() { return name; }
    public int getCredits() { return credits; }
    public Set<CourseSchedule> getSchedules() { return schedules; }
    public Set<Employee> getFaculty() { return faculty; }
    public Set<Specialisation> getSpecialisations() { return specialisations; }
}

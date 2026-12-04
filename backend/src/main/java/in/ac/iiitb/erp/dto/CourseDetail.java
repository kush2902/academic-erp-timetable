package in.ac.iiitb.erp.dto;

import java.util.List;

public record CourseDetail(
        String courseCode,
        String name,
        int credits,
        List<String> faculty,
        List<String> specialisations) {}

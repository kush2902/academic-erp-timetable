package in.ac.iiitb.erp.dto;

import java.util.List;

public record TimetableResponse(
        String rollNumber,
        String studentName,
        String domain,
        List<CourseDetail> courses,
        List<ClassSlot> slots) {}

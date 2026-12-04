package in.ac.iiitb.erp.controller;

import in.ac.iiitb.erp.dto.TimetableResponse;
import in.ac.iiitb.erp.service.TimetableService;
import jakarta.validation.constraints.Pattern;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/students")
public class TimetableController {
    private final TimetableService service;

    public TimetableController(TimetableService service) {
        this.service = service;
    }

    // Open to everyone until Step 4, where it becomes Admin only
    @GetMapping("/{rollNumber}/timetable")
    public TimetableResponse timetable(
            @PathVariable
            @Pattern(regexp = "^[A-Z]{2,3}[0-9]{7}$",
                     message = "Invalid roll number. Example: MT2026049")
            String rollNumber) {
        return service.forRollNumber(rollNumber);
    }
}

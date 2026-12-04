package in.ac.iiitb.erp.controller;

import in.ac.iiitb.erp.dto.TimetableResponse;
import in.ac.iiitb.erp.service.TimetableService;
import jakarta.validation.constraints.Pattern;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/students")
public class TimetableController {
    private final TimetableService service;

    public TimetableController(TimetableService service) {
        this.service = service;
    }

    // Normal User: the email comes from the verified token, never from the request
    @GetMapping("/me/timetable")
    public TimetableResponse myTimetable(@AuthenticationPrincipal Jwt jwt) {
        return service.forEmail(jwt.getSubject());
    }

    // Admin only (see SecurityConfig)
    @GetMapping("/{rollNumber}/timetable")
    public TimetableResponse timetable(
            @PathVariable
            @Pattern(regexp = "^[A-Z]{2,3}[0-9]{7}$",
                     message = "Invalid roll number. Example: MT2026049")
            String rollNumber) {
        return service.forRollNumber(rollNumber);
    }
}

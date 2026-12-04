package in.ac.iiitb.erp.controller;

import in.ac.iiitb.erp.dto.LoginRequest;
import in.ac.iiitb.erp.dto.LoginResponse;
import in.ac.iiitb.erp.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {
    private final AuthService service;

    public AuthController(AuthService service) {
        this.service = service;
    }

    @PostMapping("/google")
    public LoginResponse google(@Valid @RequestBody LoginRequest request) {
        return service.login(request.idToken());
    }
}

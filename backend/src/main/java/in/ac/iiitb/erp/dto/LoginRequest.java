package in.ac.iiitb.erp.dto;

import jakarta.validation.constraints.NotBlank;

public record LoginRequest(@NotBlank String idToken) {}

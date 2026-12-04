package in.ac.iiitb.erp.service;

import in.ac.iiitb.erp.dto.LoginResponse;
import in.ac.iiitb.erp.entity.AppUser;
import in.ac.iiitb.erp.exception.ForbiddenException;
import in.ac.iiitb.erp.repository.AppUserRepository;
import in.ac.iiitb.erp.security.GoogleTokenVerifier;
import java.time.Duration;
import java.time.Instant;
import java.util.Locale;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {
    private final GoogleTokenVerifier google;
    private final AppUserRepository users;
    private final JwtEncoder encoder;

    public AuthService(GoogleTokenVerifier google, AppUserRepository users, JwtEncoder encoder) {
        this.google = google;
        this.users = users;
        this.encoder = encoder;
    }

    @Transactional
    public LoginResponse login(String idToken) {
        Jwt googleToken = google.verify(idToken);
        String email = googleToken.getClaimAsString("email");
        if (email == null || !Boolean.TRUE.equals(googleToken.getClaimAsBoolean("email_verified"))) {
            throw new ForbiddenException("Google email is not verified");
        }

        // Only pre-registered emails may log in
        AppUser user = users.findByEmail(email.toLowerCase(Locale.ROOT))
                .orElseThrow(() -> new ForbiddenException("This account is not authorised"));

        // Remember Google's stable user id on first login, and require it afterwards
        if (user.getGoogleSub() == null) {
            user.linkGoogle(googleToken.getSubject());
        } else if (!user.getGoogleSub().equals(googleToken.getSubject())) {
            throw new ForbiddenException("This account is not authorised");
        }

        Instant now = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .subject(user.getEmail())
                .claim("role", user.getRole().name())
                .issuedAt(now)
                .expiresAt(now.plus(Duration.ofHours(1)))
                .build();
        String token = encoder.encode(JwtEncoderParameters.from(
                JwsHeader.with(MacAlgorithm.HS256).build(), claims)).getTokenValue();

        return new LoginResponse(token, user.getEmail(), user.getRole().name());
    }
}

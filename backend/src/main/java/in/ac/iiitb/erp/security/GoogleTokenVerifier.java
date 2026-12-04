package in.ac.iiitb.erp.security;

import in.ac.iiitb.erp.exception.UnauthorizedException;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Component;

// Checks the four things from class: signature, iss, aud and exp
@Component
public class GoogleTokenVerifier {
    private final NimbusJwtDecoder decoder;

    public GoogleTokenVerifier(@Value("${app.google.client-id}") String clientId) {
        decoder = NimbusJwtDecoder.withJwkSetUri("https://www.googleapis.com/oauth2/v3/certs").build();
        decoder.setJwtValidator(new DelegatingOAuth2TokenValidator<>(
                new JwtTimestampValidator(),
                new JwtClaimValidator<Object>("iss", iss -> iss != null
                        && List.of("https://accounts.google.com", "accounts.google.com")
                                .contains(iss.toString())),
                new JwtClaimValidator<List<String>>("aud",
                        aud -> aud != null && aud.contains(clientId)),
                new JwtClaimValidator<Object>("exp", exp -> exp != null)));
    }

    public Jwt verify(String idToken) {
        try {
            return decoder.decode(idToken);
        } catch (BadJwtException e) {
            throw new UnauthorizedException("Invalid or expired Google token");
        }
    }
}

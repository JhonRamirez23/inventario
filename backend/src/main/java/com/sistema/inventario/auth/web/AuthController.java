package com.sistema.inventario.auth.web;

import com.sistema.inventario.auth.dto.LoginRequest;
import com.sistema.inventario.auth.dto.TokenResponse;
import com.sistema.inventario.auth.service.AuthenticationService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import java.time.Duration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private static final String REFRESH_COOKIE = "refresh_token";
    private final AuthenticationService authenticationService;
    private final boolean secureCookie;

    public AuthController(AuthenticationService authenticationService,
                          @Value("${app.security.refresh-cookie-secure:false}") boolean secureCookie) {
        this.authenticationService = authenticationService;
        this.secureCookie = secureCookie;
    }

    @PostMapping("/login")
    ResponseEntity<TokenResponse> login(@Valid @RequestBody LoginRequest request, HttpServletResponse response) {
        AuthenticationService.LoginTokens tokens = authenticationService.login(request.username(), request.password());
        addRefreshCookie(response, tokens.refreshToken(), Duration.ofDays(7));
        return ResponseEntity.ok(tokens.response());
    }

    @PostMapping("/refresh")
    ResponseEntity<TokenResponse> refresh(@CookieValue(value = REFRESH_COOKIE, required = false) String refreshToken,
                                          HttpServletResponse response) {
        AuthenticationService.LoginTokens tokens = authenticationService.refresh(refreshToken);
        addRefreshCookie(response, tokens.refreshToken(), Duration.ofDays(7));
        return ResponseEntity.ok(tokens.response());
    }

    @PostMapping("/logout")
    ResponseEntity<Void> logout(@CookieValue(value = REFRESH_COOKIE, required = false) String refreshToken,
                                HttpServletResponse response) {
        authenticationService.logout(refreshToken);
        addRefreshCookie(response, "", Duration.ZERO);
        return ResponseEntity.noContent().build();
    }

    private void addRefreshCookie(HttpServletResponse response, String value, Duration maxAge) {
        ResponseCookie cookie = ResponseCookie.from(REFRESH_COOKIE, value)
                .httpOnly(true)
                .secure(secureCookie)
                .sameSite("Strict")
                .path("/api/auth")
                .maxAge(maxAge)
                .build();
        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
    }
}

package com.sistema.inventario.auth.service;

import com.sistema.inventario.auth.domain.RefreshToken;
import com.sistema.inventario.auth.domain.User;
import com.sistema.inventario.auth.dto.TokenResponse;
import com.sistema.inventario.auth.repository.RefreshTokenRepository;
import com.sistema.inventario.auth.repository.UserRepository;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.HexFormat;
import java.util.List;
import java.util.UUID;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthenticationService {
    public static final long ACCESS_TOKEN_SECONDS = 900;
    private static final long REFRESH_TOKEN_DAYS = 7;

    private final AuthenticationManager authenticationManager;
    private final JwtEncoder jwtEncoder;
    private final RefreshTokenRepository refreshTokenRepository;
    private final UserRepository userRepository;
    private final SecureRandom secureRandom = new SecureRandom();
    private final Clock clock;

    public AuthenticationService(AuthenticationManager authenticationManager,
                                 JwtEncoder jwtEncoder,
                                 RefreshTokenRepository refreshTokenRepository,
                                 UserRepository userRepository,
                                 Clock clock) {
        this.authenticationManager = authenticationManager;
        this.jwtEncoder = jwtEncoder;
        this.refreshTokenRepository = refreshTokenRepository;
        this.userRepository = userRepository;
        this.clock = clock;
    }

    @Transactional
    public LoginTokens login(String username, String password) {
        Authentication authentication = authenticationManager.authenticate(
                UsernamePasswordAuthenticationToken.unauthenticated(username, password));
        User user = userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new AuthException("Usuario no encontrado"));
        return issueTokens(user, UUID.randomUUID());
    }

    @Transactional(noRollbackFor = AuthException.class)
    public LoginTokens refresh(String rawRefreshToken) {
        if (rawRefreshToken == null || rawRefreshToken.isBlank()) {
            throw new AuthException("Refresh token inválido");
        }
        RefreshToken current = refreshTokenRepository.findByTokenHash(hash(rawRefreshToken))
                .orElseThrow(() -> new AuthException("Refresh token inválido"));
        Instant now = clock.instant();
        if (current.isRevoked() || current.isExpired(now) || !current.getUser().isActive()) {
            revokeUserTokens(current.getUser().getId(), now);
            throw new AuthException("Refresh token inválido");
        }
        current.revoke(now);
        return issueTokens(current.getUser(), current.getFamilyId());
    }

    @Transactional
    public void logout(String rawRefreshToken) {
        if (rawRefreshToken == null || rawRefreshToken.isBlank()) {
            return;
        }
        refreshTokenRepository.findByTokenHash(hash(rawRefreshToken)).ifPresent(token ->
                revokeFamily(token.getFamilyId(), clock.instant()));
    }

    private LoginTokens issueTokens(User user, UUID familyId) {
        Instant now = clock.instant();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .subject(user.getUsername())
                .issuedAt(now)
                .expiresAt(now.plusSeconds(ACCESS_TOKEN_SECONDS))
                .claim("roles", List.of(user.getRole().name()))
                .build();
        String accessToken = jwtEncoder.encode(JwtEncoderParameters.from(
                JwsHeader.with(MacAlgorithm.HS256).build(), claims)).getTokenValue();

        byte[] bytes = new byte[32];
        secureRandom.nextBytes(bytes);
        String rawRefreshToken = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        refreshTokenRepository.save(new RefreshToken(UUID.randomUUID(), user, familyId,
                hash(rawRefreshToken), now.plus(REFRESH_TOKEN_DAYS, ChronoUnit.DAYS)));
        return new LoginTokens(new TokenResponse(accessToken, "Bearer", ACCESS_TOKEN_SECONDS), rawRefreshToken);
    }

    private void revokeFamily(UUID familyId, Instant now) {
        var familyTokens = refreshTokenRepository.findAllByFamilyId(familyId);
        familyTokens.forEach(token -> token.revoke(now));
        refreshTokenRepository.saveAll(familyTokens);
    }

    private void revokeUserTokens(UUID userId, Instant now) {
        var activeTokens = refreshTokenRepository.findAllByUserIdAndRevokedAtIsNull(userId);
        activeTokens.forEach(token -> token.revoke(now));
        refreshTokenRepository.saveAll(activeTokens);
    }

    private String hash(String value) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                    .digest(value.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 no disponible", exception);
        }
    }

    public record LoginTokens(TokenResponse response, String refreshToken) {
    }
}

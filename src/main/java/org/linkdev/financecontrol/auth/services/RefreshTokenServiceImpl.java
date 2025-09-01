package org.linkdev.financecontrol.auth.services;

import org.linkdev.financecontrol.auth.authdtos.AuthenticationResponseDTO;
import org.linkdev.financecontrol.auth.security.Sha256;
import org.linkdev.financecontrol.auth.security.TokenJwtConfig;
import org.linkdev.financecontrol.domain.RefreshToken;
import org.linkdev.financecontrol.domain.User;
import org.linkdev.financecontrol.repositories.RefreshTokenRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.UUID;

@Service
@Transactional
public class RefreshTokenServiceImpl implements RefreshTokenService {

    private final RefreshTokenRepository refreshTokenRepository;
    private final JwtTokenService jwtTokenService;
    private final TokenJwtConfig tokenJwtConfig;
    private final Sha256 hashAlgorithm;

    public RefreshTokenServiceImpl(RefreshTokenRepository refreshTokenRepository,
                                   JwtTokenService jwtTokenService,
                                   TokenJwtConfig tokenJwtConfig, Sha256 hashAlgorithm) {
        this.refreshTokenRepository = refreshTokenRepository;
        this.jwtTokenService = jwtTokenService;
        this.tokenJwtConfig = tokenJwtConfig;
        this.hashAlgorithm = hashAlgorithm;
    }

    @Override
    public String createRefreshToken(User user) {
        RefreshToken refreshToken = new RefreshToken();
        String uuidToken = UUID.randomUUID().toString();

        String generatedHash;
        try {
            generatedHash = hashAlgorithm.generateHash(uuidToken);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 no está disponible en esta JVM", e);
        }

        refreshToken.setRefreshTokenHash(generatedHash);
        refreshToken.setUser(user);
        refreshToken.setExpiresAt(Instant.now().plus(tokenJwtConfig.getRefreshTokenExpirationTime()));
        refreshTokenRepository.save(refreshToken);
        return uuidToken;
    }

    @Override
    public AuthenticationResponseDTO refreshAccessToken(String refreshTokenIncoming){
        String hash;
        try {
            hash = hashAlgorithm.generateHash(refreshTokenIncoming);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 no está disponible en esta JVM", e);
        }

        RefreshToken refreshToken = refreshTokenRepository
                .findByRefreshTokenHashAndExpiresAtAfter(hash, Instant.now())
                .orElseThrow(() -> new IllegalArgumentException("Refresh token invalid or expired"));

        // Verify hash
        if (!hash.equals(refreshToken.getRefreshTokenHash())) throw new IllegalArgumentException("Refresh token invalid.");

        if (Boolean.TRUE.equals(refreshToken.getIsRevoked())) {
            throw new IllegalArgumentException("Refresh token revoked");
        }

        User user = refreshToken.getUser();

        refreshToken.setIsRevoked(true);
        refreshTokenRepository.save(refreshToken);

        String newAccessToken = jwtTokenService.generateAccessToken(String.valueOf(user.getId()));

        String newRefreshToken = createRefreshToken(user);

        return new AuthenticationResponseDTO(
                newAccessToken,
                newRefreshToken,
                "Tokens renewed successful"
        );
    }

    @Override
    public void revokeRefreshToken(String refreshTokenIncoming) {
        String hash;
        try {
            hash = hashAlgorithm.generateHash(refreshTokenIncoming);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 no está disponible en esta JVM", e);
        }

        refreshTokenRepository.findByRefreshTokenHash(hash)
                .filter(token -> !token.getIsRevoked())
                .ifPresentOrElse(
                        token -> {
                            token.setIsRevoked(true);
                            refreshTokenRepository.save(token);
                        },
                        () -> {
                            throw new IllegalArgumentException("Refresh token invalid or already revoked");
                        }
                );
    }

    @Override
    public boolean isValidRefreshToken(String refreshTokenIncoming) {
        String hash;
        try {
            hash = hashAlgorithm.generateHash(refreshTokenIncoming);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 no está disponible en esta JVM", e);
        }

        return refreshTokenRepository
                .findByRefreshTokenHashAndExpiresAtAfter(hash, Instant.now())
                .map(token -> !token.getIsRevoked())
                .orElse(false);
    }


}

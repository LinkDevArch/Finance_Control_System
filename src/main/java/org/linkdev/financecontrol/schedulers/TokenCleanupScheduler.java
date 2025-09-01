package org.linkdev.financecontrol.schedulers;

import lombok.RequiredArgsConstructor;
import org.linkdev.financecontrol.repositories.RefreshTokenRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
@RequiredArgsConstructor
public class TokenCleanupScheduler {
    private final RefreshTokenRepository refreshTokenRepository;

    @Scheduled(cron = "0 0 0 * * SUN")
    public void cleanRevokedTokens() {
        refreshTokenRepository.cleanupInvalidTokens(Instant.now());
    }
}

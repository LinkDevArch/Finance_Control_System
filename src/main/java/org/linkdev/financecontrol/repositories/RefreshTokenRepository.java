package org.linkdev.financecontrol.repositories;

import org.linkdev.financecontrol.domain.RefreshToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;

@Repository
public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {

    Optional<RefreshToken> findByRefreshTokenHashAndExpiresAtAfter(String refreshTokenHash, Instant expiresAtAfter);

    Optional<RefreshToken> findByRefreshTokenHash(String refreshTokenHash);

    @Modifying
    @Transactional
    @Query("DELETE FROM RefreshToken rt WHERE rt.isRevoked = true OR rt.expiresAt < :currentTime")
    void cleanupInvalidTokens(@Param("currentTime") Instant currentTime);
}

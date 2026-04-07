package com.thanhdd34.auth_demo.service;

import com.thanhdd34.auth_demo.repository.RefreshTokenRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Slf4j
@Component
@RequiredArgsConstructor
public class TokenCleanupTask {

    private final RefreshTokenRepository refreshTokenRepository;

    //task chay 2:00AM
    @Scheduled(cron = "0 0 2 * * *")
    @Transactional
    public void cleanUpExpiredTokens() {
        log.info(">>>[TokenCleanTask] Bắt đầu dọn dẹp Token hết hạn...");
        refreshTokenRepository.deleteAllExpiredTokens(Instant.now());
        log.info(">>>[TokenCleanUp Task] Hoàn thành.");
    }
}

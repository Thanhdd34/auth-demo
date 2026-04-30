package com.thanhdd34.auth_demo.service;

import com.thanhdd34.auth_demo.config.JwtProperties;
import com.thanhdd34.auth_demo.entity.RefreshToken;
import com.thanhdd34.auth_demo.entity.User;
import com.thanhdd34.auth_demo.repository.RefreshTokenRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class RefreshTokenService {

    private final RefreshTokenRepository refreshTokenRepository;
    private final JwtProperties jwtProperties;

    @Transactional
    public RefreshToken createRefreshToken(User user) {
        // Xóa token cũ nếu có — mỗi user chỉ có 1 refresh token
        if (refreshTokenRepository.existsByUserEntity(user)) {
            refreshTokenRepository.deleteByUserEntity(user);
            // Flush để đảm bảo delete chạy trước insert
            refreshTokenRepository.flush();
        }
        RefreshToken refreshToken = RefreshToken.builder()
                .user(user)
                .token((UUID.randomUUID().toString()))
                .expiryDate(Instant.now().plusMillis(
                        jwtProperties.getRefreshTokenExpiration())
                ).build();
        return  refreshTokenRepository.save(refreshToken);
    }

    public Optional<RefreshToken> findByToken(String token) {
        return refreshTokenRepository.findByToken(token);
    }

    public boolean isTokenExpired(RefreshToken token) {
        return token.getExpiryDate().isBefore(Instant.now());
    }

    @Transactional
    public void deleteByUser(User user) {
        refreshTokenRepository.deleteByUserEntity(user);
    }
}

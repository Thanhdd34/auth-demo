package com.thanhdd34.auth_demo.service;

import com.thanhdd34.auth_demo.dto.reponse.AuthReponse;
import com.thanhdd34.auth_demo.dto.reponse.UserResponse;
import com.thanhdd34.auth_demo.dto.request.LoginRequest;
import com.thanhdd34.auth_demo.dto.request.RegisterRequest;
import com.thanhdd34.auth_demo.entity.RefreshToken;
import com.thanhdd34.auth_demo.entity.Role;
import com.thanhdd34.auth_demo.entity.User;
import com.thanhdd34.auth_demo.repository.UserRepository;
import com.thanhdd34.auth_demo.security.JwtService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;
    private final AuthenticationManager authenticationManager;
    private final RestClient.Builder builder;

    //==================== Register ======================
    @Transactional
    public UserResponse register (RegisterRequest request) {
        //1. Kiểm tra username và email đã tồn tại chưa
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new RuntimeException("Username đã tồn tại");
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email đã tồn tại!");
        }
        //2. Tạo user mới
        User user = User.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(Role.USER)
                .build();

        User savedUser = userRepository.save(user);
        log.info("Đăng kí user thành công: {}", savedUser.getUsername());

        //3. Trả về UserResponse không có password
        return mapToUserResponse(savedUser);
    }

    //============== Login ====================
    @Transactional
    public AuthReponse login(LoginRequest request) {
        //1. Xác thực username/password bằng authManager
        //nếu sai sẽ throw BadCredentialException
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getIdentifier(),
                        request.getPassword()
                )
        );

        User user = (User) authentication.getPrincipal();

        //2. Tạo accsess Token và refresh token
        String accessToken = jwtService.generateAccessToken(user);
        RefreshToken refreshToken = refreshTokenService.createRefreshToken(user);

        log.info("Người dùng đã đăng nhập: {}",user.getUsername());

        //3. Trả về cả 2 token
        return  AuthReponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken.getToken())
                .tokenType("Bearer")
                .expiresIn(jwtService.getAccessTokenExpirationSeconds())
                .build();
    }

    //================ Login bằng email =============================
//    @Override
//    @Transactional(readOnly = true)
//    public UserDetails loadUserByUsername(String identifier)
//            throws UsernameNotFoundException {
//        return userRepository.findByUsernameOrEmail(identifier)
//                .orElseThrow(() -> new UsernameNotFoundException(
//                                        "Không tìm thấy user:", identifier));
//    }

    // ======================= Refresh token ========================
    @Transactional
    public AuthReponse refreshToken(String refreshTokenvalue) {
            //1. Tìm refresh token trong DB
        RefreshToken refreshToken = refreshTokenService
                .findByToken(refreshTokenvalue)
                .orElseThrow(() -> new RuntimeException("Refresh token không hợp lệ!!!"));
            //2. Kiểm tra hết hạn chưa
        if (refreshTokenService.isTokenExpired(refreshToken)) {
            refreshTokenService.deleteByUser(refreshToken.getUser());
            throw new RuntimeException("Trạng thái đăng nhập đã hết hạn, vui lòng đăng nhập lại!!!");
        }

        //3. Tạo access token mới
        User user = refreshToken.getUser();
        String newAccessToken = jwtService.generateAccessToken(user);

        log.info("Token refresh for user: {}", user.getUsername());

        return AuthReponse.builder()
                .accessToken(newAccessToken)
                .refreshToken(refreshTokenvalue)
                .tokenType("Bearer")
                .expiresIn(jwtService.getAccessTokenExpirationSeconds())
                .build();
    }

    //==================== logout =======================
    @Transactional
    public void logout(String refreshTokenvalue) {
        refreshTokenService.findByToken(refreshTokenvalue)
                .ifPresent(token -> {
                    refreshTokenService.deleteByUser(token.getUser());
                    log.info("User logged out: {}", token.getUser().getUsername());
                });
    }

    // =================== Nhận user hiện tại =====================
    public UserResponse getCurrentUser(User user) {
        return mapToUserResponse(user);
    }

    //================== Helper ===================
    public UserResponse mapToUserResponse(User user) {
        return UserResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .role(user.getRole())
                .build();
    }
}

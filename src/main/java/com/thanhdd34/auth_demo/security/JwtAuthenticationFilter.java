package com.thanhdd34.auth_demo.security;

import com.thanhdd34.auth_demo.entity.User;
import com.thanhdd34.auth_demo.repository.UserRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Optional;

@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UserRepository userRepository;

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request,
                                    @NonNull HttpServletResponse response,
                                    @NonNull FilterChain filterChain)
            throws ServletException, IOException {

        // 1. Lấy token từ header
        final String jwt = extractTokenFromRequest(request);

        // 2. Không có token → bỏ qua
        if (jwt == null) {
            filterChain.doFilter(request, response);
            return;
        }

        // 3. Validate token
        if (!jwtService.validateToken(jwt)) {
            filterChain.doFilter(request, response);
            return;
        }

        // 4. Lấy username từ token
        final String username = jwtService.extractUsername(jwt);

        // 5. Chỉ xử lý nếu chưa có authentication trong context
        if (username != null &&
                SecurityContextHolder.getContext().getAuthentication() == null) {

            Optional<User> userOptional = userRepository.findByUsername(username);

            if (userOptional.isPresent()) {
                User user = userOptional.get();

                UsernamePasswordAuthenticationToken authToken =
                        new UsernamePasswordAuthenticationToken(
                                user,
                                null,
                                user.getAuthorities()
                        );
                authToken.setDetails(
                        new WebAuthenticationDetailsSource().buildDetails(request)
                );

                // ✅ DÒNG QUAN TRỌNG - gắn vào SecurityContext
                SecurityContextHolder.getContext().setAuthentication(authToken);
                log.info(">>> Authentication Success: {}", username);
            }
        }

        // 6. Tiếp tục filter chain
        filterChain.doFilter(request, response);
    }
    //Lọc tokeen
    private String extractTokenFromRequest(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return null;
    }
    //bỏ qua filter với các endpoint public
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getServletPath();
        return path.equals("/api/auth/register") ||
                path.equals("/api/auth/login")||
                path.equals("/api/auth/refresh")||
                path.equals("/api/auth/logout")||
                path.startsWith("/css/")||
                path.startsWith("/js/")||
                path.equals("/");
    }
}

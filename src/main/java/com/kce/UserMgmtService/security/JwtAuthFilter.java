package com.kce.UserMgmtService.security;

import com.kce.UserMgmtService.repository.TokenBlacklistRepository;
import com.kce.UserMgmtService.repository.UserRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
public class JwtAuthFilter extends OncePerRequestFilter {

    private final jwtUtil jwtUtil;
    private final UserRepository userRepository;
    private final TokenBlacklistRepository blacklistRepository;

    public JwtAuthFilter(jwtUtil jwtUtil,
                         UserRepository userRepository,
                         TokenBlacklistRepository blacklistRepository) {
        this.jwtUtil = jwtUtil;
        this.userRepository = userRepository;
        this.blacklistRepository = blacklistRepository;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain)
            throws ServletException, IOException {

        String auth = request.getHeader("Authorization");

        if (auth != null && auth.startsWith("Bearer ")) {
            String token = auth.substring(7);

            // ✅ if token is blacklisted, don't authenticate
            if (blacklistRepository.existsByToken(token)) {
                chain.doFilter(request, response);
                return;
            }

            if (jwtUtil.isValid(token)) {
                String email = jwtUtil.extractEmail(token);

                userRepository.findByEmail(email).ifPresent(user -> {
                    var authToken = new UsernamePasswordAuthenticationToken(
                            user.getEmail(),
                            null,
                            List.of(new SimpleGrantedAuthority("ROLE_" + user.getRole()))
                    );
                    authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    SecurityContextHolder.getContext().setAuthentication(authToken);
                });
            }
        }

        chain.doFilter(request, response);
    }
}

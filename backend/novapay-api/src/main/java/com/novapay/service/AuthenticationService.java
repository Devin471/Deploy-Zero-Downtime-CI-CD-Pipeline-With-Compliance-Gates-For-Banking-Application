package com.novapay.service;

import com.novapay.dto.AuthResponseDto;
import com.novapay.dto.LoginDto;
import com.novapay.dto.UserDto;
import com.novapay.entity.User;
import com.novapay.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.modelmapper.ModelMapper;

/**
 * Authentication Service - Handles user login and JWT token generation
 */
@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class AuthenticationService {

    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;
    private final UserService userService;
    private final ModelMapper modelMapper;

    /**
     * Authenticate user and generate JWT tokens
     */
    public AuthResponseDto login(LoginDto loginDto) {
        log.info("Attempting login for user: {}", loginDto.getEmail());

        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            loginDto.getEmail(),
                            loginDto.getPassword()
                    )
            );

            // Get user from database
            User user = userService.getUserEntityByEmail(loginDto.getEmail());

            // Update last login
            userService.updateLastLogin(user.getId());

            // Generate tokens
            String accessToken = jwtTokenProvider.generateAccessToken(authentication);
            String refreshToken = jwtTokenProvider.generateRefreshToken(authentication);

            UserDto userDto = modelMapper.map(user, UserDto.class);

            log.info("User {} logged in successfully", loginDto.getEmail());

            return AuthResponseDto.builder()
                    .accessToken(accessToken)
                    .refreshToken(refreshToken)
                    .tokenType("Bearer")
                    .expiresIn(jwtTokenProvider.getAccessTokenExpiration())
                    .user(userDto)
                    .build();

        } catch (AuthenticationException e) {
            log.warn("Login failed for user: {}", loginDto.getEmail());
            throw new AuthenticationException("Invalid email or password") {
            };
        }
    }

    /**
     * Refresh JWT access token
     */
    public AuthResponseDto refreshToken(String refreshToken) {
        log.info("Attempting to refresh access token");

        if (jwtTokenProvider.validateToken(refreshToken)) {
            String email = jwtTokenProvider.getEmailFromToken(refreshToken);
            User user = userService.getUserEntityByEmail(email);

            // Generate new access token
            String newAccessToken = jwtTokenProvider.generateAccessTokenFromEmail(email, user.getRoles());

            log.info("Access token refreshed successfully for user: {}", email);

            return AuthResponseDto.builder()
                    .accessToken(newAccessToken)
                    .refreshToken(refreshToken)
                    .tokenType("Bearer")
                    .expiresIn(jwtTokenProvider.getAccessTokenExpiration())
                    .build();
        } else {
            throw new IllegalArgumentException("Invalid or expired refresh token");
        }
    }
}

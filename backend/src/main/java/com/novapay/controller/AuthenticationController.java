package com.novapay.controller;

import com.novapay.dto.AuthResponseDto;
import com.novapay.dto.LoginDto;
import com.novapay.dto.ApiResponseDto;
import com.novapay.dto.UserRegistrationDto;
import com.novapay.dto.UserDto;
import com.novapay.service.AuthenticationService;
import com.novapay.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Authentication Controller - Handles user authentication and registration
 */
@RestController
@RequestMapping("/v1/auth")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Authentication", description = "Authentication and User Registration APIs")
public class AuthenticationController {

    private final AuthenticationService authenticationService;
    private final UserService userService;

    /**
     * Register a new user
     */
    @PostMapping("/register")
    @Operation(summary = "Register a new user", description = "Create a new user account")
    public ResponseEntity<ApiResponseDto<UserDto>> register(
            @Valid @RequestBody UserRegistrationDto registrationDto) {
        log.info("Registration request for user: {}", registrationDto.getEmail());

        UserDto userDto = userService.registerUser(registrationDto);

        ApiResponseDto<UserDto> response = ApiResponseDto.success(
                "User registered successfully",
                userDto
        );

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    /**
     * Login user
     */
    @PostMapping("/login")
    @Operation(summary = "Login user", description = "Authenticate user and get JWT tokens")
    public ResponseEntity<ApiResponseDto<AuthResponseDto>> login(
            @Valid @RequestBody LoginDto loginDto) {
        log.info("Login request for user: {}", loginDto.getEmail());

        AuthResponseDto authResponse = authenticationService.login(loginDto);

        ApiResponseDto<AuthResponseDto> response = ApiResponseDto.success(
                "Login successful",
                authResponse
        );

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    /**
     * Refresh access token
     */
    @PostMapping("/refresh-token")
    @Operation(summary = "Refresh access token", description = "Get a new access token using refresh token")
    @SecurityRequirement(name = "Bearer Authentication")
    public ResponseEntity<ApiResponseDto<AuthResponseDto>> refreshToken(
            @RequestHeader("Authorization") String refreshToken) {
        log.info("Token refresh request");

        // Remove "Bearer " prefix if present
        String token = refreshToken.replace("Bearer ", "");
        AuthResponseDto authResponse = authenticationService.refreshToken(token);

        ApiResponseDto<AuthResponseDto> response = ApiResponseDto.success(
                "Token refreshed successfully",
                authResponse
        );

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    /**
     * TEMPORARY DEBUG ENDPOINT - Generate password hash (remove after debugging)
     */
    @GetMapping("/debug/hash/{password}")
    @Operation(summary = "DEBUG: Generate password hash", description = "Temporary endpoint to generate BCrypt password hash")
    public ResponseEntity<String> generateHash(@PathVariable String password) {
        org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder encoder = 
            new org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder();
        String hash = encoder.encode(password);
        return ResponseEntity.ok("Password: " + password + "\nHash: " + hash);
    }
}

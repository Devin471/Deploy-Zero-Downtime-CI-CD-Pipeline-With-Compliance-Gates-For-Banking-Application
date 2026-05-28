package com.novapay.service;

import com.novapay.dto.UserDto;
import com.novapay.dto.UserRegistrationDto;
import com.novapay.entity.User;
import com.novapay.exception.ResourceNotFoundException;
import com.novapay.exception.DuplicateResourceException;
import com.novapay.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

/**
 * User Service - Business logic for user operations
 */
@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final ModelMapper modelMapper;

    /**
     * Register a new user
     */
    public UserDto registerUser(UserRegistrationDto registrationDto) {
        log.info("Registering new user with email: {}", registrationDto.getEmail());

        // Check if user already exists
        if (userRepository.existsByEmail(registrationDto.getEmail())) {
            log.warn("User with email {} already exists", registrationDto.getEmail());
            throw new DuplicateResourceException("User with this email already exists");
        }

        if (userRepository.existsByPhone(registrationDto.getPhone())) {
            log.warn("User with phone {} already exists", registrationDto.getPhone());
            throw new DuplicateResourceException("User with this phone already exists");
        }

        // Validate password confirmation
        if (!registrationDto.getPassword().equals(registrationDto.getConfirmPassword())) {
            throw new IllegalArgumentException("Passwords do not match");
        }

        // Create new user
        User user = User.builder()
                .firstName(registrationDto.getFirstName())
                .lastName(registrationDto.getLastName())
                .email(registrationDto.getEmail())
                .phone(registrationDto.getPhone())
                .password(passwordEncoder.encode(registrationDto.getPassword()))
                .dateOfBirth(registrationDto.getDateOfBirth())
                .address(registrationDto.getAddress())
                .city(registrationDto.getCity())
                .state(registrationDto.getState())
                .postalCode(registrationDto.getPostalCode())
                .country(registrationDto.getCountry())
                .isActive(true)
                .isEmailVerified(false)
                .build();

        // Set default role
        Set<String> roles = new HashSet<>();
        roles.add("ROLE_USER");
        user.setRoles(roles);

        User savedUser = userRepository.save(user);
        log.info("User registered successfully with id: {}", savedUser.getId());

        return modelMapper.map(savedUser, UserDto.class);
    }

    /**
     * Get user by ID
     */
    @Transactional(readOnly = true)
    public UserDto getUserById(Long id) {
        log.debug("Fetching user with id: {}", id);

        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));

        return modelMapper.map(user, UserDto.class);
    }

    /**
     * Get user by email
     */
    @Transactional(readOnly = true)
    public UserDto getUserByEmail(String email) {
        log.debug("Fetching user with email: {}", email);

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + email));

        return modelMapper.map(user, UserDto.class);
    }

    /**
     * Get user entity by email (internal use)
     */
    @Transactional(readOnly = true)
    public User getUserEntityByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + email));
    }

    /**
     * Get user entity by ID (internal use)
     */
    @Transactional(readOnly = true)
    public User getUserEntityById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
    }

    /**
     * Update user profile
     */
    public UserDto updateUserProfile(Long id, UserDto userDto) {
        log.info("Updating user profile for id: {}", id);

        User user = getUserEntityById(id);

        user.setFirstName(userDto.getFirstName());
        user.setLastName(userDto.getLastName());
        user.setDateOfBirth(userDto.getDateOfBirth());
        user.setAddress(userDto.getAddress());
        user.setCity(userDto.getCity());
        user.setState(userDto.getState());
        user.setPostalCode(userDto.getPostalCode());
        user.setCountry(userDto.getCountry());

        User updatedUser = userRepository.save(user);
        log.info("User profile updated successfully for id: {}", id);

        return modelMapper.map(updatedUser, UserDto.class);
    }

    /**
     * Update last login timestamp
     */
    public void updateLastLogin(Long userId) {
        User user = getUserEntityById(userId);
        user.setLastLogin(LocalDateTime.now());
        userRepository.save(user);
    }

    /**
     * Verify user email
     */
    public void verifyUserEmail(Long userId) {
        User user = getUserEntityById(userId);
        user.setIsEmailVerified(true);
        userRepository.save(user);
    }

    /**
     * Deactivate user account
     */
    public void deactivateUser(Long userId) {
        User user = getUserEntityById(userId);
        user.setIsActive(false);
        userRepository.save(user);
    }

    /**
     * Activate user account
     */
    public void activateUser(Long userId) {
        User user = getUserEntityById(userId);
        user.setIsActive(true);
        userRepository.save(user);
    }
}

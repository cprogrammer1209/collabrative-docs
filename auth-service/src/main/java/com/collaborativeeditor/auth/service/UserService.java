package com.collaborativeeditor.auth.service;

import com.collaborativeeditor.auth.dto.RegisterRequest;
import com.collaborativeeditor.auth.dto.UserDto;
import com.collaborativeeditor.auth.entity.User;
import com.collaborativeeditor.auth.mapper.UserMapper;
import com.collaborativeeditor.auth.repository.UserRepository;
import com.collaborativeeditor.common.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public UserDto registerUser(RegisterRequest registerRequest) {
        log.info("Registering new user with email: {}", registerRequest.getEmail());
        
        // Check if user already exists
        if (userRepository.existsByEmail(registerRequest.getEmail())) {
            throw new IllegalArgumentException("Email already exists");
        }
        
        if (userRepository.existsByUsername(registerRequest.getUsername())) {
            throw new IllegalArgumentException("Username already exists");
        }

        // Create new user
        User user = userMapper.toEntity(registerRequest);
        user.setPasswordHash(passwordEncoder.encode(registerRequest.getPassword()));
        user.setActive(true);

        User savedUser = userRepository.save(user);
        log.info("User registered successfully with ID: {}", savedUser.getId());
        
        return userMapper.toDto(savedUser);
    }

    public UserDto findByEmailOrUsername(String emailOrUsername) {
        User user = userRepository.findByEmailOrUsername(emailOrUsername)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email or username", emailOrUsername));
        return userMapper.toDto(user);
    }

    public User findUserEntityByEmailOrUsername(String emailOrUsername) {
        return userRepository.findByEmailOrUsername(emailOrUsername)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email or username", emailOrUsername));
    }

    public UserDto findById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", id));
        return userMapper.toDto(user);
    }

    public User findUserEntityById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", id));
    }

    public boolean existsByEmail(String email) {
        return userRepository.existsByEmail(email);
    }

    public boolean existsByUsername(String username) {
        return userRepository.existsByUsername(username);
    }
}

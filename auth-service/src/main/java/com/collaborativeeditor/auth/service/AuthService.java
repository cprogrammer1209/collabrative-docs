package com.collaborativeeditor.auth.service;

import com.collaborativeeditor.auth.dto.JwtResponse;
import com.collaborativeeditor.auth.dto.LoginRequest;
import com.collaborativeeditor.auth.dto.RegisterRequest;
import com.collaborativeeditor.auth.dto.UserDto;
import com.collaborativeeditor.auth.entity.User;
import com.collaborativeeditor.auth.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserService userService;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final UserMapper userMapper;

    public UserDto register(RegisterRequest registerRequest) {
        log.info("Processing registration for email: {}", registerRequest.getEmail());
        return userService.registerUser(registerRequest);
    }

    public JwtResponse login(LoginRequest loginRequest) {
        log.info("Processing login for: {}", loginRequest.getEmailOrUsername());
        
        // Authenticate user
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginRequest.getEmailOrUsername(),
                        loginRequest.getPassword()
                )
        );

        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        
        // Get user details
        User user = userService.findUserEntityByEmailOrUsername(loginRequest.getEmailOrUsername());
        UserDto userDto = userMapper.toDto(user);
        
        // Generate JWT token
        String token = jwtService.generateToken(userDetails);
        
        log.info("Login successful for user: {}", user.getEmail());
        return new JwtResponse(token, userDto);
    }

    public boolean validateToken(String token) {
        return jwtService.validateToken(token);
    }

    public String extractUsername(String token) {
        return jwtService.extractUsername(token);
    }
}

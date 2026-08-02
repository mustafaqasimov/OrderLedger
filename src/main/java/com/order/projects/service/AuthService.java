package com.order.projects.service;

import com.order.projects.dto.request.LoginRequest;
import com.order.projects.dto.request.RegisterRequest;
import com.order.projects.dto.response.LoginResponse;
import com.order.projects.entity.User;
import com.order.projects.enums.ActiveStatus;
import com.order.projects.enums.Role;
import com.order.projects.exception.error.ResourceAlreadyExistsException;
import com.order.projects.mapper.UserMapper;
import com.order.projects.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Log4j2
public class AuthService {

    private final JwtService jwtService;
    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;

    @Transactional
    public void register(RegisterRequest request) {

        if (userRepository.existsByEmail(request.getEmail())) {
            log.warn("Registration rejected — email already registered: {}", request.getEmail());
            throw new ResourceAlreadyExistsException("This email has already been registered!");
        }
        if (userRepository.existsByUserName(request.getUserName())) {
            log.warn("Registration rejected — username already taken: {}", request.getUserName());
            throw new ResourceAlreadyExistsException("This username has already been taken!");
        }

        User user = userMapper.toEntity(request);

        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(Role.ROLE_USER);
        user.setActive(ActiveStatus.ACTIVE);

        userRepository.save(user);
        log.info("User registered successfully: {}", user.getId());
    }

    @Transactional
    public LoginResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
        );

        User user = userRepository.findByUserName(request.getUsername())
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
        log.info("User logged in successfully: {}", user.getId());


        String token = jwtService.generateToken(user);
        return LoginResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .token(token)
                .build();
    }
}

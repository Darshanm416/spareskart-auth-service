package com.spareparts.auth.service;

import com.spareparts.auth.domain.User;
import com.spareparts.auth.exception.EmailAlreadyRegisteredException;
import com.spareparts.auth.repository.UserRepository;
import com.spareparts.auth.security.AuthenticatedUser;
import com.spareparts.auth.security.JwtService;
import com.spareparts.auth.web.dto.LoginRequest;
import com.spareparts.auth.web.dto.LoginResponse;
import com.spareparts.auth.web.dto.RegisterRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Transactional
    public void register(RegisterRequest request) {
        if (userRepository.existsByEmailIgnoreCase(request.email())) {
            throw new EmailAlreadyRegisteredException(request.email());
        }
        User user = User.builder()
                .email(request.email().trim().toLowerCase())
                .passwordHash(passwordEncoder.encode(request.password()))
                .fullName(request.fullName().trim())
                .build();
        userRepository.save(user);
    }

    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest request) {
        User user = userRepository
                .findByEmailIgnoreCase(request.email().trim().toLowerCase())
                .orElseThrow(() -> new BadCredentialsException("Invalid email or password"));
        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new BadCredentialsException("Invalid email or password");
        }
        AuthenticatedUser principal =
                new AuthenticatedUser(user.getId(), user.getEmail(), user.getPasswordHash());
        String token = jwtService.createAccessToken(principal);
        return new LoginResponse(token, "Bearer", jwtService.getExpirationMs());
    }
}

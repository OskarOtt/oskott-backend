package com.oskott.oskottbackend.auth;

import com.oskott.oskottbackend.security.JwtService;
import com.oskott.oskottbackend.user.Role;
import com.oskott.oskottbackend.user.User;
import com.oskott.oskottbackend.user.UserRepository;
import io.jsonwebtoken.JwtException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String email = request.email().toLowerCase();

        if (userRepository.existsByUsername(request.username())) {
            throw new UsernameAlreadyTakenException(request.username());
        }
        if (userRepository.existsByEmail(email)) {
            throw new EmailAlreadyRegisteredException(email);
        }

        User user = new User(
                request.username(),
                email,
                request.displayName(),
                passwordEncoder.encode(request.password()),
                Role.USER);
        userRepository.save(user);

        return issueTokens(user);
    }

    public AuthResponse login(LoginRequest request) {
        User user = userRepository
                .findByEmail(request.email().toLowerCase())
                .orElseThrow(InvalidCredentialsException::new);

        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new InvalidCredentialsException();
        }

        return issueTokens(user);
    }

    public AuthResponse refresh(RefreshRequest request) {
        String email;
        try {
            if (!jwtService.isRefreshToken(request.refreshToken())) {
                throw new InvalidRefreshTokenException();
            }
            email = jwtService.extractEmail(request.refreshToken());
        } catch (JwtException | IllegalArgumentException e) {
            throw new InvalidRefreshTokenException();
        }

        User user = userRepository.findByEmail(email).orElseThrow(InvalidRefreshTokenException::new);

        return issueTokens(user);
    }

    private AuthResponse issueTokens(User user) {
        return new AuthResponse(jwtService.generateAccessToken(user), jwtService.generateRefreshToken(user));
    }
}

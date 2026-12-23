package edu.sst.campusequipmentlending.service;

import edu.sst.campusequipmentlending.dto.AuthResponse;
import edu.sst.campusequipmentlending.dto.LoginRequest;
import edu.sst.campusequipmentlending.dto.RegisterRequest;
import edu.sst.campusequipmentlending.entity.User;
import edu.sst.campusequipmentlending.entity.UserRole;
import edu.sst.campusequipmentlending.exception.DuplicateResourceException;
import edu.sst.campusequipmentlending.exception.ForbiddenException;
import edu.sst.campusequipmentlending.repository.UserRepository;
import edu.sst.campusequipmentlending.security.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            AuthenticationManager authenticationManager) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.authenticationManager = authenticationManager;
    }

    public AuthResponse register(RegisterRequest request) {
        userRepository.findByEmailIgnoreCase(request.email()).ifPresent(user -> {
            throw new DuplicateResourceException("Email already registered: " + request.email());
        });

        // Public registration always creates STUDENT accounts. STAFF accounts require secure configuration.
        User user = new User(
                request.fullName().trim(),
                request.email().trim().toLowerCase(),
                passwordEncoder.encode(request.password()),
                UserRole.STUDENT
        );
        userRepository.save(user);
        return toResponse(user, jwtService.generateToken(user));
    }

    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(), request.password()));
        User user = userRepository.findByEmailIgnoreCase(request.email())
                .orElseThrow(() -> new ForbiddenException("Invalid credentials"));
        return toResponse(user, jwtService.generateToken(user));
    }

    private AuthResponse toResponse(User user, String token) {
        return new AuthResponse(
                token,
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getRole().name()
        );
    }
}

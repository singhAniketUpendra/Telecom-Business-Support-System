package com.aniket.TelecomBSSBackend.Controller;

import com.aniket.TelecomBSSBackend.Config.Security.JwtUtil;
import com.aniket.TelecomBSSBackend.Config.Security.LoginRequestDTO;
import com.aniket.TelecomBSSBackend.Config.Security.RegisterRequestDTO;
import com.aniket.TelecomBSSBackend.Config.Security.User;
import com.aniket.TelecomBSSBackend.Exceptions.DuplicateResourceException;
import com.aniket.TelecomBSSBackend.Repositry.UserRepository;
import com.aniket.TelecomBSSBackend.Config.Security.LoginResponseDTO;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(
        name = "Auth",
        description = "Authentication APIs (register user, login user and get JWT token)"
)
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;

    @PostMapping("/register")
    public void register(@Valid @RequestBody RegisterRequestDTO req) {

        if (userRepository.existsByUsername(req.getUsername())) {
            throw new DuplicateResourceException("Username already exists");
        }

        User user = User.builder()
                .username(req.getUsername())
                .password(passwordEncoder.encode(req.getPassword()))
                .role(req.getRole())
                .build();

        userRepository.save(user);
    }

    @PostMapping("/login")
    public LoginResponseDTO login(@Valid @RequestBody LoginRequestDTO req) {

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(req.getUsername(), req.getPassword())
        );

        // role from DB
        var user = userRepository.findByUsername(req.getUsername()).orElseThrow();
        String token = jwtUtil.generateToken(user.getUsername(), user.getRole().name());

        return new LoginResponseDTO(token);
    }
}


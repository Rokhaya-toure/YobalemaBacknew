package com.yobalema.controller;

import com.yobalema.dto.*;
import com.yobalema.entity.User;
import com.yobalema.repository.UserRepository;
import com.yobalema.security.JwtService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Set;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class AuthController {

    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final JwtService jwt;

    @PostMapping("/register")
    public ResponseEntity<UserDto> register(@Valid @RequestBody RegisterRequest r) {
        String email = r.email().trim().toLowerCase();
        if (users.existsByEmail(email)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cet email est déjà utilisé.");
        }
        User u = new User();
        u.setPrenom(r.prenom().trim());
        u.setNom(r.nom().trim());
        u.setEmail(email);
        u.setTelephone(r.telephone());
        u.setPassword(encoder.encode(r.password()));
        u.setRoles(Set.of("ROLE_USER"));
        return ResponseEntity.status(HttpStatus.CREATED).body(UserDto.from(users.save(u)));
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest r) {
        User u = users.findByEmail(r.email().trim().toLowerCase())
                .filter(x -> encoder.matches(r.password(), x.getPassword()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Email ou mot de passe incorrect."));
        if (!u.isActif()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Ce compte est suspendu.");
        }
        return new AuthResponse(jwt.accessToken(u), jwt.refreshToken(u), UserDto.from(u));
    }

    /** JWT sans état : la déconnexion se fait côté client. (Liste noire des tokens : étape suivante.) */
    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout() { }
}

package com.yobalema.service;

import com.yobalema.entity.User;
import com.yobalema.exception.UnauthorizedException;
import com.yobalema.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * Récupère l'utilisateur connecté (équivalent de $this->getUser() en Symfony).
 * Hypothèse : le "name" de l'authentification (subject du JWT) est l'email.
 */
@Service
@RequiredArgsConstructor
public class CurrentUserService {

    private final UserRepository userRepository;

    public User require() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || auth instanceof AnonymousAuthenticationToken) {
            throw new UnauthorizedException("Non authentifié");
        }
        return userRepository.findByEmail(auth.getName())
                .orElseThrow(() -> new UnauthorizedException("Non authentifié"));
    }

    /** Seul endroit à adapter si l'id de User est un Integer : remplacer Long par Integer. */
    public Optional<User> findById(Long id) {
        return userRepository.findById(id);
    }

    public boolean isAdmin(User user) {
        return user.getRoles() != null && user.getRoles().contains("ROLE_ADMIN");
    }
}

package com.yobalema.config;

import com.yobalema.entity.User;
import com.yobalema.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Set;

/** Crée des comptes de test au premier démarrage (à supprimer en production). */
@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner seed(UserRepository users, PasswordEncoder encoder) {
        return args -> {
            if (users.count() > 0) return;
            users.save(make("Admin", "Yobalema", "admin@yobalema.sn", "Admin123!", encoder, "ROLE_USER", "ROLE_ADMIN"));
            users.save(make("Aïda", "Ndiaye", "aida@yobalema.sn", "12345678", encoder, "ROLE_USER"));
            users.save(make("Moussa", "Diop", "moussa@yobalema.sn", "12345678", encoder, "ROLE_USER", "ROLE_CONDUCTEUR"));
        };
    }




    private User make(String prenom, String nom, String email, String pwd, PasswordEncoder enc, String... roles) {
        User u = new User();
        u.setPrenom(prenom); u.setNom(nom); u.setEmail(email);
        u.setPassword(enc.encode(pwd)); u.setRoles(Set.of(roles));
        return u;
    }
}

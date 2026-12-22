package com.yobalema.controller;

import com.yobalema.dto.UpdateProfileRequest;
import com.yobalema.dto.UserDto;
import com.yobalema.entity.User;
import com.yobalema.repository.UserRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserRepository users;

    @GetMapping("/me")
    public UserDto me(Authentication auth) {
        return UserDto.from(current(auth));
    }

    @PutMapping("/me")
    public UserDto update(Authentication auth, @Valid @RequestBody UpdateProfileRequest r) {
        User u = current(auth);
        u.setPrenom(r.prenom().trim());
        u.setNom(r.nom().trim());
        u.setTelephone(r.telephone());
        return UserDto.from(users.save(u));
    }

    private User current(Authentication auth) {
        return users.findByEmail(auth.getName()).orElseThrow();
    }
}

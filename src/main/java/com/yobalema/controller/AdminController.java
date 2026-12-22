package com.yobalema.controller;

import com.yobalema.dto.ApiMessage;
import com.yobalema.dto.TrajetDto;
import com.yobalema.entity.Trajet;
import com.yobalema.entity.User;
import com.yobalema.enums.TrajetStatus;
import com.yobalema.exception.ForbiddenException;
import com.yobalema.exception.ResourceNotFoundException;
import com.yobalema.repository.TrajetRepository;
import com.yobalema.repository.UserRepository;
import com.yobalema.service.CurrentUserService;
import com.yobalema.util.Ids;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.Comparator;
import java.util.List;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AdminController {

    private final UserRepository userRepository;
    private final TrajetRepository trajetRepository;
    private final CurrentUserService currentUser;

    public record Stats(long utilisateurs, long conducteurs, long trajets,
                        long disponibles, long complets, long termines, long annules) {}

    public record UserItem(Long id, String nom, String prenom, String email,
                           String telephone, List<String> roles, boolean actif) {
        static UserItem from(User u) {
            return new UserItem(Ids.of(u), u.getNom(), u.getPrenom(), u.getEmail(),
                    u.getTelephone(), List.copyOf(u.getRoles()), u.isActif());
        }
    }

    @GetMapping("/stats")
    @Transactional(readOnly = true)
    public Stats stats() {
        List<User> users = userRepository.findAll();
        List<Trajet> trajets = trajetRepository.findAll();
        long conducteurs = users.stream().filter(u -> u.getRoles().contains("ROLE_CONDUCTEUR")).count();
        return new Stats(users.size(), conducteurs, trajets.size(),
                compter(trajets, "disponible"), compter(trajets, "complet"),
                compter(trajets, "termine"), compter(trajets, "annule"));
    }

    @GetMapping("/users")
    @Transactional(readOnly = true)
    public List<UserItem> users() {
        return userRepository.findAll().stream().map(UserItem::from).toList();
    }

    /** Bascule le compte entre actif et désactivé. */
    @PatchMapping("/users/{id}/actif")
    @Transactional
    public ApiMessage basculerActif(@PathVariable Long id) {
        User u = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur introuvable"));
        if (Ids.same(currentUser.require(), u)) {
            throw new ForbiddenException("Vous ne pouvez pas désactiver votre propre compte");
        }
        u.setActif(!u.isActif());
        return new ApiMessage(u.isActif() ? "Compte activé" : "Compte désactivé");
    }

    @GetMapping("/trajets")
    @Transactional(readOnly = true)
    public List<TrajetDto.Item> trajets() {
        return trajetRepository.findAll().stream()
                .sorted(Comparator.comparing(Trajet::getDate).reversed())
                .map(TrajetDto.Item::from).toList();
    }

    @PatchMapping("/trajets/{id}/annuler")
    @Transactional
    public ApiMessage annulerTrajet(@PathVariable Integer id) {
        Trajet t = trajetRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Trajet introuvable"));
        t.setStatut(TrajetStatus.ANNULE);
        return new ApiMessage("Trajet annulé");
    }

    private long compter(List<Trajet> l, String statut) {
        return l.stream().filter(t -> statut.equals(t.getStatut().getValue())).count();
    }
}
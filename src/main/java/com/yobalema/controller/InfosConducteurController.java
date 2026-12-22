package com.yobalema.controller;

import com.yobalema.dto.InfosConducteurDto;
import com.yobalema.entity.InfosConducteur;
import com.yobalema.entity.User;
import com.yobalema.enums.ValidationStatus;
import com.yobalema.exception.BadRequestException;
import com.yobalema.exception.ForbiddenException;
import com.yobalema.exception.ResourceNotFoundException;
import com.yobalema.repository.InfosConducteurRepository;
import com.yobalema.service.CurrentUserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class InfosConducteurController {

    private static final String ROLE_CONDUCTEUR = "ROLE_CONDUCTEUR";

    private final InfosConducteurRepository repository;
    private final CurrentUserService currentUser;

    // ---------- Utilisateur : soumettre / consulter sa demande ----------

    @PostMapping("/infos-conducteur")
    @PreAuthorize("hasRole('USER')")
    @Transactional
    public ResponseEntity<InfosConducteurDto.Submitted> submit(@Valid @RequestBody InfosConducteurDto.SubmitRequest req) {
        User user = currentUser.require();

        repository.findByUtilisateur(user).ifPresent(existing -> {
            if (existing.isEnAttente()) throw new BadRequestException("Vous avez déjà une demande en attente de validation");
            if (existing.isValide()) throw new BadRequestException("Vous êtes déjà conducteur validé");
            // demande rejetée : on la supprime pour en recréer une (contrainte d'unicité sur utilisateur_id)
            repository.delete(existing);
            repository.flush();
        });

        InfosConducteur infos = new InfosConducteur();
        infos.setUtilisateur(user);
        infos.setNumeropermis(req.numeropermis());
        infos.setDateemission(req.dateemission());
        infos.setPayededelivrance(req.payededelivrance());
        infos.setStatut(ValidationStatus.EN_ATTENTE);
        repository.saveAndFlush(infos);

        return ResponseEntity.status(201).body(new InfosConducteurDto.Submitted(
                "Demande soumise avec succès. En attente de validation par un administrateur.",
                InfosConducteurDto.of(infos, false, false)));
    }

    @GetMapping("/infos-conducteur/statut")
    @PreAuthorize("hasRole('USER')")
    @Transactional(readOnly = true)
    public InfosConducteurDto.Item myStatus() {
        return repository.findByUtilisateur(currentUser.require())
                .map(d -> {
                    InfosConducteurDto.Item base = InfosConducteurDto.of(d, false, false);
                    return InfosConducteurDto.Item.builder()
                            .hasDemande(true).id(base.id()).statut(base.statut()).statutLabel(base.statutLabel())
                            .numeropermis(base.numeropermis()).dateemission(base.dateemission())
                            .payededelivrance(base.payededelivrance()).createdAt(base.createdAt())
                            .dateValidation(base.dateValidation()).motifRejet(base.motifRejet())
                            .build();
                })
                .orElseGet(() -> InfosConducteurDto.Item.builder()
                        .hasDemande(false).message("Aucune demande trouvée").build());
    }

    // ---------- Conducteur validé : consulter / modifier ----------

    @GetMapping("/infos-conducteur")
    @PreAuthorize("hasRole('CONDUCTEUR')")
    @Transactional(readOnly = true)
    public InfosConducteurDto.Item myInfos() {
        InfosConducteur d = repository.findByUtilisateur(currentUser.require())
                .orElseThrow(() -> new ResourceNotFoundException("Aucune information conducteur trouvée"));
        return InfosConducteurDto.of(d, true, false);
    }

    @PutMapping("/infos-conducteur")
    @PreAuthorize("hasRole('CONDUCTEUR')")
    @Transactional
    public InfosConducteurDto.Submitted update(@RequestBody InfosConducteurDto.UpdateRequest req) {
        InfosConducteur d = repository.findByUtilisateur(currentUser.require())
                .orElseThrow(() -> new ResourceNotFoundException("Aucune information conducteur trouvée"));
        if (!d.isValide()) {
            throw new ForbiddenException("Vous devez être un conducteur validé pour modifier vos informations");
        }
        if (req.numeropermis() != null) d.setNumeropermis(req.numeropermis());
        if (req.dateemission() != null) d.setDateemission(req.dateemission());
        if (req.payededelivrance() != null) d.setPayededelivrance(req.payededelivrance());

        return new InfosConducteurDto.Submitted("Informations conducteur mises à jour",
                InfosConducteurDto.of(d, false, false));
    }

    // ---------- Administrateur ----------

    @GetMapping("/admin/demandes-conducteur")
    @PreAuthorize("hasRole('ADMIN')")
    @Transactional(readOnly = true)
    public InfosConducteurDto.ListResponse listDemandes(@RequestParam(required = false) String statut) {
        List<InfosConducteur> demandes;
        if (statut == null || statut.isBlank()) {
            demandes = repository.findAllByOrderByCreatedAtDesc();
        } else {
            ValidationStatus s;
            try {
                s = ValidationStatus.fromValue(statut);
            } catch (IllegalArgumentException e) {
                throw new BadRequestException("Statut invalide");
            }
            demandes = repository.findByStatutOrderByCreatedAtDesc(s);
        }
        List<InfosConducteurDto.Item> items = demandes.stream()
                .map(d -> InfosConducteurDto.of(d, true, false)).toList();
        return new InfosConducteurDto.ListResponse(items.size(), items);
    }

    @GetMapping("/admin/demandes-conducteur/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Transactional(readOnly = true)
    public InfosConducteurDto.Item detail(@PathVariable Integer id) {
        return InfosConducteurDto.of(find(id), true, false);
    }

    @PostMapping("/admin/demandes-conducteur/{id}/valider")
    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public InfosConducteurDto.Action validate(@PathVariable Integer id) {
        User admin = currentUser.require();
        InfosConducteur d = find(id);
        ensurePending(d);

        d.setStatut(ValidationStatus.VALIDE);
        d.setDateValidation(LocalDateTime.now());
        d.setValidePar(admin);
        d.setMotifRejet(null);

        User user = d.getUtilisateur();
        Set<String> roles = new HashSet<>(user.getRoles());
        roles.add(ROLE_CONDUCTEUR);
        user.setRoles(roles);

        return new InfosConducteurDto.Action(
                "Demande validée avec succès. L'utilisateur est maintenant conducteur.",
                InfosConducteurDto.of(d, true, true));
    }

    @PostMapping("/admin/demandes-conducteur/{id}/rejeter")
    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public InfosConducteurDto.Action reject(@PathVariable Integer id,
                                            @Valid @RequestBody InfosConducteurDto.RejectRequest req) {
        User admin = currentUser.require();
        InfosConducteur d = find(id);
        ensurePending(d);

        d.setStatut(ValidationStatus.REJETE);
        d.setDateValidation(LocalDateTime.now());
        d.setValidePar(admin);
        d.setMotifRejet(req.motif());

        User user = d.getUtilisateur();
        Set<String> roles = new HashSet<>(user.getRoles());
        if (roles.remove(ROLE_CONDUCTEUR)) {
            user.setRoles(roles);
        }

        return new InfosConducteurDto.Action("Demande rejetée", InfosConducteurDto.of(d, true, true));
    }

    private InfosConducteur find(Integer id) {
        return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Demande non trouvée"));
    }

    private void ensurePending(InfosConducteur d) {
        if (!d.isEnAttente()) {
            throw new BadRequestException("Cette demande a déjà été traitée (statut : " + d.getStatut().getLabel() + ")");
        }
    }
}

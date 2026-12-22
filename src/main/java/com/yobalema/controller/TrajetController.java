package com.yobalema.controller;

import com.yobalema.dto.ApiMessage;
import com.yobalema.dto.TrajetDto;
import com.yobalema.entity.Trajet;
import com.yobalema.entity.User;
import com.yobalema.enums.TrajetStatus;
import com.yobalema.exception.ForbiddenException;
import com.yobalema.exception.ResourceNotFoundException;
import com.yobalema.repository.TrajetRepository;
import com.yobalema.service.CurrentUserService;
import com.yobalema.util.Ids;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/** Contrôleur écrit d'après l'entité Trajet (ton contrôleur Symfony n'a pas été fourni) : adapte les routes à ton front. */
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class TrajetController {

    private final TrajetRepository trajetRepository;
    private final CurrentUserService currentUser;

    @PostMapping("/trajets")
    @PreAuthorize("hasRole('CONDUCTEUR')")
    @Transactional
    public ResponseEntity<TrajetDto.Item> create(@Valid @RequestBody TrajetDto.Request req) {
        Trajet t = new Trajet();
        t.setConducteur(currentUser.require());
        t.setDepart(req.depart());
        t.setArrivee(req.arrivee());
        t.setDate(req.date());
        t.setHeure(req.heure());
        t.setDepartLat(req.departLat());
        t.setDepartLng(req.departLng());
        t.setArriveeLat(req.arriveeLat());
        t.setArriveeLng(req.arriveeLng());
        t.setPrix(req.prix());
        if (req.placesDisponibles() != null) t.setPlacesDisponibles(req.placesDisponibles());
        t.setStatut(TrajetStatus.DISPONIBLE);
        trajetRepository.save(t);
        return ResponseEntity.status(201).body(TrajetDto.Item.from(t));
    }

    /** Trajets disponibles à venir, filtrables par ?depart=...&arrivee=... */
    @GetMapping("/trajets")
    @Transactional(readOnly = true)
    public List<TrajetDto.Item> search(@RequestParam(defaultValue = "") String depart,
                                       @RequestParam(defaultValue = "") String arrivee) {
        return trajetRepository.search(TrajetStatus.DISPONIBLE, LocalDate.now(), depart, arrivee)
                .stream().map(TrajetDto.Item::from).toList();
    }

    @GetMapping("/trajets/{id}")
    @Transactional(readOnly = true)
    public TrajetDto.Item show(@PathVariable Integer id) {
        return TrajetDto.Item.from(find(id));
    }

    @GetMapping("/conducteur/trajets")
    @PreAuthorize("hasRole('CONDUCTEUR')")
    @Transactional(readOnly = true)
    public List<TrajetDto.Item> mine() {
        return trajetRepository.findByConducteurOrderByDateDescHeureDesc(currentUser.require())
                .stream().map(TrajetDto.Item::from).toList();
    }

    @PatchMapping("/trajets/{id}/annuler")
    @PreAuthorize("hasRole('CONDUCTEUR')")
    @Transactional
    public ApiMessage cancel(@PathVariable Integer id) {
        Trajet t = find(id);
        User me = currentUser.require();
        if (!Ids.same(me, t.getConducteur())) throw new ForbiddenException("Accès interdit");
        t.setStatut(TrajetStatus.ANNULE);
        return new ApiMessage("Trajet annulé");
    }

    private Trajet find(Integer id) {
        return trajetRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Trajet introuvable"));
    }
}

package com.yobalema.controller;

import com.yobalema.dto.ReservationDto;
import com.yobalema.entity.Reservation;
import com.yobalema.entity.Trajet;
import com.yobalema.entity.User;
import com.yobalema.enums.ReservationStatus;
import com.yobalema.enums.TrajetStatus;
import com.yobalema.exception.BadRequestException;
import com.yobalema.exception.ForbiddenException;
import com.yobalema.exception.ResourceNotFoundException;
import com.yobalema.repository.ReservationRepository;
import com.yobalema.repository.TrajetRepository;
import com.yobalema.service.CurrentUserService;
import com.yobalema.service.NotificationService;
import com.yobalema.util.Ids;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ReservationController {

    private static final List<ReservationStatus> ACTIVE = List.of(ReservationStatus.EN_ATTENTE, ReservationStatus.ACCEPTEE);

    private final ReservationRepository reservationRepository;
    private final TrajetRepository trajetRepository;
    private final CurrentUserService currentUser;
    private final NotificationService notifications;

    // 1️⃣ Créer une réservation (passager)
    @PostMapping("/reservation_create")
    @Transactional
    public ResponseEntity<ReservationDto.Created> create(@Valid @RequestBody ReservationDto.CreateRequest req) {
        User passager = currentUser.require();

        Trajet trajet = trajetRepository.findById(req.trajet())
                .orElseThrow(() -> new ResourceNotFoundException("Trajet introuvable"));

        if (Ids.same(passager, trajet.getConducteur())) {
            throw new BadRequestException("Vous ne pouvez pas réserver votre propre trajet");
        }
        if (trajet.getStatut() != TrajetStatus.DISPONIBLE) {
            throw new BadRequestException("Ce trajet n'est plus disponible");
        }

        int placesDemandees = req.place() == null ? 1 : req.place();
        if (placesDemandees < 1) {
            throw new BadRequestException("Nombre de places invalide");
        }

        if (reservationRepository.existsByUtilisateurAndTrajetAndStatutIn(passager, trajet, ACTIVE)) {
            throw new BadRequestException("Vous avez déjà une réservation active pour ce trajet");
        }

        long occupees = reservationRepository.countPlaces(trajet, ACTIVE);
        if (occupees + placesDemandees > trajet.getPlacesDisponibles()) {
            throw new BadRequestException("Plus assez de places disponibles (restantes : "
                    + (trajet.getPlacesDisponibles() - occupees) + ")");
        }

        Reservation reservation = new Reservation();
        reservation.setUtilisateur(passager);
        reservation.setTrajet(trajet);
        reservation.setPlace(placesDemandees);
        reservation.setStatut(ReservationStatus.EN_ATTENTE);
        reservationRepository.save(reservation);

        notifications.notify(trajet.getConducteur(),
                "Nouvelle demande de réservation de " + passager.getPrenom() + " " + passager.getNom()
                        + " pour votre trajet " + trajet.getDepart() + " → " + trajet.getArrivee()
                        + " (" + placesDemandees + " place(s))",
                reservation.getId(), "reservation_demande");

        return ResponseEntity.status(201).body(new ReservationDto.Created(
                "Demande de réservation envoyée avec succès", reservation.getId(), reservation.getStatut().getValue()));
    }

    // 2️⃣ Confirmer (conducteur)
    @PatchMapping("/reservation/{id}/confirmer")
    @Transactional
    public ReservationDto.StatutResponse confirm(@PathVariable Integer id) {
        Reservation reservation = find(id);
        User conducteur = currentUser.require();

        if (!Ids.same(reservation.getTrajet().getConducteur(), conducteur)) {
            throw new ForbiddenException("Accès interdit");
        }
        if (reservation.getStatut() != ReservationStatus.EN_ATTENTE) {
            throw new BadRequestException("Cette réservation ne peut pas être confirmée");
        }

        reservation.setStatut(ReservationStatus.ACCEPTEE);

        Trajet t = reservation.getTrajet();
        notifications.notify(reservation.getUtilisateur(),
                "Votre réservation pour le trajet " + t.getDepart() + " → " + t.getArrivee()
                        + " a été confirmée par " + conducteur.getPrenom(),
                reservation.getId(), "reservation_acceptee");

        return new ReservationDto.StatutResponse("Réservation confirmée", reservation.getStatut().getValue());
    }

    // 3️⃣ Annuler (conducteur ou passager)
    @PatchMapping("/reservation/{id}/annuler")
    @Transactional
    public ReservationDto.StatutResponse cancel(@PathVariable Integer id) {
        Reservation reservation = find(id);
        User me = currentUser.require();

        boolean isPassager = Ids.same(reservation.getUtilisateur(), me);
        boolean isConducteur = Ids.same(reservation.getTrajet().getConducteur(), me);
        if (!isPassager && !isConducteur) {
            throw new ForbiddenException("Accès interdit");
        }
        if (reservation.getStatut() == ReservationStatus.ANNULEE || reservation.getStatut() == ReservationStatus.TERMINEE) {
            throw new BadRequestException("Cette réservation ne peut plus être annulée");
        }

        reservation.setStatut(ReservationStatus.ANNULEE);
        Trajet t = reservation.getTrajet();
        String route = t.getDepart() + " → " + t.getArrivee();

        if (isPassager) {
            notifications.notify(t.getConducteur(),
                    me.getPrenom() + " a annulé sa réservation pour votre trajet " + route,
                    reservation.getId(), "reservation_annulee");
        } else {
            notifications.notify(reservation.getUtilisateur(),
                    "Votre demande de réservation pour le trajet " + route + " a été refusée",
                    reservation.getId(), "reservation_refusee");
        }

        return new ReservationDto.StatutResponse("Réservation annulée", reservation.getStatut().getValue());
    }

    // 4️⃣ Mes réservations (passager)
    @GetMapping("/utilisateur/reservations")
    @Transactional(readOnly = true)
    public ReservationDto.ListResponse mine() {
        List<ReservationDto.Item> data = reservationRepository
                .findByUtilisateurOrderByIdDesc(currentUser.require())
                .stream().map(ReservationDto.Item::passagerView).toList();
        return new ReservationDto.ListResponse(data, data.size());
    }

    // 5️⃣ Réservations reçues (conducteur)
    @GetMapping("/conducteur/reservations")
    @Transactional(readOnly = true)
    public ReservationDto.ListResponse forConducteur() {
        List<ReservationDto.Item> data = reservationRepository
                .findByTrajetConducteurOrderByIdDesc(currentUser.require())
                .stream().map(ReservationDto.Item::conducteurView).toList();
        return new ReservationDto.ListResponse(data, data.size());
    }

    // 6️⃣ Réservations d'un trajet précis (conducteur du trajet)
    @GetMapping("/trajet/{id}/reservations")
    @Transactional(readOnly = true)
    public ReservationDto.TrajetListResponse forTrajet(@PathVariable Integer id) {
        Trajet trajet = trajetRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Trajet introuvable"));
        if (!Ids.same(trajet.getConducteur(), currentUser.require())) {
            throw new ForbiddenException("Accès interdit");
        }
        List<ReservationDto.Item> data = reservationRepository.findByTrajetOrderByIdDesc(trajet)
                .stream().map(ReservationDto.Item::trajetView).toList();
        return new ReservationDto.TrajetListResponse(data, data.size());
    }

    private Reservation find(Integer id) {
        return reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Réservation introuvable"));
    }
}

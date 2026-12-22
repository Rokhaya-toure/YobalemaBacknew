package com.yobalema.dto;

import com.yobalema.entity.Trajet;
import com.yobalema.entity.User;
import com.yobalema.util.DateFmt;
import com.yobalema.util.Ids;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.LocalDate;
import java.time.LocalTime;

public final class TrajetDto {
    private TrajetDto() {}

    public record Request(
            @NotBlank String depart,
            @NotBlank String arrivee,
            @NotNull LocalDate date,
            @NotNull LocalTime heure,
            @NotNull Double departLat,
            @NotNull Double departLng,
            @NotNull Double arriveeLat,
            @NotNull Double arriveeLng,
            @NotNull @Positive Double prix,
            @Min(1) Integer placesDisponibles) {}

    public record Conducteur(Long id, String nom, String prenom, String photo) {
        static Conducteur from(User u) {
            return new Conducteur(Ids.of(u), u.getNom(), u.getPrenom(), u.getPhoto());
        }
    }

    public record Item(
            Integer id, String depart, String arrivee, String date, String heure,
            Double departLat, Double departLng, Double arriveeLat, Double arriveeLng,
            Double prix, Integer placesDisponibles, String statut, Conducteur conducteur) {

        public static Item from(Trajet t) {
            return new Item(t.getId(), t.getDepart(), t.getArrivee(),
                    t.getDate().toString(), DateFmt.time(t.getHeure()),
                    t.getDepartLat(), t.getDepartLng(), t.getArriveeLat(), t.getArriveeLng(),
                    t.getPrix(), t.getPlacesDisponibles(), t.getStatut().getValue(),
                    Conducteur.from(t.getConducteur()));
        }
    }
}

package com.yobalema.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.yobalema.entity.Reservation;
import com.yobalema.entity.Trajet;
import com.yobalema.entity.User;
import com.yobalema.util.DateFmt;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public final class ReservationDto {
    private ReservationDto() {}

    /** "trajet" = id du trajet (comme dans Symfony), "place" = nombre de places (1 par défaut). */
    public record CreateRequest(@NotNull Integer trajet, Integer place) {}

    public record Created(String message, Integer id, String statut) {}

    public record StatutResponse(String message, String statut) {}

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record Item(
            Integer id,
            @JsonProperty("trajet_id") Integer trajetId,
            String depart, String arrivee, String date, String heure, Double prix,
            Integer place, String statut,
            @JsonProperty("conducteur_nom") String conducteurNom,
            @JsonProperty("conducteur_prenom") String conducteurPrenom,
            @JsonProperty("passager_nom") String passagerNom,
            @JsonProperty("passager_prenom") String passagerPrenom) {

        /** Vue du passager : infos du trajet + conducteur. */
        public static Item passagerView(Reservation r) {
            Trajet t = r.getTrajet();
            User c = t.getConducteur();
            return new Item(r.getId(), t.getId(), t.getDepart(), t.getArrivee(),
                    t.getDate().toString(), DateFmt.time(t.getHeure()), t.getPrix(),
                    r.getPlace(), r.getStatut().getValue(),
                    c.getNom(), c.getPrenom(), null, null);
        }

        /** Vue du conducteur : infos du trajet + passager. */
        public static Item conducteurView(Reservation r) {
            Trajet t = r.getTrajet();
            User p = r.getUtilisateur();
            return new Item(r.getId(), t.getId(), t.getDepart(), t.getArrivee(),
                    t.getDate().toString(), DateFmt.time(t.getHeure()), t.getPrix(),
                    r.getPlace(), r.getStatut().getValue(),
                    null, null, p.getNom(), p.getPrenom());
        }

        /** Vue détaillée d'un trajet : seulement le passager. */
        public static Item trajetView(Reservation r) {
            User p = r.getUtilisateur();
            return new Item(r.getId(), null, null, null, null, null, null,
                    r.getPlace(), r.getStatut().getValue(),
                    null, null, p.getNom(), p.getPrenom());
        }
    }

    public record ListResponse(List<Item> reservations, int total) {}

    public record TrajetListResponse(
            List<Item> reservations,
            @JsonProperty("total_reservations") int totalReservations) {}
}

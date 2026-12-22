package com.yobalema.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.yobalema.entity.Avis;
import com.yobalema.util.DateFmt;
import com.yobalema.util.Ids;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public final class AvisDto {
    private AvisDto() {}

    public record Request(
            @NotNull Integer vote,
            @NotBlank @Size(max = 255) String commentaire) {}

    public record Response(
            Integer id,
            Integer vote,
            String commentaire,
            String date,
            @JsonProperty("utilisateur_id") Long utilisateurId) {

        public static Response from(Avis a) {
            return new Response(a.getId(), a.getVote(), a.getCommentaire(),
                    DateFmt.dt(a.getDate()), Ids.of(a.getUtilisateur()));
        }
    }

    public record Created(String message, Response data) {}
}

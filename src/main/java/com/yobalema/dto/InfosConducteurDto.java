package com.yobalema.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.yobalema.entity.InfosConducteur;
import com.yobalema.entity.User;
import com.yobalema.util.DateFmt;
import com.yobalema.util.Ids;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

public final class InfosConducteurDto {
    private InfosConducteurDto() {}

    public record SubmitRequest(
            @NotBlank String numeropermis,
            @NotNull LocalDate dateemission,
            @NotBlank String payededelivrance) {}

    /** Tous les champs sont optionnels pour la modification. */
    public record UpdateRequest(String numeropermis, LocalDate dateemission, String payededelivrance) {}

    public record RejectRequest(@NotBlank String motif) {}

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record UserLite(Long id, String nom, String prenom, String email, String telephone, Set<String> roles) {
        public static UserLite of(User u, boolean withRoles) {
            return new UserLite(Ids.of(u), u.getNom(), u.getPrenom(), u.getEmail(), u.getTelephone(),
                    withRoles ? u.getRoles() : null);
        }
    }

    @Builder
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record Item(
            Integer id,
            String numeropermis,
            String dateemission,
            String payededelivrance,
            String statut,
            @JsonProperty("statut_label") String statutLabel,
            @JsonProperty("created_at") String createdAt,
            @JsonProperty("updated_at") String updatedAt,
            @JsonProperty("date_validation") String dateValidation,
            @JsonProperty("motif_rejet") String motifRejet,
            UserLite utilisateur,
            @JsonProperty("valide_par") UserLite validePar,
            @JsonProperty("has_demande") Boolean hasDemande,
            String message) {}

    public static Item of(InfosConducteur d, boolean withUser, boolean withRoles) {
        return Item.builder()
                .id(d.getId())
                .numeropermis(d.getNumeropermis())
                .dateemission(d.getDateemission().toString())
                .payededelivrance(d.getPayededelivrance())
                .statut(d.getStatut().getValue())
                .statutLabel(d.getStatut().getLabel())
                .createdAt(DateFmt.dt(d.getCreatedAt()))
                .updatedAt(DateFmt.dt(d.getUpdatedAt()))
                .dateValidation(DateFmt.dt(d.getDateValidation()))
                .motifRejet(d.getMotifRejet())
                .utilisateur(withUser ? UserLite.of(d.getUtilisateur(), withRoles) : null)
                .validePar(d.getValidePar() == null ? null : UserLite.of(d.getValidePar(), false))
                .build();
    }

    public record Submitted(String message, @JsonProperty("infos_conducteur") Item infosConducteur) {}

    public record Action(String message, Item demande) {}

    public record ListResponse(int total, List<Item> demandes) {}
}

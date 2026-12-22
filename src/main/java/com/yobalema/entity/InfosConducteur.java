package com.yobalema.entity;

import com.yobalema.enums.ValidationStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter @Setter
@Entity
@Table(name = "infos_conducteur")
public class InfosConducteur {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false)
    private String numeropermis;

    @Column(nullable = false)
    private LocalDate dateemission;

    @Column(nullable = false)
    private String payededelivrance;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "utilisateur_id", nullable = false, unique = true)
    private User utilisateur;

    @Convert(converter = ValidationStatus.Conv.class)
    @Column(name = "statut", nullable = false)
    private ValidationStatus statut = ValidationStatus.EN_ATTENTE;

    @Column(name = "date_validation")
    private LocalDateTime dateValidation;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "valide_par_id")
    private User validePar;

    @Column(name = "motif_rejet", columnDefinition = "text")
    private String motifRejet;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    void prePersist() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    void preUpdate() { updatedAt = LocalDateTime.now(); }

    public boolean isEnAttente() { return statut == ValidationStatus.EN_ATTENTE; }
    public boolean isValide()    { return statut == ValidationStatus.VALIDE; }
    public boolean isRejete()    { return statut == ValidationStatus.REJETE; }
}
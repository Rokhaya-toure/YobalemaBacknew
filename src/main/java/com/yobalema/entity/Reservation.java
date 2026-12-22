package com.yobalema.entity;

import com.yobalema.enums.ReservationStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter @Setter
@Entity
@Table(name = "reservation")
public class Reservation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "utilisateur_id")
    private User utilisateur;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "trajet_id")
    private Trajet trajet;

    @Column(nullable = false)
    private Integer place;

    @Convert(converter = ReservationStatus.Conv.class)
    @Column(name = "statut", length = 50, nullable = false)
    private ReservationStatus statut = ReservationStatus.EN_ATTENTE;
}
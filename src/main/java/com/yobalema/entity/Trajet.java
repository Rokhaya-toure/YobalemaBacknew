package com.yobalema.entity;

import com.yobalema.enums.TrajetStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalTime;

@Getter @Setter
@Entity
@Table(name = "trajet")
public class Trajet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false)
    private String depart;

    @Column(nullable = false)
    private String arrivee;

    @Column(nullable = false)
    private LocalDate date;

    @Column(nullable = false)
    private LocalTime heure;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "conducteur_id", nullable = false)
    private User conducteur;

    @Column(name = "depart_lat", nullable = false)
    private Double departLat;

    @Column(name = "depart_lng", nullable = false)
    private Double departLng;

    @Column(name = "arrivee_lat", nullable = false)
    private Double arriveeLat;

    @Column(name = "arrivee_lng", nullable = false)
    private Double arriveeLng;

    @Column(nullable = false)
    private Double prix;

    @Column(name = "places_disponibles", nullable = false)
    private Integer placesDisponibles = 4;

    @Convert(converter = TrajetStatus.Conv.class)
    @Column(name = "statut", length = 50, nullable = false)
    private TrajetStatus statut = TrajetStatus.DISPONIBLE;
}
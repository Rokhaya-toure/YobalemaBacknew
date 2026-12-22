package com.yobalema.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "users")
@Getter @Setter @NoArgsConstructor
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false) private String nom;
    @Column(nullable = false) private String prenom;
    @Column(nullable = false, unique = true) private String email;
    @Column(nullable = false) private String password;
    private String telephone;
    @Column
    private String photo;

//    Avec @ElementCollection, Hibernate crée automatiquement une petite table (user_roles ou user_roles selon ton nommage) avec deux colonnes : user_id et role. Il n’y a pas de classe Role, pas de table role à part. Vérifie dans ta classe User : si tu vois @ElementCollection, c’est ça.

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "user_roles", joinColumns = @JoinColumn(name = "user_id"))
    @Column(name = "role")
    private Set<String> roles = new HashSet<>();

    private boolean actif = true;
    private LocalDateTime dateInscription = LocalDateTime.now();
}

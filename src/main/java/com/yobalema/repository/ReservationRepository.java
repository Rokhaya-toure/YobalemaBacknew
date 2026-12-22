package com.yobalema.repository;

import com.yobalema.entity.Reservation;
import com.yobalema.entity.Trajet;
import com.yobalema.entity.User;
import com.yobalema.enums.ReservationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface ReservationRepository extends JpaRepository<Reservation, Integer> {

    List<Reservation> findByUtilisateurOrderByIdDesc(User utilisateur);

    List<Reservation> findByTrajetConducteurOrderByIdDesc(User conducteur);

    List<Reservation> findByTrajetOrderByIdDesc(Trajet trajet);

    boolean existsByUtilisateurAndTrajetAndStatutIn(User utilisateur, Trajet trajet, Collection<ReservationStatus> statuts);

    @Query("select coalesce(sum(r.place), 0) from Reservation r where r.trajet = :trajet and r.statut in :statuts")
    long countPlaces(@Param("trajet") Trajet trajet, @Param("statuts") Collection<ReservationStatus> statuts);
}

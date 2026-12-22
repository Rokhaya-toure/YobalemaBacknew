package com.yobalema.repository;

import com.yobalema.entity.Trajet;
import com.yobalema.entity.User;
import com.yobalema.enums.TrajetStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface TrajetRepository extends JpaRepository<Trajet, Integer> {

    List<Trajet> findByConducteurOrderByDateDescHeureDesc(User conducteur);

    /** depart et arrivee ne doivent jamais être null (passer "" pour ne pas filtrer). */
    @Query("""
            select t from Trajet t
            where t.statut = :statut and t.date >= :today
              and lower(t.depart) like lower(concat('%', :depart, '%'))
              and lower(t.arrivee) like lower(concat('%', :arrivee, '%'))
            order by t.date asc, t.heure asc
            """)
    List<Trajet> search(@Param("statut") TrajetStatus statut,
                        @Param("today") LocalDate today,
                        @Param("depart") String depart,
                        @Param("arrivee") String arrivee);
}

package com.yobalema.repository;

import com.yobalema.entity.InfosConducteur;
import com.yobalema.entity.User;
import com.yobalema.enums.ValidationStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface InfosConducteurRepository extends JpaRepository<InfosConducteur, Integer> {

    Optional<InfosConducteur> findByUtilisateur(User utilisateur);

    List<InfosConducteur> findAllByOrderByCreatedAtDesc();

    List<InfosConducteur> findByStatutOrderByCreatedAtDesc(ValidationStatus statut);
}

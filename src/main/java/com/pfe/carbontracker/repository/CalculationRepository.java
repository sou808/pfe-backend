package com.pfe.carbontracker.repository;

import com.pfe.carbontracker.model.Calculation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
 
public interface CalculationRepository extends JpaRepository<Calculation, Long> {
 
    // Historique paginé d'un utilisateur, du plus récent au plus ancien
    Page<Calculation> findByUserIdOrderByCalculatedAtDesc(Long userId, Pageable pageable);
 
    // Somme totale des émissions d'un utilisateur
    @Query("SELECT COALESCE(SUM(c.total), 0) FROM Calculation c WHERE c.userId = :userId")
    Double sumTotalByUserId(Long userId);
 
    // Nombre de bilans d'un utilisateur
    long countByUserId(Long userId);
 
    // Vérification que le calcul appartient bien à l'utilisateur (sécurité)
    boolean existsByIdAndUserId(Long id, Long userId);
}
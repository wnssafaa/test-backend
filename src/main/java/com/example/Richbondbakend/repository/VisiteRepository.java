package com.example.Richbondbakend.repository;

import com.example.Richbondbakend.entity.Visit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface VisiteRepository extends JpaRepository<Visit,Long> {
    Optional<Visit> findByPlanningId(Long planningId);

    // ✅ CORRECTION: Charger seulement la visite de base, les collections seront chargées séparément
    @Query("SELECT DISTINCT v FROM Visit v " +
            "WHERE v.planning.id = :planningId")
    Optional<Visit> findVisitWithDetailsByPlanningId(@Param("planningId") Long planningId);
    
    @Query("SELECT DISTINCT v FROM Visit v " +
            "WHERE v.id = :visitId")
    Optional<Visit> findVisitWithDetailsById(@Param("visitId") Long visitId);
    
    // Méthodes pour charger les collections séparément si nécessaire
    @Query("SELECT DISTINCT v FROM Visit v " +
            "LEFT JOIN FETCH v.visitProduits vp " +
            "LEFT JOIN FETCH vp.produit " +
            "WHERE v.id = :visitId")
    Optional<Visit> findVisitWithProduits(@Param("visitId") Long visitId);
    
    @Query("SELECT DISTINCT v FROM Visit v " +
            "LEFT JOIN FETCH v.images " +
            "WHERE v.id = :visitId")
    Optional<Visit> findVisitWithImages(@Param("visitId") Long visitId);

    /**
     * ✅ NOUVEAU : Récupérer toutes les visites d'un magasin
     * Retourne la liste des visites avec leur planification
     */
    @Query("SELECT DISTINCT v FROM Visit v " +
            "JOIN v.planning p " +
            "WHERE p.magasin.id = :magasinId " +
            "ORDER BY v.heureArrivee DESC")
    List<Visit> findByMagasinId(@Param("magasinId") Long magasinId);

    /**
     * ✅ NOUVEAU : Récupérer toutes les visites d'un magasin avec les détails des produits
     */
    @Query("SELECT DISTINCT v FROM Visit v " +
            "LEFT JOIN FETCH v.visitProduits vp " +
            "LEFT JOIN FETCH vp.produit " +
            "JOIN v.planning p " +
            "WHERE p.magasin.id = :magasinId " +
            "ORDER BY v.heureArrivee DESC")
    List<Visit> findByMagasinIdWithProduits(@Param("magasinId") Long magasinId);

}

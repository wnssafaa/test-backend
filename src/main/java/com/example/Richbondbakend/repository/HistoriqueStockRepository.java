package com.example.Richbondbakend.repository;

import com.example.Richbondbakend.entity.HistoriqueStock;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface HistoriqueStockRepository extends JpaRepository<HistoriqueStock, Long> {

    /**
     * Trouve l'historique d'un produit dans un magasin
     */
    List<HistoriqueStock> findByProduitIdAndMagasinIdOrderByDateCaptureDesc(Long produitId, Long magasinId);

    /**
     * Trouve l'historique d'un magasin
     */
    List<HistoriqueStock> findByMagasinIdOrderByDateCaptureDesc(Long magasinId);

    /**
     * Trouve l'historique d'un produit (tous magasins)
     */
    List<HistoriqueStock> findByProduitIdOrderByDateCaptureDesc(Long produitId);

    /**
     * Trouve l'historique par période pour un magasin
     */
    List<HistoriqueStock> findByMagasinIdAndDateCaptureBetweenOrderByDateCaptureDesc(
            Long magasinId, LocalDateTime debut, LocalDateTime fin);

    /**
     * Trouve l'historique par période pour un produit dans un magasin
     */
    List<HistoriqueStock> findByProduitIdAndMagasinIdAndDateCaptureBetweenOrderByDateCaptureDesc(
            Long produitId, Long magasinId, LocalDateTime debut, LocalDateTime fin);

    /**
     * Trouve la dernière capture pour un produit dans un magasin
     */
    Optional<HistoriqueStock> findFirstByProduitIdAndMagasinIdOrderByDateCaptureDesc(
            Long produitId, Long magasinId);

    /**
     * Compte le nombre de captures pour un magasin
     */
    Long countByMagasinId(Long magasinId);

    /**
     * Trouve l'historique d'une visite
     */
    List<HistoriqueStock> findByVisitId(Long visitId);

    /**
     * Trouve l'historique par semaine (7 derniers jours)
     */
    @Query("SELECT h FROM HistoriqueStock h WHERE h.magasin.id = :magasinId " +
           "AND h.dateCapture >= :dateDebut ORDER BY h.dateCapture DESC")
    List<HistoriqueStock> findHistoriqueSemaine(@Param("magasinId") Long magasinId, 
                                                 @Param("dateDebut") LocalDateTime dateDebut);

    /**
     * Calcule la variation moyenne du stock sur une période
     */
    @Query("SELECT AVG(h.variation) FROM HistoriqueStock h " +
           "WHERE h.magasin.id = :magasinId AND h.dateCapture BETWEEN :debut AND :fin " +
           "AND h.variation IS NOT NULL")
    Double calculerVariationMoyenne(@Param("magasinId") Long magasinId, 
                                    @Param("debut") LocalDateTime debut, 
                                    @Param("fin") LocalDateTime fin);

    /**
     * Supprime l'historique d'un produit
     */
    void deleteByProduitId(Long produitId);

    /**
     * Supprime l'historique d'un magasin
     */
    void deleteByMagasinId(Long magasinId);
}


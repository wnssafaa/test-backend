package com.example.Richbondbakend.repository;

import com.example.Richbondbakend.entity.StockMagasin;
import com.example.Richbondbakend.entity.StatutStock;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface StockMagasinRepository extends JpaRepository<StockMagasin, Long> {

    /**
     * Trouve le stock d'un produit spécifique dans un magasin spécifique
     */
    Optional<StockMagasin> findByProduitIdAndMagasinId(Long produitId, Long magasinId);

    /**
     * Trouve tous les stocks d'un magasin
     */
    List<StockMagasin> findByMagasinId(Long magasinId);

    /**
     * Trouve tous les stocks d'un produit (dans tous les magasins)
     */
    List<StockMagasin> findByProduitId(Long produitId);

    /**
     * Trouve tous les stocks avec un statut spécifique
     */
    List<StockMagasin> findByStatut(StatutStock statut);

    /**
     * Trouve tous les stocks en rupture
     */
    @Query("SELECT s FROM StockMagasin s WHERE s.quantite = 0")
    List<StockMagasin> findRuptures();

    /**
     * Trouve tous les stocks bas (quantité < 5)
     */
    @Query("SELECT s FROM StockMagasin s WHERE s.quantite > 0 AND s.quantite < 5")
    List<StockMagasin> findStocksBas();

    /**
     * Trouve les stocks d'un magasin avec un statut spécifique
     */
    List<StockMagasin> findByMagasinIdAndStatut(Long magasinId, StatutStock statut);

    /**
     * Trouve les stocks d'un produit avec un statut spécifique
     */
    List<StockMagasin> findByProduitIdAndStatut(Long produitId, StatutStock statut);

    /**
     * Trouve les stocks mis à jour après une date donnée
     */
    List<StockMagasin> findByDerniereMiseAJourAfter(LocalDateTime date);

    /**
     * Trouve les stocks d'un magasin mis à jour après une date donnée
     */
    List<StockMagasin> findByMagasinIdAndDerniereMiseAJourAfter(Long magasinId, LocalDateTime date);

    /**
     * Compte le nombre de produits en stock dans un magasin
     */
    @Query("SELECT COUNT(s) FROM StockMagasin s WHERE s.magasin.id = :magasinId AND s.quantite > 0")
    Long countProduitsEnStockByMagasin(@Param("magasinId") Long magasinId);

    /**
     * Compte le nombre de produits en rupture dans un magasin
     */
    @Query("SELECT COUNT(s) FROM StockMagasin s WHERE s.magasin.id = :magasinId AND s.quantite = 0")
    Long countRupturesByMagasin(@Param("magasinId") Long magasinId);

    /**
     * Trouve tous les stocks avec prix promotionnel actif
     */
    @Query("SELECT s FROM StockMagasin s WHERE s.prixPromotionnel IS NOT NULL")
    List<StockMagasin> findProduitsEnPromotion();

    /**
     * Trouve tous les stocks avec prix promotionnel dans un magasin
     */
    @Query("SELECT s FROM StockMagasin s WHERE s.magasin.id = :magasinId AND s.prixPromotionnel IS NOT NULL")
    List<StockMagasin> findProduitsEnPromotionByMagasin(@Param("magasinId") Long magasinId);

    /**
     * Supprime les stocks d'un produit
     */
    void deleteByProduitId(Long produitId);

    /**
     * Supprime les stocks d'un magasin
     */
    void deleteByMagasinId(Long magasinId);

    /**
     * Vérifie si un stock existe pour un produit et un magasin
     */
    boolean existsByProduitIdAndMagasinId(Long produitId, Long magasinId);

    /**
     * Calcule le stock total d'un magasin (somme de toutes les quantités)
     */
    @Query("SELECT COALESCE(SUM(s.quantite), 0) FROM StockMagasin s WHERE s.magasin.id = :magasinId")
    Integer calculerStockTotalMagasin(@Param("magasinId") Long magasinId);

    /**
     * Calcule le stock total de tous les magasins
     */
    @Query("SELECT COALESCE(SUM(s.quantite), 0) FROM StockMagasin s")
    Integer calculerStockTotalGlobal();

    /**
     * Calcule le stock total d'un produit dans tous les magasins
     */
    @Query("SELECT COALESCE(SUM(s.quantite), 0) FROM StockMagasin s WHERE s.produit.id = :produitId")
    Integer calculerStockTotalProduit(@Param("produitId") Long produitId);

    /**
     * Compte le nombre de magasins qui ont un produit en stock (quantité > 0)
     */
    @Query("SELECT COUNT(s) FROM StockMagasin s WHERE s.produit.id = :produitId AND s.quantite > 0")
    Integer compterMagasinsAvecStockProduit(@Param("produitId") Long produitId);

    /**
     * Compte le nombre de magasins en rupture pour un produit (quantité = 0)
     */
    @Query("SELECT COUNT(s) FROM StockMagasin s WHERE s.produit.id = :produitId AND s.quantite = 0")
    Integer compterMagasinsEnRuptureProduit(@Param("produitId") Long produitId);

    /**
     * Compte le nombre total de magasins qui référencent un produit
     */
    @Query("SELECT COUNT(s) FROM StockMagasin s WHERE s.produit.id = :produitId")
    Integer compterTotalMagasinsProduit(@Param("produitId") Long produitId);
}


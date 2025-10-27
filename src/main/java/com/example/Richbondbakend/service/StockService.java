package com.example.Richbondbakend.service;

import com.example.Richbondbakend.dto.ProduitStockInfoDTO;
import com.example.Richbondbakend.dto.StockMagasinDTO;
import com.example.Richbondbakend.dto.StockStatistiquesDTO;
import com.example.Richbondbakend.entity.StockMagasin;
import com.example.Richbondbakend.entity.StatutStock;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Interface du service de gestion de stock
 */
public interface StockService {

    /**
     * Obtenir le stock d'un produit dans un magasin
     */
    StockMagasinDTO getStockByProduitAndMagasin(Long produitId, Long magasinId);

    /**
     * Obtenir tous les stocks d'un magasin
     */
    List<StockMagasinDTO> getStocksByMagasin(Long magasinId);

    /**
     * Obtenir tous les stocks d'un produit (dans tous les magasins)
     */
    List<StockMagasinDTO> getStocksByProduit(Long produitId);

    /**
     * Obtenir les statistiques de stock d'un magasin
     */
    StockStatistiquesDTO getStatistiquesByMagasin(Long magasinId);

    /**
     * Obtenir tous les stocks en rupture
     */
    List<StockMagasinDTO> getStocksEnRupture();

    /**
     * Obtenir tous les stocks bas
     */
    List<StockMagasinDTO> getStocksBas();

    /**
     * Obtenir les stocks en rupture d'un magasin
     */
    List<StockMagasinDTO> getStocksEnRuptureByMagasin(Long magasinId);

    /**
     * Obtenir les stocks bas d'un magasin
     */
    List<StockMagasinDTO> getStocksBasByMagasin(Long magasinId);

    /**
     * Obtenir tous les produits en promotion
     */
    List<StockMagasinDTO> getProduitsEnPromotion();

    /**
     * Obtenir les produits en promotion dans un magasin
     */
    List<StockMagasinDTO> getProduitsEnPromotionByMagasin(Long magasinId);

    /**
     * Mettre à jour ou créer le stock d'un produit dans un magasin à partir d'une visite
     */
    StockMagasin mettreAJourStockDepuisVisite(Long produitId, Long magasinId, 
                                               Integer quantite, Integer facing, 
                                               Double prixPromotionnel, Double prixNouveaute, 
                                               Long visiteId);

    /**
     * Obtenir les stocks mis à jour après une date
     */
    List<StockMagasinDTO> getStocksMisAJourApres(LocalDateTime date);

    /**
     * Obtenir tous les stocks
     */
    List<StockMagasinDTO> getAllStocks();

    /**
     * Supprimer le stock d'un produit dans un magasin
     */
    void deleteStock(Long stockId);

    /**
     * Calculer le stock total d'un magasin (somme de toutes les quantités)
     */
    Integer calculerStockTotalMagasin(Long magasinId);

    /**
     * Calculer le stock total global (tous magasins confondus)
     */
    Integer calculerStockTotalGlobal();

    /**
     * Obtenir les informations de stock d'un produit (stock total, nombre de magasins, etc.)
     */
    ProduitStockInfoDTO getInfoStockProduit(Long produitId);

    /**
     * Calculer le stock total d'un produit dans tous les magasins
     */
    Integer calculerStockTotalProduit(Long produitId);

    /**
     * Compter le nombre de magasins qui ont un produit en stock
     */
    Integer compterMagasinsAvecStockProduit(Long produitId);
}


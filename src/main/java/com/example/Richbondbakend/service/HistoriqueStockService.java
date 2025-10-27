package com.example.Richbondbakend.service;

import com.example.Richbondbakend.dto.HistoriqueStockDTO;
import com.example.Richbondbakend.dto.RapportStockDTO;
import com.example.Richbondbakend.entity.HistoriqueStock;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Interface du service de gestion de l'historique de stock
 */
public interface HistoriqueStockService {

    /**
     * Capture le stock actuel (appelé lors d'une visite)
     */
    HistoriqueStock capturerStock(Long produitId, Long magasinId, Long visitId,
                                  Integer quantite, Integer facing,
                                  Double prixPromotionnel, Double prixNouveaute);

    /**
     * Obtenir l'historique d'un produit dans un magasin
     */
    List<HistoriqueStockDTO> getHistorique(Long produitId, Long magasinId);

    /**
     * Obtenir l'historique d'un magasin sur une période
     */
    List<HistoriqueStockDTO> getHistoriqueMagasinPeriode(Long magasinId, 
                                                          LocalDateTime debut, 
                                                          LocalDateTime fin);

    /**
     * Générer un rapport hebdomadaire pour un magasin
     */
    RapportStockDTO genererRapportHebdomadaire(Long magasinId);

    /**
     * Générer un rapport mensuel pour un magasin
     */
    RapportStockDTO genererRapportMensuel(Long magasinId);

    /**
     * Générer un rapport personnalisé
     */
    RapportStockDTO genererRapportPersonnalise(Long magasinId, 
                                                LocalDateTime debut, 
                                                LocalDateTime fin);

    /**
     * Obtenir l'historique de la semaine en cours
     */
    List<HistoriqueStockDTO> getHistoriqueSemaine(Long magasinId);

    /**
     * Obtenir l'historique d'une visite
     */
    List<HistoriqueStockDTO> getHistoriqueVisite(Long visitId);
}


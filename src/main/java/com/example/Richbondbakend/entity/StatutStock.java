package com.example.Richbondbakend.entity;

/**
 * Énumération représentant le statut du stock d'un produit
 */
public enum StatutStock {
    /**
     * Produit disponible en stock (quantité >= 5)
     */
    DISPONIBLE,
    
    /**
     * Stock bas (quantité < 5 mais > 0)
     */
    STOCK_BAS,
    
    /**
     * Rupture de stock (quantité = 0)
     */
    RUPTURE,
    
    /**
     * Stock non vérifié (aucune visite récente)
     */
    NON_VERIFIE
}


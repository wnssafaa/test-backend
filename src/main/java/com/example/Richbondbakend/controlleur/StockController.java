package com.example.Richbondbakend.controlleur;

import com.example.Richbondbakend.dto.ProduitStockInfoDTO;
import com.example.Richbondbakend.dto.StockMagasinDTO;
import com.example.Richbondbakend.dto.StockStatistiquesDTO;
import com.example.Richbondbakend.service.StockService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;


@RestController
@RequestMapping("/api/stocks")

public class StockController {

    @Autowired
    private StockService stockService;

    /**
     * Obtenir tous les stocks
     * GET /api/stocks
     */
    @GetMapping
    public ResponseEntity<List<StockMagasinDTO>> getAllStocks() {
        List<StockMagasinDTO> stocks = stockService.getAllStocks();
        return ResponseEntity.ok(stocks);
    }

    /**
     * Obtenir le stock d'un produit dans un magasin
     * GET /api/stocks/produit/{produitId}/magasin/{magasinId}
     */
    @GetMapping("/produit/{produitId}/magasin/{magasinId}")
    public ResponseEntity<StockMagasinDTO> getStockByProduitAndMagasin(
            @PathVariable Long produitId,
            @PathVariable Long magasinId) {
        StockMagasinDTO stock = stockService.getStockByProduitAndMagasin(produitId, magasinId);
        if (stock != null) {
            return ResponseEntity.ok(stock);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Obtenir tous les stocks d'un magasin
     * GET /api/stocks/magasin/{magasinId}
     */
    @GetMapping("/magasin/{magasinId}")
    public ResponseEntity<List<StockMagasinDTO>> getStocksByMagasin(@PathVariable Long magasinId) {
        List<StockMagasinDTO> stocks = stockService.getStocksByMagasin(magasinId);
        return ResponseEntity.ok(stocks);
    }

    /**
     * Obtenir tous les stocks d'un produit (dans tous les magasins)
     * GET /api/stocks/produit/{produitId}
     */
    @GetMapping("/produit/{produitId}")
    public ResponseEntity<List<StockMagasinDTO>> getStocksByProduit(@PathVariable Long produitId) {
        List<StockMagasinDTO> stocks = stockService.getStocksByProduit(produitId);
        return ResponseEntity.ok(stocks);
    }

    /**
     * Obtenir les statistiques de stock d'un magasin
     * GET /api/stocks/magasin/{magasinId}/statistiques
     */
    @GetMapping("/magasin/{magasinId}/statistiques")
    public ResponseEntity<StockStatistiquesDTO> getStatistiquesByMagasin(@PathVariable Long magasinId) {
        StockStatistiquesDTO stats = stockService.getStatistiquesByMagasin(magasinId);
        return ResponseEntity.ok(stats);
    }

    /**
     * Obtenir tous les stocks en rupture
     * GET /api/stocks/ruptures
     */
    @GetMapping("/ruptures")
    public ResponseEntity<List<StockMagasinDTO>> getStocksEnRupture() {
        List<StockMagasinDTO> stocks = stockService.getStocksEnRupture();
        return ResponseEntity.ok(stocks);
    }

    /**
     * Obtenir tous les stocks bas
     * GET /api/stocks/stocks-bas
     */
    @GetMapping("/stocks-bas")
    public ResponseEntity<List<StockMagasinDTO>> getStocksBas() {
        List<StockMagasinDTO> stocks = stockService.getStocksBas();
        return ResponseEntity.ok(stocks);
    }

    /**
     * Obtenir les stocks en rupture d'un magasin
     * GET /api/stocks/magasin/{magasinId}/ruptures
     */
    @GetMapping("/magasin/{magasinId}/ruptures")
    public ResponseEntity<List<StockMagasinDTO>> getStocksEnRuptureByMagasin(@PathVariable Long magasinId) {
        List<StockMagasinDTO> stocks = stockService.getStocksEnRuptureByMagasin(magasinId);
        return ResponseEntity.ok(stocks);
    }

    /**
     * Obtenir les stocks bas d'un magasin
     * GET /api/stocks/magasin/{magasinId}/stocks-bas
     */
    @GetMapping("/magasin/{magasinId}/stocks-bas")
    public ResponseEntity<List<StockMagasinDTO>> getStocksBasByMagasin(@PathVariable Long magasinId) {
        List<StockMagasinDTO> stocks = stockService.getStocksBasByMagasin(magasinId);
        return ResponseEntity.ok(stocks);
    }

    /**
     * Obtenir tous les produits en promotion
     * GET /api/stocks/promotions
     */
    @GetMapping("/promotions")
    public ResponseEntity<List<StockMagasinDTO>> getProduitsEnPromotion() {
        List<StockMagasinDTO> stocks = stockService.getProduitsEnPromotion();
        return ResponseEntity.ok(stocks);
    }

    /**
     * Obtenir les produits en promotion dans un magasin
     * GET /api/stocks/magasin/{magasinId}/promotions
     */
    @GetMapping("/magasin/{magasinId}/promotions")
    public ResponseEntity<List<StockMagasinDTO>> getProduitsEnPromotionByMagasin(@PathVariable Long magasinId) {
        List<StockMagasinDTO> stocks = stockService.getProduitsEnPromotionByMagasin(magasinId);
        return ResponseEntity.ok(stocks);
    }

    /**
     * Obtenir les stocks mis à jour après une date
     * GET /api/stocks/mis-a-jour-apres?date=2024-10-01T00:00:00
     */
    @GetMapping("/mis-a-jour-apres")
    public ResponseEntity<List<StockMagasinDTO>> getStocksMisAJourApres(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime date) {
        List<StockMagasinDTO> stocks = stockService.getStocksMisAJourApres(date);
        return ResponseEntity.ok(stocks);
    }

    /**
     * Supprimer un stock
     * DELETE /api/stocks/{id}
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteStock(@PathVariable Long id) {
        stockService.deleteStock(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Calculer le stock total d'un magasin
     * GET /api/stocks/magasin/{magasinId}/total
     */
    @GetMapping("/magasin/{magasinId}/total")
    public ResponseEntity<Integer> getStockTotalMagasin(@PathVariable Long magasinId) {
        Integer stockTotal = stockService.calculerStockTotalMagasin(magasinId);
        return ResponseEntity.ok(stockTotal);
    }

    /**
     * Calculer le stock total global (tous magasins)
     * GET /api/stocks/total-global
     */
    @GetMapping("/total-global")
    public ResponseEntity<Integer> getStockTotalGlobal() {
        Integer stockTotal = stockService.calculerStockTotalGlobal();
        return ResponseEntity.ok(stockTotal);
    }

    /**
     * Obtenir les informations de stock d'un produit
     * GET /api/stocks/produit/{produitId}/info
     */
    @GetMapping("/produit/{produitId}/info")
    public ResponseEntity<ProduitStockInfoDTO> getInfoStockProduit(@PathVariable Long produitId) {
        ProduitStockInfoDTO info = stockService.getInfoStockProduit(produitId);
        return ResponseEntity.ok(info);
    }

    /**
     * Calculer le stock total d'un produit (tous magasins)
     * GET /api/stocks/produit/{produitId}/total
     */
    @GetMapping("/produit/{produitId}/total")
    public ResponseEntity<Integer> getStockTotalProduit(@PathVariable Long produitId) {
        Integer stockTotal = stockService.calculerStockTotalProduit(produitId);
        return ResponseEntity.ok(stockTotal);
    }

    /**
     * Compter le nombre de magasins qui ont un produit en stock
     * GET /api/stocks/produit/{produitId}/nombre-magasins
     */
    @GetMapping("/produit/{produitId}/nombre-magasins")
    public ResponseEntity<Integer> getNombreMagasinsAvecProduit(@PathVariable Long produitId) {
        Integer nombreMagasins = stockService.compterMagasinsAvecStockProduit(produitId);
        return ResponseEntity.ok(nombreMagasins);
    }
}


package com.example.Richbondbakend.controlleur;

import com.example.Richbondbakend.dto.HistoriqueStockDTO;
import com.example.Richbondbakend.dto.RapportStockDTO;
import com.example.Richbondbakend.service.HistoriqueStockService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Contrôleur REST pour les rapports et l'historique de stock
 */
@RestController
@RequestMapping("/api/rapports-stock")

public class RapportStockController {

    @Autowired
    private HistoriqueStockService historiqueStockService;

    /**
     * Générer un rapport hebdomadaire pour un magasin
     * GET /api/rapports-stock/magasin/{magasinId}/hebdomadaire
     */
    @GetMapping("/magasin/{magasinId}/hebdomadaire")
    public ResponseEntity<RapportStockDTO> genererRapportHebdomadaire(@PathVariable Long magasinId) {
        RapportStockDTO rapport = historiqueStockService.genererRapportHebdomadaire(magasinId);
        return ResponseEntity.ok(rapport);
    }

    /**
     * Générer un rapport mensuel pour un magasin
     * GET /api/rapports-stock/magasin/{magasinId}/mensuel
     */
    @GetMapping("/magasin/{magasinId}/mensuel")
    public ResponseEntity<RapportStockDTO> genererRapportMensuel(@PathVariable Long magasinId) {
        RapportStockDTO rapport = historiqueStockService.genererRapportMensuel(magasinId);
        return ResponseEntity.ok(rapport);
    }

    /**
     * Générer un rapport personnalisé pour un magasin
     * GET /api/rapports-stock/magasin/{magasinId}/personnalise?debut=...&fin=...
     */
    @GetMapping("/magasin/{magasinId}/personnalise")
    public ResponseEntity<RapportStockDTO> genererRapportPersonnalise(
            @PathVariable Long magasinId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime debut,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fin) {
        RapportStockDTO rapport = historiqueStockService.genererRapportPersonnalise(magasinId, debut, fin);
        return ResponseEntity.ok(rapport);
    }

    /**
     * Obtenir l'historique d'un produit dans un magasin
     * GET /api/rapports-stock/historique/produit/{produitId}/magasin/{magasinId}
     */
    @GetMapping("/historique/produit/{produitId}/magasin/{magasinId}")
    public ResponseEntity<List<HistoriqueStockDTO>> getHistoriqueProduitMagasin(
            @PathVariable Long produitId,
            @PathVariable Long magasinId) {
        List<HistoriqueStockDTO> historique = historiqueStockService.getHistorique(produitId, magasinId);
        return ResponseEntity.ok(historique);
    }

    /**
     * Obtenir l'historique d'un magasin sur une période
     * GET /api/rapports-stock/historique/magasin/{magasinId}?debut=...&fin=...
     */
    @GetMapping("/historique/magasin/{magasinId}")
    public ResponseEntity<List<HistoriqueStockDTO>> getHistoriqueMagasinPeriode(
            @PathVariable Long magasinId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime debut,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fin) {
        List<HistoriqueStockDTO> historique = historiqueStockService.getHistoriqueMagasinPeriode(magasinId, debut, fin);
        return ResponseEntity.ok(historique);
    }

    /**
     * Obtenir l'historique de la semaine en cours pour un magasin
     * GET /api/rapports-stock/historique/magasin/{magasinId}/semaine
     */
    @GetMapping("/historique/magasin/{magasinId}/semaine")
    public ResponseEntity<List<HistoriqueStockDTO>> getHistoriqueSemaine(@PathVariable Long magasinId) {
        List<HistoriqueStockDTO> historique = historiqueStockService.getHistoriqueSemaine(magasinId);
        return ResponseEntity.ok(historique);
    }

    /**
     * Obtenir l'historique d'une visite
     * GET /api/rapports-stock/historique/visite/{visitId}
     */
    @GetMapping("/historique/visite/{visitId}")
    public ResponseEntity<List<HistoriqueStockDTO>> getHistoriqueVisite(@PathVariable Long visitId) {
        List<HistoriqueStockDTO> historique = historiqueStockService.getHistoriqueVisite(visitId);
        return ResponseEntity.ok(historique);
    }
}


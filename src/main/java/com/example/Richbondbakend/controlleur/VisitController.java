package com.example.Richbondbakend.controlleur;

import com.example.Richbondbakend.dto.VisitDTO;
import com.example.Richbondbakend.entity.Visit;
import com.example.Richbondbakend.service.VisitService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/visits")
public class VisitController {

    private final VisitService visitService;

    @Autowired
    public VisitController(VisitService visitService) {
        this.visitService = visitService;
    }


    @PostMapping
    public ResponseEntity<Visit> createVisit(@RequestBody VisitDTO visitDTO) {
        Visit createdVisit = visitService.createVisit(visitDTO);
        return ResponseEntity.ok(createdVisit);
    }


    @GetMapping
    public ResponseEntity<List<Visit>> getAllVisits() {
        List<Visit> visits = visitService.getAllVisits();
        return ResponseEntity.ok(visits);
    }


    @GetMapping("/{id}")
    public ResponseEntity<Visit> getVisitById(@PathVariable Long id) {
        Visit visit = visitService.getVisitById(id);
        return ResponseEntity.ok(visit);
    }


    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteVisit(@PathVariable Long id) {
        visitService.deleteVisit(id);
        return ResponseEntity.noContent().build();
    }
    @PutMapping("/{id}")
    public ResponseEntity<Visit> updateVisit(@PathVariable Long id, @RequestBody VisitDTO visitDTO) {
        Visit updatedVisit = visitService.updateVisit(id, visitDTO);
        return ResponseEntity.ok(updatedVisit);
    }
    @GetMapping("/by-planning/{planningId}")
    public ResponseEntity<Visit> getVisitByPlanningId(@PathVariable Long planningId) {
        Visit visit = visitService.getVisitByPlanningId(planningId);

        if (visit != null) {
            return ResponseEntity.ok(visit);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    // ✅ Endpoint pour récupérer une Visit avec détails
    @GetMapping("/by-planning/{planningId}/with-details")
    public ResponseEntity<Visit> getVisitByPlanningIdWithDetails(@PathVariable Long planningId) {
        Visit visit = visitService.getVisitByPlanningIdWithDetails(planningId);

        if (visit != null) {
            return ResponseEntity.ok(visit);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * ✅ NOUVEAU : Endpoint pour récupérer l'historique des visites d'un magasin
     * Retourne toutes les visites effectuées dans un magasin avec les détails des produits et leurs stocks
     * 
     * GET /api/visits/magasin/{magasinId}/history
     * 
     * @param magasinId ID du magasin
     * @return Liste des visites avec produits, stocks, prix, facing, etc.
     */
    @GetMapping("/magasin/{magasinId}/history")
    public ResponseEntity<List<VisitDTO>> getVisitsHistoryByMagasin(@PathVariable Long magasinId) {
        List<VisitDTO> visitsHistory = visitService.getVisitsHistoryByMagasinId(magasinId);
        return ResponseEntity.ok(visitsHistory);
    }

    /**
     * ✅ NOUVEAU : Endpoint simple pour récupérer les visites d'un magasin (sans détails)
     * 
     * GET /api/visits/magasin/{magasinId}
     * 
     * @param magasinId ID du magasin
     * @return Liste des visites basiques
     */
    @GetMapping("/magasin/{magasinId}")
    public ResponseEntity<List<Visit>> getVisitsByMagasin(@PathVariable Long magasinId) {
        List<Visit> visits = visitService.getVisitsByMagasinId(magasinId);
        return ResponseEntity.ok(visits);
    }

}

package com.example.Richbondbakend.controlleur;

import com.example.Richbondbakend.entity.ResponsableAnimateur;
import com.example.Richbondbakend.entity.Planification;
import com.example.Richbondbakend.service.ResponsableAnimateurService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/responsable-animateur")
public class ResponsableAnimateurController {
    
    @Autowired
    private ResponsableAnimateurService responsableAnimateurService;
    
    // CRUD Operations
    @PostMapping
    public ResponseEntity<ResponsableAnimateur> createResponsableAnimateur(@RequestBody ResponsableAnimateur responsableAnimateur) {
        try {
            ResponsableAnimateur saved = responsableAnimateurService.saveResponsableAnimateur(responsableAnimateur);
            return ResponseEntity.ok(saved);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @GetMapping
    public ResponseEntity<List<ResponsableAnimateur>> getAllResponsableAnimateurs() {
        try {
            List<ResponsableAnimateur> responsables = responsableAnimateurService.getAllResponsableAnimateurs();
            return ResponseEntity.ok(responsables);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<ResponsableAnimateur> getResponsableAnimateurById(@PathVariable Long id) {
        try {
            Optional<ResponsableAnimateur> responsable = responsableAnimateurService.getResponsableAnimateurById(id);
            return responsable.map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<ResponsableAnimateur> updateResponsableAnimateur(@PathVariable Long id, @RequestBody ResponsableAnimateur responsableAnimateur) {
        try {
            ResponsableAnimateur updated = responsableAnimateurService.updateResponsableAnimateur(id, responsableAnimateur);
            return ResponseEntity.ok(updated);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteResponsableAnimateur(@PathVariable Long id) {
        try {
            responsableAnimateurService.deleteResponsableAnimateur(id);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    // Recherche et filtrage
    @GetMapping("/search")
    public ResponseEntity<List<ResponsableAnimateur>> searchResponsableAnimateurs(@RequestParam String searchTerm) {
        try {
            List<ResponsableAnimateur> responsables = responsableAnimateurService.searchResponsableAnimateurs(searchTerm);
            return ResponseEntity.ok(responsables);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @GetMapping("/region/{region}")
    public ResponseEntity<List<ResponsableAnimateur>> getResponsableAnimateursByRegion(@PathVariable String region) {
        try {
            List<ResponsableAnimateur> responsables = responsableAnimateurService.getResponsableAnimateursByRegion(region);
            return ResponseEntity.ok(responsables);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @GetMapping("/ville/{ville}")
    public ResponseEntity<List<ResponsableAnimateur>> getResponsableAnimateursByVille(@PathVariable String ville) {
        try {
            List<ResponsableAnimateur> responsables = responsableAnimateurService.getResponsableAnimateursByVille(ville);
            return ResponseEntity.ok(responsables);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @GetMapping("/status/{status}")
    public ResponseEntity<List<ResponsableAnimateur>> getResponsableAnimateursByStatus(@PathVariable String status) {
        try {
            List<ResponsableAnimateur> responsables = responsableAnimateurService.getResponsableAnimateursByStatus(status);
            return ResponseEntity.ok(responsables);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    // Gestion des planifications (comme un merchandiseur)
    @GetMapping("/{id}/planifications")
    public ResponseEntity<List<Planification>> getPlanificationsByResponsableAnimateur(@PathVariable Long id) {
        try {
            List<Planification> planifications = responsableAnimateurService.getPlanificationsByResponsableAnimateur(id);
            return ResponseEntity.ok(planifications);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @GetMapping("/{id}/planifications/aujourdhui")
    public ResponseEntity<List<Planification>> getPlanificationsAujourdhui(@PathVariable Long id) {
        try {
            List<Planification> planifications = responsableAnimateurService.getPlanificationsAujourdhui(id);
            return ResponseEntity.ok(planifications);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @GetMapping("/{id}/planifications/date/{date}")
    public ResponseEntity<List<Planification>> getPlanificationsByDate(@PathVariable Long id, @PathVariable String date) {
        try {
            List<Planification> planifications = responsableAnimateurService.getPlanificationsByDate(id, date);
            return ResponseEntity.ok(planifications);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @GetMapping("/{id}/planifications/statut/{statut}")
    public ResponseEntity<List<Planification>> getPlanificationsByStatut(@PathVariable Long id, @PathVariable String statut) {
        try {
            List<Planification> planifications = responsableAnimateurService.getPlanificationsByStatut(id, statut);
            return ResponseEntity.ok(planifications);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    // Gestion des magasins
    @GetMapping("/{id}/magasins")
    public ResponseEntity<List<Long>> getMagasinIds(@PathVariable Long id) {
        try {
            List<Long> magasinIds = responsableAnimateurService.getMagasinIdsByResponsableAnimateur(id);
            return ResponseEntity.ok(magasinIds);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @PutMapping("/{id}/magasins")
    public ResponseEntity<Void> assignMagasins(@PathVariable Long id, @RequestBody List<Long> magasinIds) {
        try {
            responsableAnimateurService.assignMagasinsToResponsableAnimateur(id, magasinIds);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    // Gestion des marques et enseignes
    @GetMapping("/{id}/marques")
    public ResponseEntity<List<String>> getMarques(@PathVariable Long id) {
        try {
            List<String> marques = responsableAnimateurService.getMarquesByResponsableAnimateur(id);
            return ResponseEntity.ok(marques);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @PutMapping("/{id}/marques")
    public ResponseEntity<Void> assignMarques(@PathVariable Long id, @RequestBody List<String> marques) {
        try {
            responsableAnimateurService.assignMarquesToResponsableAnimateur(id, marques);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @GetMapping("/{id}/enseignes")
    public ResponseEntity<List<String>> getEnseignes(@PathVariable Long id) {
        try {
            List<String> enseignes = responsableAnimateurService.getEnseignesByResponsableAnimateur(id);
            return ResponseEntity.ok(enseignes);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @PutMapping("/{id}/enseignes")
    public ResponseEntity<Void> assignEnseignes(@PathVariable Long id, @RequestBody List<String> enseignes) {
        try {
            responsableAnimateurService.assignEnseignesToResponsableAnimateur(id, enseignes);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    // Statistiques
    @GetMapping("/count")
    public ResponseEntity<Long> countResponsableAnimateurs() {
        try {
            long count = responsableAnimateurService.countResponsableAnimateurs();
            return ResponseEntity.ok(count);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @GetMapping("/count/region/{region}")
    public ResponseEntity<Long> countByRegion(@PathVariable String region) {
        try {
            long count = responsableAnimateurService.countResponsableAnimateursByRegion(region);
            return ResponseEntity.ok(count);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @GetMapping("/count/status/{status}")
    public ResponseEntity<Long> countByStatus(@PathVariable String status) {
        try {
            long count = responsableAnimateurService.countResponsableAnimateursByStatus(status);
            return ResponseEntity.ok(count);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
}







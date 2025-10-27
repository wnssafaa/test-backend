package com.example.Richbondbakend.controlleur;

import com.example.Richbondbakend.entity.Consultant;
import com.example.Richbondbakend.entity.Planification;
import com.example.Richbondbakend.entity.Merchendiseur;
import com.example.Richbondbakend.entity.ResponsableAnimateur;
import com.example.Richbondbakend.service.ConsultantService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/consultant")
public class ConsultantController {
    
    @Autowired
    private ConsultantService consultantService;
    
    // CRUD Operations (pour les admins/superviseurs)
    @PostMapping
    public ResponseEntity<Consultant> createConsultant(@RequestBody Consultant consultant) {
        try {
            Consultant saved = consultantService.saveConsultant(consultant);
            return ResponseEntity.ok(saved);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @GetMapping
    public ResponseEntity<List<Consultant>> getAllConsultants() {
        try {
            List<Consultant> consultants = consultantService.getAllConsultants();
            return ResponseEntity.ok(consultants);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<Consultant> getConsultantById(@PathVariable Long id) {
        try {
            Optional<Consultant> consultant = consultantService.getConsultantById(id);
            return consultant.map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<Consultant> updateConsultant(@PathVariable Long id, @RequestBody Consultant consultant) {
        try {
            Consultant updated = consultantService.updateConsultant(id, consultant);
            return ResponseEntity.ok(updated);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteConsultant(@PathVariable Long id) {
        try {
            consultantService.deleteConsultant(id);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    // Recherche et filtrage
    @GetMapping("/search")
    public ResponseEntity<List<Consultant>> searchConsultants(@RequestParam String searchTerm) {
        try {
            List<Consultant> consultants = consultantService.searchConsultants(searchTerm);
            return ResponseEntity.ok(consultants);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @GetMapping("/region/{region}")
    public ResponseEntity<List<Consultant>> getConsultantsByRegion(@PathVariable String region) {
        try {
            List<Consultant> consultants = consultantService.getConsultantsByRegion(region);
            return ResponseEntity.ok(consultants);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @GetMapping("/specialite/{specialite}")
    public ResponseEntity<List<Consultant>> getConsultantsBySpecialite(@PathVariable String specialite) {
        try {
            List<Consultant> consultants = consultantService.getConsultantsBySpecialite(specialite);
            return ResponseEntity.ok(consultants);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    // ===== DASHBOARD CONSULTANT (LECTURE SEULE - MÊME ACCÈS QUE ADMIN) =====
    
    // Accès aux planifications (lecture seule)
    @GetMapping("/{id}/dashboard/planifications")
    public ResponseEntity<List<Planification>> getAllPlanificationsForConsultant(@PathVariable Long id) {
        try {
            List<Planification> planifications = consultantService.getAllPlanificationsForConsultant(id);
            return ResponseEntity.ok(planifications);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @GetMapping("/{id}/dashboard/planifications/region/{region}")
    public ResponseEntity<List<Planification>> getPlanificationsByRegionForConsultant(@PathVariable Long id, @PathVariable String region) {
        try {
            List<Planification> planifications = consultantService.getPlanificationsByRegionForConsultant(id, region);
            return ResponseEntity.ok(planifications);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @GetMapping("/{id}/dashboard/planifications/date-range")
    public ResponseEntity<List<Planification>> getPlanificationsByDateRangeForConsultant(
            @PathVariable Long id, 
            @RequestParam String startDate, 
            @RequestParam String endDate) {
        try {
            List<Planification> planifications = consultantService.getPlanificationsByDateRangeForConsultant(id, startDate, endDate);
            return ResponseEntity.ok(planifications);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @GetMapping("/{id}/dashboard/planifications/statut/{statut}")
    public ResponseEntity<List<Planification>> getPlanificationsByStatutForConsultant(@PathVariable Long id, @PathVariable String statut) {
        try {
            List<Planification> planifications = consultantService.getPlanificationsByStatutForConsultant(id, statut);
            return ResponseEntity.ok(planifications);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @GetMapping("/{id}/dashboard/planifications/merchandiseur/{merchandiseurId}")
    public ResponseEntity<List<Planification>> getPlanificationsByMerchandiseurForConsultant(@PathVariable Long id, @PathVariable Long merchandiseurId) {
        try {
            List<Planification> planifications = consultantService.getPlanificationsByMerchandiseurForConsultant(id, merchandiseurId);
            return ResponseEntity.ok(planifications);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @GetMapping("/{id}/dashboard/planifications/aujourdhui")
    public ResponseEntity<List<Planification>> getPlanificationsAujourdhuiForConsultant(@PathVariable Long id) {
        try {
            List<Planification> planifications = consultantService.getPlanificationsAujourdhuiForConsultant(id);
            return ResponseEntity.ok(planifications);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    // Accès aux marchandiseurs (lecture seule)
    @GetMapping("/{id}/dashboard/merchandiseurs")
    public ResponseEntity<List<Merchendiseur>> getAllMerchandiseursForConsultant(@PathVariable Long id) {
        try {
            List<Merchendiseur> merchandiseurs = consultantService.getAllMerchandiseursForConsultant(id);
            return ResponseEntity.ok(merchandiseurs);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @GetMapping("/{id}/dashboard/merchandiseurs/region/{region}")
    public ResponseEntity<List<Merchendiseur>> getMerchandiseursByRegionForConsultant(@PathVariable Long id, @PathVariable String region) {
        try {
            List<Merchendiseur> merchandiseurs = consultantService.getMerchandiseursByRegionForConsultant(id, region);
            return ResponseEntity.ok(merchandiseurs);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    // Accès aux marchandiseurs (lecture seule)
    @GetMapping("/{id}/dashboard/merchandiseurs/status/{status}")
    public ResponseEntity<List<Merchendiseur>> getMerchandiseursByStatusForConsultant(@PathVariable Long id, @PathVariable String status) {
        try {
            List<Merchendiseur> merchandiseurs = consultantService.getMerchandiseursByStatusForConsultant(id, status);
            return ResponseEntity.ok(merchandiseurs);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @GetMapping("/{id}/dashboard/merchandiseurs/{merchandiseurId}")
    public ResponseEntity<Merchendiseur> getMerchandiseurByIdForConsultant(@PathVariable Long id, @PathVariable Long merchandiseurId) {
        try {
            Merchendiseur merchandiseur = consultantService.getMerchandiseurByIdForConsultant(id, merchandiseurId);
            return ResponseEntity.ok(merchandiseur);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    // Accès aux responsables/animateurs (lecture seule)
    @GetMapping("/{id}/dashboard/responsable-animateurs")
    public ResponseEntity<List<ResponsableAnimateur>> getAllResponsableAnimateursForConsultant(@PathVariable Long id) {
        try {
            List<ResponsableAnimateur> responsables = consultantService.getAllResponsableAnimateursForConsultant(id);
            return ResponseEntity.ok(responsables);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @GetMapping("/{id}/dashboard/responsable-animateurs/region/{region}")
    public ResponseEntity<List<ResponsableAnimateur>> getResponsableAnimateursByRegionForConsultant(@PathVariable Long id, @PathVariable String region) {
        try {
            List<ResponsableAnimateur> responsables = consultantService.getResponsableAnimateursByRegionForConsultant(id, region);
            return ResponseEntity.ok(responsables);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @GetMapping("/{id}/dashboard/responsable-animateurs/{responsableId}")
    public ResponseEntity<ResponsableAnimateur> getResponsableAnimateurByIdForConsultant(@PathVariable Long id, @PathVariable Long responsableId) {
        try {
            ResponsableAnimateur responsable = consultantService.getResponsableAnimateurByIdForConsultant(id, responsableId);
            return ResponseEntity.ok(responsable);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    // Accès aux superviseurs (lecture seule)
    @GetMapping("/{id}/dashboard/superviseurs")
    public ResponseEntity<List<com.example.Richbondbakend.entity.superviseur>> getAllSuperviseursForConsultant(@PathVariable Long id) {
        try {
            List<com.example.Richbondbakend.entity.superviseur> superviseurs = consultantService.getAllSuperviseursForConsultant(id);
            return ResponseEntity.ok(superviseurs);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @GetMapping("/{id}/dashboard/superviseurs/{superviseurId}")
    public ResponseEntity<com.example.Richbondbakend.entity.superviseur> getSuperviseurByIdForConsultant(@PathVariable Long id, @PathVariable Long superviseurId) {
        try {
            com.example.Richbondbakend.entity.superviseur superviseur = consultantService.getSuperviseurByIdForConsultant(id, superviseurId);
            return ResponseEntity.ok(superviseur);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    // Accès aux magasins (lecture seule)
    @GetMapping("/{id}/dashboard/magasins")
    public ResponseEntity<List<com.example.Richbondbakend.entity.Magasin>> getAllMagasinsForConsultant(@PathVariable Long id) {
        try {
            List<com.example.Richbondbakend.entity.Magasin> magasins = consultantService.getAllMagasinsForConsultant(id);
            return ResponseEntity.ok(magasins);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @GetMapping("/{id}/dashboard/magasins/region/{region}")
    public ResponseEntity<List<com.example.Richbondbakend.entity.Magasin>> getMagasinsByRegionForConsultant(@PathVariable Long id, @PathVariable String region) {
        try {
            List<com.example.Richbondbakend.entity.Magasin> magasins = consultantService.getMagasinsByRegionForConsultant(id, region);
            return ResponseEntity.ok(magasins);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @GetMapping("/{id}/dashboard/magasins/{magasinId}")
    public ResponseEntity<com.example.Richbondbakend.entity.Magasin> getMagasinByIdForConsultant(@PathVariable Long id, @PathVariable Long magasinId) {
        try {
            com.example.Richbondbakend.entity.Magasin magasin = consultantService.getMagasinByIdForConsultant(id, magasinId);
            return ResponseEntity.ok(magasin);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    // Accès aux notifications (lecture seule)
    @GetMapping("/{id}/dashboard/notifications")
    public ResponseEntity<List<com.example.Richbondbakend.entity.Notification>> getAllNotificationsForConsultant(@PathVariable Long id) {
        try {
            List<com.example.Richbondbakend.entity.Notification> notifications = consultantService.getAllNotificationsForConsultant(id);
            return ResponseEntity.ok(notifications);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @GetMapping("/{id}/dashboard/notifications/merchandiseur/{merchandiseurId}")
    public ResponseEntity<List<com.example.Richbondbakend.entity.Notification>> getNotificationsByMerchandiseurForConsultant(@PathVariable Long id, @PathVariable Long merchandiseurId) {
        try {
            List<com.example.Richbondbakend.entity.Notification> notifications = consultantService.getNotificationsByMerchandiseurForConsultant(id, merchandiseurId);
            return ResponseEntity.ok(notifications);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @GetMapping("/{id}/dashboard/notifications/count")
    public ResponseEntity<Long> getUnreadNotificationsCountForConsultant(@PathVariable Long id) {
        try {
            Long count = consultantService.getUnreadNotificationsCountForConsultant(id);
            return ResponseEntity.ok(count);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    // ===== STATISTIQUES ET RAPPORTS (LECTURE SEULE) =====
    
    @GetMapping("/{id}/dashboard/statistics")
    public ResponseEntity<Object> getDashboardStatistics(@PathVariable Long id) {
        try {
            Object statistics = consultantService.getDashboardStatistics(id);
            return ResponseEntity.ok(statistics);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @GetMapping("/{id}/dashboard/planification-statistics")
    public ResponseEntity<Object> getPlanificationStatistics(@PathVariable Long id) {
        try {
            Object statistics = consultantService.getPlanificationStatistics(id);
            return ResponseEntity.ok(statistics);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @GetMapping("/{id}/dashboard/merchandiseur-statistics")
    public ResponseEntity<Object> getMerchandiseurStatistics(@PathVariable Long id) {
        try {
            Object statistics = consultantService.getMerchandiseurStatistics(id);
            return ResponseEntity.ok(statistics);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @GetMapping("/{id}/dashboard/regional-statistics")
    public ResponseEntity<Object> getRegionalStatistics(@PathVariable Long id) {
        try {
            Object statistics = consultantService.getRegionalStatistics(id);
            return ResponseEntity.ok(statistics);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    // ===== VALIDATION DES PERMISSIONS =====
    
    @GetMapping("/{id}/can-access/region/{region}")
    public ResponseEntity<Boolean> canAccessRegion(@PathVariable Long id, @PathVariable String region) {
        try {
            boolean canAccess = consultantService.canAccessRegion(id, region);
            return ResponseEntity.ok(canAccess);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @GetMapping("/{id}/can-access/merchandiseur/{merchandiseurId}")
    public ResponseEntity<Boolean> canAccessMerchandiseur(@PathVariable Long id, @PathVariable Long merchandiseurId) {
        try {
            boolean canAccess = consultantService.canAccessMerchandiseur(id, merchandiseurId);
            return ResponseEntity.ok(canAccess);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @GetMapping("/{id}/can-access/planification/{planificationId}")
    public ResponseEntity<Boolean> canAccessPlanification(@PathVariable Long id, @PathVariable Long planificationId) {
        try {
            boolean canAccess = consultantService.canAccessPlanification(id, planificationId);
            return ResponseEntity.ok(canAccess);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    // Statistiques
    @GetMapping("/count")
    public ResponseEntity<Long> countConsultants() {
        try {
            long count = consultantService.countConsultants();
            return ResponseEntity.ok(count);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @GetMapping("/count/region/{region}")
    public ResponseEntity<Long> countByRegion(@PathVariable String region) {
        try {
            long count = consultantService.countConsultantsByRegion(region);
            return ResponseEntity.ok(count);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @GetMapping("/count/specialite/{specialite}")
    public ResponseEntity<Long> countBySpecialite(@PathVariable String specialite) {
        try {
            long count = consultantService.countConsultantsBySpecialite(specialite);
            return ResponseEntity.ok(count);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
}

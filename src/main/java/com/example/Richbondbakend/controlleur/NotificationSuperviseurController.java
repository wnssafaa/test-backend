package com.example.Richbondbakend.controlleur;

import com.example.Richbondbakend.dto.NotificationSuperviseurDTO;
import com.example.Richbondbakend.entity.Merchendiseur;
import com.example.Richbondbakend.entity.NotificationSuperviseur;
import com.example.Richbondbakend.entity.Planification;
import com.example.Richbondbakend.entity.superviseur;
import com.example.Richbondbakend.repository.SuperviseurRepository;
import com.example.Richbondbakend.service.NotificationSuperviseurService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notifications/superviseur")
@CrossOrigin(origins = "*")
public class NotificationSuperviseurController {

    @Autowired
    private NotificationSuperviseurService notificationSuperviseurService;
     private final SuperviseurRepository superviseurRepository;

  public NotificationSuperviseurController(SuperviseurRepository superviseurRepository) {
    this.superviseurRepository = superviseurRepository;
  }

  /**
     * Récupérer toutes les notifications d'un superviseur
     */
    @GetMapping("/{superviseurId}")
    public ResponseEntity<List<NotificationSuperviseurDTO>> getNotificationsBySuperviseur(
            @PathVariable Long superviseurId) {
        try {
            List<NotificationSuperviseurDTO> notifications =
                notificationSuperviseurService.getNotificationsBySuperviseur(superviseurId);
            return ResponseEntity.ok(notifications);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Récupérer les notifications non lues d'un superviseur
     */
    @GetMapping("/{superviseurId}/unread")
    public ResponseEntity<List<NotificationSuperviseurDTO>> getUnreadNotificationsBySuperviseur(
            @PathVariable Long superviseurId) {
        try {
            List<NotificationSuperviseurDTO> notifications =
                notificationSuperviseurService.getUnreadNotificationsBySuperviseur(superviseurId);
            return ResponseEntity.ok(notifications);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Compter les notifications non lues d'un superviseur
     */
    @GetMapping("/{superviseurId}/count")
    public ResponseEntity<Long> countUnreadNotificationsBySuperviseur(
            @PathVariable Long superviseurId) {
        try {
            long count = notificationSuperviseurService.countUnreadNotificationsBySuperviseur(superviseurId);
            return ResponseEntity.ok(count);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Marquer une notification comme lue
     */
    @PutMapping("/{notificationId}/read")
    public ResponseEntity<Void> markAsRead(@PathVariable Long notificationId) {
        try {
            notificationSuperviseurService.markAsRead(notificationId);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Marquer toutes les notifications d'un superviseur comme lues
     */
    @PutMapping("/{superviseurId}/read-all")
    public ResponseEntity<Void> markAllAsRead(@PathVariable Long superviseurId) {
        try {
            notificationSuperviseurService.markAllAsRead(superviseurId);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Endpoint de diagnostic pour vérifier l'état du système
     */
    @GetMapping("/debug/{superviseurId}")
    public ResponseEntity<Map<String, Object>> debugSupervisorNotifications(@PathVariable Long superviseurId) {
        try {
            Map<String, Object> debugInfo = new HashMap<>();

            // Vérifier si le superviseur existe
            try {
                superviseur superviseur = superviseurRepository.findById(superviseurId)
                    .orElseThrow(() -> new RuntimeException("Superviseur non trouvé"));
                debugInfo.put("superviseur", Map.of(
                    "id", superviseur.getId(),
                    "nom", superviseur.getNom(),
                    "prenom", superviseur.getPrenom(),
                    "username", superviseur.getUsername()
                ));

                // Vérifier les merchandisers du superviseur
                List<Merchendiseur> merchandisers = superviseur.getMerchendiseurs();
                debugInfo.put("merchandisers", merchandisers.stream().map(m -> Map.of(
                    "id", m.getId(),
                    "nom", m.getNom(),
                    "prenom", m.getPrenom(),
                    "username", m.getUsername(),
                    "hasSuperviseur", m.getSuperviseur() != null
                )).toList());

                // Vérifier les planifications des merchandisers
                List<Map<String, Object>> planifications = new ArrayList<>();
                for (Merchendiseur m : merchandisers) {
                    List<Planification> plans = m.getPlanifications();
                    for (Planification p : plans) {
                        planifications.add(Map.of(
                            "id", p.getId(),
                            "merchandiserId", m.getId(),
                            "merchandiserNom", m.getNom() + " " + m.getPrenom(),
                            "magasinNom", p.getMagasin() != null ? p.getMagasin().getNom() : "N/A",
                            "dateVisite", p.getDateVisite(),
                            "statut", p.getStatut()
                        ));
                    }
                }
                debugInfo.put("planifications", planifications);

            } catch (Exception e) {
                debugInfo.put("superviseur_error", e.getMessage());
            }

            // Vérifier les notifications existantes
            try {
                List<NotificationSuperviseurDTO> notifications =
                    notificationSuperviseurService.getNotificationsBySuperviseur(superviseurId);
                debugInfo.put("notifications_count", notifications.size());
                debugInfo.put("notifications", notifications);
            } catch (Exception e) {
                debugInfo.put("notifications_error", e.getMessage());
            }

            return ResponseEntity.ok(debugInfo);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", e.getMessage());
            error.put("stackTrace", e.getStackTrace());
            return ResponseEntity.badRequest().body(error);
        }
    }

    /**
     * Endpoint de test pour créer une notification de test
     */
    @PostMapping("/test/{superviseurId}")
    public ResponseEntity<Map<String, Object>> createTestNotification(@PathVariable Long superviseurId) {
        try {
            Map<String, Object> result = new HashMap<>();

            // Créer une notification de test
            NotificationSuperviseur notification = notificationSuperviseurService.createNotificationSuperviseur(
                superviseurId,
                1L, // ID du merchandiser de test
                "Test Notification",
                "Ceci est une notification de test",
                com.example.Richbondbakend.entity.TypeNotification.NOUVELLE_PLANIFICATION_MERCHANDISER,
                null
            );

            result.put("success", true);
            result.put("notification", Map.of(
                "id", notification.getId(),
                "titre", notification.getTitre(),
                "message", notification.getMessage(),
                "type", notification.getType()
            ));

            return ResponseEntity.ok(result);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", e.getMessage());
            error.put("stackTrace", e.getStackTrace());
            return ResponseEntity.badRequest().body(error);
        }
    }
}

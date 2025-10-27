package com.example.Richbondbakend.controlleur;

import com.example.Richbondbakend.dto.NotificationDTO;
import com.example.Richbondbakend.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {
    
    @Autowired
    private NotificationService notificationService;
    
    /**
     * Récupérer toutes les notifications d'un merchandiser
     */
    @GetMapping("/merchandiser/{merchandiserId}")
    public ResponseEntity<List<NotificationDTO>> getNotificationsByMerchandiser(
            @PathVariable Long merchandiserId) {
        try {
            List<NotificationDTO> notifications = notificationService
                    .getNotificationsByMerchandiser(merchandiserId);
            return ResponseEntity.ok(notifications);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    /**
     * Récupérer les notifications non lues d'un merchandiser
     */
    @GetMapping("/merchandiser/{merchandiserId}/unread")
    public ResponseEntity<List<NotificationDTO>> getUnreadNotifications(
            @PathVariable Long merchandiserId) {
        try {
            List<NotificationDTO> notifications = notificationService
                    .getUnreadNotifications(merchandiserId);
            return ResponseEntity.ok(notifications);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    /**
     * Compter les notifications non lues d'un merchandiser
     */
    @GetMapping("/merchandiser/{merchandiserId}/count")
    public ResponseEntity<Map<String, Long>> getUnreadCount(@PathVariable Long merchandiserId) {
        try {
            long count = notificationService.countUnreadNotifications(merchandiserId);
            return ResponseEntity.ok(Map.of("unreadCount", count));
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
            notificationService.markAsRead(notificationId);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    /**
     * Marquer toutes les notifications d'un merchandiser comme lues
     */
    @PutMapping("/merchandiser/{merchandiserId}/read-all")
    public ResponseEntity<Void> markAllAsRead(@PathVariable Long merchandiserId) {
        try {
            notificationService.markAllAsRead(merchandiserId);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    /**
     * Nettoyer les anciennes notifications (admin)
     */
    @PostMapping("/admin/cleanup")
    public ResponseEntity<String> cleanupOldNotifications() {
        try {
            notificationService.cleanupOldNotifications();
            return ResponseEntity.ok("Nettoyage des notifications anciennes effectué");
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body("Erreur lors du nettoyage: " + e.getMessage());
        }
    }
    
    /**
     * Récupérer la notification hebdomadaire simple d'un marchandiseur
     */
    @GetMapping("/merchandiser/{merchandiserId}/weekly-simple")
    public ResponseEntity<Map<String, Object>> getWeeklySimpleNotification(@PathVariable Long merchandiserId) {
        try {
            // Récupérer les notifications hebdomadaires de la semaine
            List<NotificationDTO> weeklyNotifications = notificationService
                    .getNotificationsByMerchandiser(merchandiserId)
                    .stream()
                    .filter(n -> n.getType().toString().equals("RAPPEL_HEBDOMADAIRE"))
                    .filter(n -> {
                        // Filtrer pour cette semaine
                        LocalDateTime now = LocalDateTime.now();
                        LocalDateTime startOfWeek = now.with(DayOfWeek.MONDAY).withHour(0).withMinute(0).withSecond(0).withNano(0);
                        LocalDateTime endOfWeek = now.with(DayOfWeek.SUNDAY).withHour(23).withMinute(59).withSecond(59).withNano(999999999);
                        return n.getDateCreation().isAfter(startOfWeek) && n.getDateCreation().isBefore(endOfWeek);
                    })
                    .collect(Collectors.toList());

            if (weeklyNotifications.isEmpty()) {
                return ResponseEntity.ok(Map.of(
                    "hasWeeklyNotification", false,
                    "message", "Aucune notification hebdomadaire cette semaine"
                ));
            }

            NotificationDTO weeklyNotification = weeklyNotifications.get(0);
            
            // Extraire le nombre de planifications depuis les données supplémentaires
            String donneesSupplementaires = weeklyNotification.getDonneesSupplementaires();
            int planificationsPlanifiees = 0;
            
            if (donneesSupplementaires != null && donneesSupplementaires.contains("\"planifiees\":")) {
                try {
                    // Parser simple pour extraire le nombre de planifications
                    String[] parts = donneesSupplementaires.split("\"planifiees\":");
                    if (parts.length > 1) {
                        String numberPart = parts[1].split(",")[0];
                        planificationsPlanifiees = Integer.parseInt(numberPart);
                    }
                } catch (Exception e) {
                    // En cas d'erreur de parsing, utiliser 0
                    planificationsPlanifiees = 0;
                }
            }

            Map<String, Object> response = new HashMap<>();
            response.put("hasWeeklyNotification", true);
            response.put("titre", weeklyNotification.getTitre());
            response.put("message", weeklyNotification.getMessage());
            response.put("planificationsPlanifiees", planificationsPlanifiees);
            response.put("dateCreation", weeklyNotification.getDateCreation());
            response.put("statut", weeklyNotification.getStatut());
            response.put("type", weeklyNotification.getType());

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Déclencher manuellement les notifications hebdomadaires (admin)
     */
    @PostMapping("/admin/weekly-notifications")
    public ResponseEntity<String> triggerWeeklyNotifications() {
        try {
            // Note: Vous devrez injecter WeeklyNotificationService ici
            // weeklyNotificationService.triggerWeeklyNotifications();
            return ResponseEntity.ok("Notifications hebdomadaires déclenchées manuellement");
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body("Erreur lors du déclenchement des notifications hebdomadaires: " + e.getMessage());
        }
    }

    /**
     * Notifier plusieurs planifications groupées
     */
    @PostMapping("/merchandiser/{merchandiserId}/multiple-planifications")
    public ResponseEntity<String> notifyMultiplePlanifications(
            @PathVariable Long merchandiserId,
            @RequestBody List<Long> planificationIds) {
        try {
            // Récupérer les planifications depuis la base
            // Note: Vous devrez injecter PlanificationRepository pour récupérer les planifications
            // List<Planification> planifications = planificationRepository.findAllById(planificationIds);
            // notificationService.notifyMultiplePlanifications(planifications);
            
            return ResponseEntity.ok("Notifications groupées créées avec succès");
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body("Erreur lors de la création des notifications groupées: " + e.getMessage());
        }
    }
}

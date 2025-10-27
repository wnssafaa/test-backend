package com.example.Richbondbakend.controlleur;

import com.example.Richbondbakend.entity.Merchendiseur;
import com.example.Richbondbakend.entity.Planification;
import com.example.Richbondbakend.entity.StatutVisite;
import com.example.Richbondbakend.service.PlanificationService;
import com.example.Richbondbakend.service.NotificationService;
import com.example.Richbondbakend.service.NotificationWebSocketService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.example.Richbondbakend.repository.planifRepository;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/planifications")
public class PlanificationController {

    @Autowired
    private PlanificationService planificationService;

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private NotificationWebSocketService webSocketService;
    // Marquer une planification comme terminée
    @PutMapping("/{id}/complete")
    public ResponseEntity<Planification> completePlanification(@PathVariable Long id) {
        try {
            Planification planification = planificationService.getPlanificationById(id);
            StatutVisite ancienStatut = planification.getStatut();
            planification.setStatut(StatutVisite.EFFECTUEE);
            Planification updated = planificationService.savePlanification(planification);

            // Envoyer une notification de mise à jour de statut
            notificationService.notifyStatusUpdate(updated, ancienStatut);

            // Envoyer aussi une notification WebSocket
            if (webSocketService != null) {
                webSocketService.sendStatusUpdateNotification(
                    updated.getMerchandiser().getId(),
                    updated.getMagasin().getNom(),
                    ancienStatut.toString(),
                    updated.getStatut().toString(),
                    updated.getId()
                );
            }

            return ResponseEntity.ok(updated);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    // Terminer une visite (marquer la planification comme effectuée)
    @PostMapping("/{id}/finish-visit")
    public ResponseEntity<Planification> finishVisit(@PathVariable Long id) {
        try {
            Planification planification = planificationService.getPlanificationById(id);
            StatutVisite ancienStatut = planification.getStatut();
            planification.setStatut(StatutVisite.EFFECTUEE);
            Planification updated = planificationService.savePlanification(planification);

            // Envoyer une notification de mise à jour de statut
            notificationService.notifyStatusUpdate(updated, ancienStatut);

            return ResponseEntity.ok(updated);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    // Créer une planification
    @PostMapping
    public ResponseEntity<Planification> createPlanification(@RequestBody Planification planification) {
        Planification saved = planificationService.savePlanification(planification);

        // Envoyer une notification de nouvelle planification
        notificationService.notifyNewPlanification(saved);

        // Envoyer aussi une notification WebSocket
        if (webSocketService != null) {
            webSocketService.sendNewPlanificationNotification(
                saved.getMerchandiser().getId(),
                saved.getMagasin().getNom(),
                saved.getDateVisite().toString(),
                saved.getId()
            );
        }

        return ResponseEntity.ok(saved);
    }

    // Créer plusieurs planifications en une fois (avec notification groupée)
    @PostMapping("/multiple")
    public ResponseEntity<List<Planification>> createMultiplePlanifications(@RequestBody List<Planification> planifications) {
        try {
            // Sauvegarder toutes les planifications
            List<Planification> savedPlanifications = new ArrayList<>();
            for (Planification planification : planifications) {
                Planification saved = planificationService.savePlanification(planification);
                savedPlanifications.add(saved);
            }

            // Grouper par marchandiseur
            Map<Long, List<Planification>> planificationsByMerchandiser = savedPlanifications.stream()
                .collect(Collectors.groupingBy(p -> p.getMerchandiser().getId()));

            // Envoyer une notification groupée par marchandiseur
            for (Map.Entry<Long, List<Planification>> entry : planificationsByMerchandiser.entrySet()) {
                Long merchandiserId = entry.getKey();
                List<Planification> merchPlanifications = entry.getValue();

                // Envoyer notification groupée
                notificationService.notifyMultiplePlanifications(merchPlanifications);
            }

            return ResponseEntity.ok(savedPlanifications);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().build();
        }
    }

    // Assigner plusieurs planifications à un marchandiseur spécifique (avec notification groupée)
    @PostMapping("/assign-multiple/{merchandiserId}")
    public ResponseEntity<Map<String, Object>> assignMultiplePlanificationsToMerchandiser(
            @PathVariable Long merchandiserId,
            @RequestBody List<Planification> planifications) {
        try {
            // Assigner le marchandiseur à toutes les planifications
            for (Planification planification : planifications) {
                // Récupérer le marchandiseur depuis la base
                Merchendiseur merchandiser = merchandiserRepository.findById(merchandiserId)
                    .orElseThrow(() -> new RuntimeException("Merchandiseur non trouvé"));
                planification.setMerchandiser(merchandiser);
            }

            // Sauvegarder toutes les planifications
            List<Planification> savedPlanifications = new ArrayList<>();
            for (Planification planification : planifications) {
                Planification saved = planificationService.savePlanification(planification);
                savedPlanifications.add(saved);
            }

            // Envoyer UNE SEULE notification groupée
            notificationService.notifyMultiplePlanifications(savedPlanifications);

            // Préparer la réponse
            Map<String, Object> response = new HashMap<>();
            response.put("message", String.format("%d planifications assignées au marchandiseur %d",
                                                savedPlanifications.size(), merchandiserId));
            response.put("planifications", savedPlanifications);
            response.put("notificationSent", true);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().build();
        }
    }

    // Modifier une planification
    @PutMapping("/{id}")
    public ResponseEntity<Planification> updatePlanification(@PathVariable Long id,
                                                             @RequestBody Planification planification) {
        // Récupérer l'ancienne planification pour comparer les statuts
        Planification anciennePlanification = planificationService.getPlanificationById(id);
        StatutVisite ancienStatut = anciennePlanification.getStatut();

        Planification updated = planificationService.updatePlanification(id, planification);

        // Si le statut a changé, envoyer une notification
        if (!ancienStatut.equals(updated.getStatut())) {
            notificationService.notifyStatusUpdate(updated, ancienStatut);
        }

        return ResponseEntity.ok(updated);
    }

    // Supprimer une planification
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePlanification(@PathVariable Long id) {
        planificationService.deletePlanification(id);
        return ResponseEntity.noContent().build();
    }

    // Récupérer une planification par ID
    @GetMapping("/{id}")
    public ResponseEntity<Planification> getPlanificationById(@PathVariable Long id) {
        Planification planification = planificationService.getPlanificationById(id);
        return ResponseEntity.ok(planification);
    }

    // Récupérer toutes les planifications
    @GetMapping
    public ResponseEntity<List<Planification>> getAllPlanifications() {
        List<Planification> list = planificationService.getAllPlanifications();
        return ResponseEntity.ok(list);
    }

    // Rechercher par merchandiser
    @GetMapping("/merchandiser/{merchandiserId}")
    public ResponseEntity<List<Planification>> getByMerchandiser(@PathVariable Long merchandiserId) {
        List<Planification> list = planificationService.getPlanificationsByMerchandiserId(merchandiserId);
        return ResponseEntity.ok(list);
    }

    // Rechercher par magasin
    @GetMapping("/magasin/{magasinId}")
    public ResponseEntity<List<Planification>> getByMagasin(@PathVariable Long magasinId) {
        List<Planification> list = planificationService.getPlanificationsByMagasinId(magasinId);
        return ResponseEntity.ok(list);
    }

    // Rechercher par date visite précise
    @GetMapping("/date")
    public ResponseEntity<List<Planification>> getByDate(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime date) {
        List<Planification> list = planificationService.getPlanificationsByDate(date);
        return ResponseEntity.ok(list);
    }

    // Rechercher entre deux dates
    @GetMapping("/dates")
    public ResponseEntity<List<Planification>> getBetweenDates(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime end) {
        List<Planification> list = planificationService.getPlanificationsBetweenDates(start, end);
        return ResponseEntity.ok(list);
    }

    // Rechercher par statut validation
    @GetMapping("/valide/{valide}")
    public ResponseEntity<List<Planification>> getByValidation(@PathVariable boolean valide) {
        List<Planification> list = planificationService.getPlanificationsByValidationStatus(valide);
        return ResponseEntity.ok(list);
    }

    // Rechercher par statut visite
    @GetMapping("/statut/{statut}")
    public ResponseEntity<List<Planification>> getByStatut(@PathVariable String statut) {
        List<Planification> list = planificationService.getPlanificationsByStatut(statut);
        return ResponseEntity.ok(list);
    }
    @GetMapping("/planifications/date/{date}")
    public List<Planification> getPlanificationsByDate(@PathVariable String date) {
        LocalDateTime startOfDay = LocalDate.parse(date).atStartOfDay();
        LocalDateTime endOfDay = startOfDay.plusDays(1).minusSeconds(1);
        return planificationService.getPlanificationsBetweenDates(startOfDay, endOfDay);
    }
    @GetMapping("/check-disponibilite")  // Notez le changement de chemin
    public boolean checkDisponibilite(
            @RequestParam Long merchandiserId,
            @RequestParam String dateDebutIso,
            @RequestParam String dateFinIso) {

        LocalDateTime debut = LocalDateTime.parse(dateDebutIso);
        LocalDateTime fin = LocalDateTime.parse(dateFinIso);
        return !planificationService.isPlanificationChevauchante(merchandiserId, debut, fin);
    }

    // Récupérer la prochaine planification d'un merchandiser
    @GetMapping("/next")
    public ResponseEntity<Planification> getNextPlanification(@RequestParam Long marchandiseurId) {
        Planification planif = planificationService.findNextByMarchandiseurId(marchandiseurId);
        if (planif != null) {
            return ResponseEntity.ok(planif);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    // Valider une planification
    @PutMapping("/valider/{id}")
    public ResponseEntity<Planification> validerPlanification(@PathVariable Long id) {
        Planification planification = planificationService.validerPlanification(id);
        return ResponseEntity.ok(planification);
    }

    // Planning hebdomadaire d’un merchandiser
    @GetMapping("/hebdomadaire/{merchandiserId}")
    public ResponseEntity<List<Planification>> getPlanningHebdomadaire(
            @PathVariable Long merchandiserId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startOfWeek) {
        List<Planification> list = planificationService.getPlanningHebdomadaire(merchandiserId, startOfWeek);
        return ResponseEntity.ok(list);
    }

    // Planning journalier d'un merchandiser
    @GetMapping("/journalier/{merchandiserId}")
    public ResponseEntity<List<Planification>> getPlanningJournalier(
            @PathVariable Long merchandiserId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime date) {
        List<Planification> list = planificationService.getPlanningJournalier(merchandiserId, date);
        return ResponseEntity.ok(list);
    }

    // Planifications du jour courant pour un marchandiseur (tous statuts)
    @GetMapping("/aujourdhui/{merchandiserId}")
    public ResponseEntity<List<Planification>> getPlanificationsAujourdhui(@PathVariable Long merchandiserId) {
        try {
            List<Planification> list = planificationService.getPlanificationsAujourdhui(merchandiserId);
            return ResponseEntity.ok(list);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    // Alternative: Récupérer toutes les planifications du marchandiseur et filtrer côté application
    @GetMapping("/aujourdhui-alternative/{merchandiserId}")
    public ResponseEntity<List<Planification>> getPlanificationsAujourdhuiAlternative(@PathVariable Long merchandiserId) {
        try {
            // Récupérer toutes les planifications du marchandiseur
            List<Planification> allPlanifications = planificationService.getPlanificationsByMerchandiserId(merchandiserId);

            // Filtrer pour aujourd'hui
            LocalDateTime aujourdhui = LocalDateTime.now();
            LocalDate today = aujourdhui.toLocalDate();

            List<Planification> todayPlanifications = allPlanifications.stream()
                .filter(p -> p.getDateVisite() != null && p.getDateVisite().toLocalDate().equals(today))
                .collect(java.util.stream.Collectors.toList());

            System.out.println("=== ALTERNATIVE METHOD ===");
            System.out.println("Total planifications marchandiseur: " + allPlanifications.size());
            System.out.println("Planifications d'aujourd'hui: " + todayPlanifications.size());
            for (Planification p : todayPlanifications) {
                System.out.println("ID: " + p.getId() + ", Date: " + p.getDateVisite() + ", Statut: " + p.getStatut());
            }

            return ResponseEntity.ok(todayPlanifications);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().build();
        }
    }

    // Comparaison: Filtrer par date de création (pour test)
    @GetMapping("/aujourdhui-par-creation/{merchandiserId}")
    public ResponseEntity<List<Planification>> getPlanificationsAujourdhuiParCreation(@PathVariable Long merchandiserId) {
        try {
            List<Planification> allPlanifications = planificationService.getPlanificationsByMerchandiserId(merchandiserId);

            LocalDateTime aujourdhui = LocalDateTime.now();
            LocalDate today = aujourdhui.toLocalDate();

            // Filtrer par DATE DE CRÉATION (pour comparaison)
            List<Planification> todayByCreation = allPlanifications.stream()
                .filter(p -> p.getDateCreation() != null && p.getDateCreation().toLocalDate().equals(today))
                .collect(java.util.stream.Collectors.toList());

            // Filtrer par DATE DE VISITE (méthode correcte)
            List<Planification> todayByVisite = allPlanifications.stream()
                .filter(p -> p.getDateVisite() != null && p.getDateVisite().toLocalDate().equals(today))
                .collect(java.util.stream.Collectors.toList());

            System.out.println("=== COMPARAISON DATE CRÉATION vs DATE VISITE ===");
            System.out.println("Par date de création: " + todayByCreation.size());
            System.out.println("Par date de visite: " + todayByVisite.size());

            return ResponseEntity.ok(todayByVisite); // Retourner par date de visite (correct)
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().build();
        }
    }

    // Planifications du jour courant avec un statut spécifique
    @GetMapping("/aujourdhui/{merchandiserId}/statut/{statut}")
    public ResponseEntity<List<Planification>> getPlanificationsAujourdhuiByStatut(
            @PathVariable Long merchandiserId,
            @PathVariable String statut) {
        try {
            List<Planification> list = planificationService.getPlanificationsAujourdhui(merchandiserId);

            // Filtrer par statut
            List<Planification> filteredList = list.stream()
                    .filter(p -> p.getStatut().toString().equalsIgnoreCase(statut))
                    .collect(java.util.stream.Collectors.toList());

            return ResponseEntity.ok(filteredList);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    @Autowired
    private planifRepository planificationRepository;

    @Autowired
    private com.example.Richbondbakend.service.PlanificationStatusUpdateService statusUpdateService;

    @Autowired
    private com.example.Richbondbakend.service.PlanificationSchedulerService schedulerService;

    @Autowired
    private com.example.Richbondbakend.repository.MerchendiseurRepository merchandiserRepository;

    @GetMapping("/merch/{id}")
    public List<Planification> getPlanificationsByMerch(@PathVariable Long id) {
        return planificationRepository.findByMerchandiserId(id);
    }

    // ========== ENDPOINTS POUR LA GESTION AUTOMATIQUE DES STATUTS ==========

    /**
     * Déclenche manuellement la mise à jour des statuts des planifications en retard
     */
    @PostMapping("/admin/update-overdue-status")
    public ResponseEntity<?> updateOverdueStatus() {
        try {
            statusUpdateService.updateOverduePlanifications();
            return ResponseEntity.ok().body("Mise à jour des statuts en retard effectuée avec succès");
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Erreur lors de la mise à jour: " + e.getMessage());
        }
    }

    /**
     * Marque une planification spécifique comme NON_ACCOMPLIE
     */
    @PutMapping("/admin/{id}/mark-overdue")
    public ResponseEntity<?> markPlanificationAsOverdue(@PathVariable Long id) {
        try {
            boolean success = statusUpdateService.markPlanificationAsOverdue(id);
            if (success) {
                return ResponseEntity.ok().body("Planification marquée comme NON_ACCOMPLIE avec succès");
            } else {
                return ResponseEntity.badRequest().body("Impossible de marquer cette planification comme NON_ACCOMPLIE");
            }
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Erreur: " + e.getMessage());
        }
    }

    /**
     * Récupère les statistiques des planifications en retard
     */
    @GetMapping("/admin/overdue-stats")
    public ResponseEntity<?> getOverdueStats() {
        try {
            long overdueCount = statusUpdateService.getOverduePlanificationsCount();
            var soonToBeOverdue = statusUpdateService.getSoonToBeOverduePlanifications();

            return ResponseEntity.ok().body(Map.of(
                "totalOverdue", overdueCount,
                "soonToBeOverdue", soonToBeOverdue.size(),
                "soonToBeOverdueDetails", soonToBeOverdue.stream()
                    .map(p -> Map.of(
                        "id", p.getId(),
                        "merchandiser", p.getMerchandiser() != null ? p.getMerchandiser().getUsername() : "N/A",
                        "magasin", p.getMagasin() != null ? p.getMagasin().getNom() : "N/A",
                        "dateVisite", p.getDateVisite()
                    ))
                    .toList()
            ));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Erreur lors de la récupération des statistiques: " + e.getMessage());
        }
    }

    /**
     * Récupère toutes les planifications NON_ACCOMPLIE
     */
    @GetMapping("/admin/overdue")
    public ResponseEntity<List<Planification>> getOverduePlanifications() {
        try {
            List<Planification> overdue = statusUpdateService.getOverduePlanifications();
            return ResponseEntity.ok(overdue);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * Récupère les planifications qui vont bientôt être en retard
     */
    @GetMapping("/admin/soon-to-be-overdue")
    public ResponseEntity<List<Planification>> getSoonToBeOverduePlanifications() {
        try {
            List<Planification> soonToBeOverdue = statusUpdateService.getSoonToBeOverduePlanifications();
            return ResponseEntity.ok(soonToBeOverdue);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * Déclenche manuellement le scheduler (utile pour les tests)
     */
    @PostMapping("/admin/trigger-scheduler")
    public ResponseEntity<?> triggerScheduler() {
        try {
            schedulerService.triggerManualUpdate();
            return ResponseEntity.ok().body("Scheduler déclenché manuellement avec succès");
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Erreur lors du déclenchement: " + e.getMessage());
        }
    }

}

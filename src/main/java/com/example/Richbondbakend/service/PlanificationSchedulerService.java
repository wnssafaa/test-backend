package com.example.Richbondbakend.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

/**
 * Service de planification automatique pour la mise à jour des statuts
 * des planifications en retard
 */
@Service
public class PlanificationSchedulerService {

    private static final Logger logger = LoggerFactory.getLogger(PlanificationSchedulerService.class);

    @Autowired
    private PlanificationStatusUpdateService statusUpdateService;

    @Autowired
    private WeeklyNotificationService weeklyNotificationService;

    /**
     * Exécute la mise à jour automatique des statuts toutes les heures
     * Format: secondes minutes heures jour mois jour_de_la_semaine
     * 0 0 * * * * = toutes les heures à la minute 0
     */
    @Scheduled(cron = "0 0 * * * *")
    public void updateOverduePlanificationsScheduled() {
        logger.info("=== DÉBUT de la mise à jour automatique des statuts de planification ===");
        
        try {
            statusUpdateService.updateOverduePlanifications();
            logger.info("=== FIN de la mise à jour automatique des statuts de planification ===");
        } catch (Exception e) {
            logger.error("Erreur lors de l'exécution automatique de la mise à jour des statuts", e);
        }
    }

    /**
     * Exécute une vérification plus fréquente (toutes les 30 minutes) pour 
     * détecter les planifications qui vont bientôt être en retard
     */
    @Scheduled(cron = "0 */30 * * * *")
    public void checkSoonToBeOverduePlanifications() {
        logger.debug("Vérification des planifications qui vont bientôt être en retard...");
        
        try {
            var soonToBeOverdue = statusUpdateService.getSoonToBeOverduePlanifications();
            if (!soonToBeOverdue.isEmpty()) {
                logger.warn("⚠️  {} planification(s) vont bientôt être en retard (dans les 2h)", 
                        soonToBeOverdue.size());
                
                // Envoyer des notifications de rappel
                soonToBeOverdue.forEach(planif -> {
                    statusUpdateService.notifySoonToBeOverdue(planif);
                    logger.warn("Planification ID {} - Merchandiser: {} - Magasin: {} - Date: {}", 
                            planif.getId(), 
                            planif.getMerchandiser() != null ? planif.getMerchandiser().getUsername() : "N/A",
                            planif.getMagasin() != null ? planif.getMagasin().getNom() : "N/A",
                            planif.getDateVisite());
                });
            }
        } catch (Exception e) {
            logger.error("Erreur lors de la vérification des planifications en retard imminent", e);
        }
    }

    /**
     * Exécute un rapport quotidien des statistiques (à 8h00 chaque jour)
     */
    @Scheduled(cron = "0 0 8 * * *")
    public void dailyReport() {
        logger.info("=== RAPPORT QUOTIDIEN - STATUTS DES PLANIFICATIONS ===");
        
        try {
            long overdueCount = statusUpdateService.getOverduePlanificationsCount();
            logger.info("📊 Nombre total de planifications NON_ACCOMPLIE: {}", overdueCount);
            
            if (overdueCount > 0) {
                logger.warn("⚠️  Attention: {} planification(s) marquée(s) comme NON_ACCOMPLIE", overdueCount);
            } else {
                logger.info("✅ Aucune planification en retard détectée");
            }
            
            logger.info("=== FIN DU RAPPORT QUOTIDIEN ===");
        } catch (Exception e) {
            logger.error("Erreur lors de la génération du rapport quotidien", e);
        }
    }

    /**
     * Exécute l'envoi des notifications hebdomadaires (tous les lundis à 8h00)
     * Format: secondes minutes heures jour mois jour_de_la_semaine
     * 0 0 8 * * MON = tous les lundis à 8h00
     */
    @Scheduled(cron = "0 0 8 * * MON")
    public void sendWeeklyNotificationsScheduled() {
        logger.info("=== DÉBUT - Envoi automatique des notifications hebdomadaires ===");
        
        try {
            weeklyNotificationService.sendWeeklyNotifications();
            logger.info("=== FIN - Notifications hebdomadaires envoyées automatiquement ===");
        } catch (Exception e) {
            logger.error("Erreur lors de l'envoi automatique des notifications hebdomadaires", e);
        }
    }

    /**
     * Méthode pour déclencher manuellement la mise à jour (utile pour les tests)
     */
    public void triggerManualUpdate() {
        logger.info("Déclenchement manuel de la mise à jour des statuts...");
        updateOverduePlanificationsScheduled();
    }

    /**
     * Méthode pour déclencher manuellement les notifications hebdomadaires (utile pour les tests)
     */
    public void triggerWeeklyNotifications() {
        logger.info("Déclenchement manuel des notifications hebdomadaires...");
        weeklyNotificationService.triggerWeeklyNotifications();
    }
}

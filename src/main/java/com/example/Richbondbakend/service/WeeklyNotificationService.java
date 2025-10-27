package com.example.Richbondbakend.service;

import com.example.Richbondbakend.entity.Merchendiseur;
import com.example.Richbondbakend.entity.Planification;
import com.example.Richbondbakend.entity.TypeNotification;
import com.example.Richbondbakend.repository.MerchendiseurRepository;
import com.example.Richbondbakend.repository.planifRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class WeeklyNotificationService {

    private static final Logger logger = LoggerFactory.getLogger(WeeklyNotificationService.class);

    @Autowired
    private MerchendiseurRepository merchandiserRepository;

    @Autowired
    private planifRepository planificationRepository;

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private NotificationWebSocketService webSocketService;

    /**
     * Envoie une notification hebdomadaire à tous les marchandiseurs
     * avec le nombre de planifications de la semaine
     */
    public void sendWeeklyNotifications() {
        logger.info("=== DÉBUT - Envoi des notifications hebdomadaires ===");

        try {
            // Calculer le début et la fin de la semaine courante
            LocalDateTime startOfWeek = getStartOfWeek();
            LocalDateTime endOfWeek = getEndOfWeek();

            logger.info("Période de la semaine: {} à {}", 
                       startOfWeek.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")),
                       endOfWeek.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));

            // Récupérer tous les marchandiseurs actifs
            List<Merchendiseur> merchandisers = merchandiserRepository.findAll()
                    .stream()
                    .filter(m -> "ACTIVE".equals(m.getStatus()))
                    .collect(Collectors.toList());

            logger.info("Nombre de marchandiseurs actifs: {}", merchandisers.size());

            for (Merchendiseur merchandiser : merchandisers) {
                sendWeeklyNotificationToMerchandiser(merchandiser, startOfWeek, endOfWeek);
            }

            logger.info("=== FIN - Notifications hebdomadaires envoyées ===");

        } catch (Exception e) {
            logger.error("Erreur lors de l'envoi des notifications hebdomadaires", e);
        }
    }

    /**
     * Envoie une notification hebdomadaire à un marchandiseur spécifique
     */
    private void sendWeeklyNotificationToMerchandiser(Merchendiseur merchandiser, 
                                                     LocalDateTime startOfWeek, 
                                                     LocalDateTime endOfWeek) {
        try {
            // Récupérer les planifications de la semaine pour ce marchandiseur
            List<Planification> weeklyPlanifications = planificationRepository
                    .findByMerchandiserIdAndDateVisiteBetween(
                            merchandiser.getId(), 
                            startOfWeek, 
                            endOfWeek
                    );

            int totalPlanifications = weeklyPlanifications.size();
            int planificationsPlanifiees = (int) weeklyPlanifications.stream()
                    .filter(p -> p.getStatut().toString().equals("PLANIFIEE"))
                    .count();
            int planificationsTerminees = (int) weeklyPlanifications.stream()
                    .filter(p -> p.getStatut().toString().equals("EFFECTUEE"))
                    .count();
            int planificationsEnRetard = (int) weeklyPlanifications.stream()
                    .filter(p -> p.getStatut().toString().equals("NON_ACCOMPLIE"))
                    .count();

            // Créer le message de notification
            String titre = "📅 Planning de la semaine";
            String message = createWeeklyMessage(
                    merchandiser.getPrenom(),
                    totalPlanifications,
                    planificationsPlanifiees,
                    planificationsTerminees,
                    planificationsEnRetard,
                    startOfWeek,
                    endOfWeek
            );

            // Envoyer la notification
            notificationService.createNotification(
                    merchandiser.getId(),
                    titre,
                    message,
                    TypeNotification.RAPPEL_HEBDOMADAIRE,
                    null
            );

            // Envoyer aussi via WebSocket
            if (webSocketService != null) {
                webSocketService.sendWeeklyNotification(
                        merchandiser.getId(),
                        totalPlanifications,
                        planificationsPlanifiees,
                        planificationsTerminees,
                        planificationsEnRetard
                );
            }

            logger.info("Notification hebdomadaire envoyée à {}: {} planifications cette semaine", 
                       merchandiser.getUsername(), totalPlanifications);

        } catch (Exception e) {
            logger.error("Erreur lors de l'envoi de la notification hebdomadaire à {}", 
                        merchandiser.getUsername(), e);
        }
    }

    /**
     * Crée le message de notification hebdomadaire simple
     */
    private String createWeeklyMessage(String prenom, int total, int planifiees, 
                                     int terminees, int enRetard, 
                                     LocalDateTime startOfWeek, LocalDateTime endOfWeek) {
        StringBuilder message = new StringBuilder();
        
        message.append("Bonjour ").append(prenom).append(",\n\n");
        message.append("📅 Vous avez ").append(planifiees).append(" planification(s) à effectuer cette semaine");
        message.append(" (du ").append(startOfWeek.format(DateTimeFormatter.ofPattern("dd/MM")));
        message.append(" au ").append(endOfWeek.format(DateTimeFormatter.ofPattern("dd/MM"))).append(")");
        
        if (planifiees == 0) {
            message.append("\n\n🎉 Aucune visite planifiée cette semaine. Profitez bien de votre temps libre !");
        } else {
            message.append(".\n\n💪 Bon courage pour vos visites !");
        }
        
        return message.toString();
    }

    /**
     * Calcule le début de la semaine courante (lundi)
     */
    private LocalDateTime getStartOfWeek() {
        LocalDateTime now = LocalDateTime.now();
        return now.with(DayOfWeek.MONDAY).withHour(0).withMinute(0).withSecond(0).withNano(0);
    }

    /**
     * Calcule la fin de la semaine courante (dimanche)
     */
    private LocalDateTime getEndOfWeek() {
        LocalDateTime now = LocalDateTime.now();
        return now.with(DayOfWeek.SUNDAY).withHour(23).withMinute(59).withSecond(59).withNano(999999999);
    }

    /**
     * Méthode pour déclencher manuellement les notifications hebdomadaires (utile pour les tests)
     */
    public void triggerWeeklyNotifications() {
        logger.info("Déclenchement manuel des notifications hebdomadaires...");
        sendWeeklyNotifications();
    }
}

package com.example.Richbondbakend.service;

import com.example.Richbondbakend.entity.Planification;
import com.example.Richbondbakend.entity.StatutVisite;
import com.example.Richbondbakend.repository.planifRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class PlanificationStatusUpdateService {

    private static final Logger logger = LoggerFactory.getLogger(PlanificationStatusUpdateService.class);

    @Autowired
    private planifRepository planifRepository;
    
    @Autowired
    private NotificationService notificationService;
    
    @Autowired
    private NotificationWebSocketService webSocketService;

    /**
     * Met à jour automatiquement le statut des planifications en 2 étapes :
     * - ÉTAPE 1 : Après 24h -> PLANIFIEE vers NON_ACCOMPLIE (SANS commentaire)
     * - ÉTAPE 2 : Après 48h -> Ajouter le commentaire automatique
     */
    public void updateOverduePlanifications() {
        try {
            // ========== ÉTAPE 1 : Après 24h - Changement de statut SANS commentaire ==========
            LocalDateTime threshold24h = LocalDateTime.now().minusHours(24);
            
            // Récupérer toutes les planifications PLANIFIEE qui sont en retard de plus de 24h
            List<Planification> planifications24h = planifRepository
                    .findByStatutAndDateVisiteBefore(StatutVisite.PLANIFIEE, threshold24h);

            if (!planifications24h.isEmpty()) {
                logger.info("ÉTAPE 1 : Trouvé {} planification(s) en retard de plus de 24h (changement de statut)", planifications24h.size());

                // Mettre à jour le statut SANS ajouter de commentaire
                for (Planification planification : planifications24h) {
                    planification.setStatut(StatutVisite.NON_ACCOMPLIE);

                    logger.info("Planification ID {} mise à jour: PLANIFIEE -> NON_ACCOMPLIE (date visite: {}) - SANS commentaire", 
                            planification.getId(), 
                            planification.getDateVisite());
                    
                    // Envoyer une notification de planification en retard
                    notificationService.notifyOverduePlanification(planification);
                    
                    // Envoyer aussi une notification WebSocket
                    if (webSocketService != null) {
                        webSocketService.sendOverdueNotification(
                            planification.getMerchandiser().getId(),
                            planification.getMagasin().getNom(),
                            planification.getDateVisite().toString(),
                            planification.getId()
                        );
                    }
                }

                // Sauvegarder toutes les modifications de l'étape 1
                planifRepository.saveAll(planifications24h);
                
                logger.info("ÉTAPE 1 terminée: {} planification(s) marquée(s) comme NON_ACCOMPLIE (sans commentaire)", 
                        planifications24h.size());
            } else {
                logger.info("ÉTAPE 1 : Aucune planification en retard de plus de 24h trouvée");
            }

            // ========== ÉTAPE 2 : Après 48h - Ajout du commentaire automatique ==========
            LocalDateTime threshold48h = LocalDateTime.now().minusHours(48);
            
            // Récupérer toutes les planifications NON_ACCOMPLIE qui sont en retard de plus de 48h
            // et qui n'ont PAS encore de commentaire automatique
            List<Planification> planifications48h = planifRepository
                    .findByStatutAndDateVisiteBefore(StatutVisite.NON_ACCOMPLIE, threshold48h);

            if (!planifications48h.isEmpty()) {
                logger.info("ÉTAPE 2 : Trouvé {} planification(s) NON_ACCOMPLIE en retard de plus de 48h (ajout commentaire)", planifications48h.size());

                int commentairesAjoutes = 0;
                for (Planification planification : planifications48h) {
                    // Vérifier si le commentaire automatique n'a pas déjà été ajouté
                    String commentaireActuel = planification.getCommentaire();
                    boolean commentaireDejaAjoute = commentaireActuel != null && 
                                                    commentaireActuel.contains("Planification en retard de plus de 48h");
                    
                    if (!commentaireDejaAjoute) {
                        // Ajouter le commentaire automatique
                        String commentaire = String.format("Statut mis à jour automatiquement le %s - Planification en retard de plus de 48h", 
                                LocalDateTime.now());
                        
                        if (commentaireActuel == null || commentaireActuel.isEmpty()) {
                            planification.setCommentaire(commentaire);
                        } else {
                            planification.setCommentaire(commentaireActuel + "\n" + commentaire);
                        }
                        
                        commentairesAjoutes++;
                        logger.info("Planification ID {} : Commentaire automatique ajouté (en retard depuis 48h+)", 
                                planification.getId());
                    }
                }

                // Sauvegarder toutes les modifications de l'étape 2
                if (commentairesAjoutes > 0) {
                    planifRepository.saveAll(planifications48h);
                    logger.info("ÉTAPE 2 terminée: {} commentaire(s) ajouté(s) aux planifications en retard de plus de 48h", 
                            commentairesAjoutes);
                } else {
                    logger.info("ÉTAPE 2 : Toutes les planifications NON_ACCOMPLIE de 48h+ ont déjà leur commentaire");
                }
            } else {
                logger.info("ÉTAPE 2 : Aucune planification NON_ACCOMPLIE en retard de plus de 48h trouvée");
            }

        } catch (Exception e) {
            logger.error("Erreur lors de la mise à jour automatique des statuts de planification", e);
        }
    }

    /**
     * Met à jour une planification spécifique vers NON_ACCOMPLIE
     * @param planificationId ID de la planification à mettre à jour
     * @return true si la mise à jour a réussi, false sinon
     */
    public boolean markPlanificationAsOverdue(Long planificationId) {
        try {
            Planification planification = planifRepository.findById(planificationId).orElse(null);
            
            if (planification == null) {
                logger.warn("Planification avec l'ID {} non trouvée", planificationId);
                return false;
            }

            if (planification.getStatut() != StatutVisite.PLANIFIEE) {
                logger.warn("Planification ID {} n'est pas en statut PLANIFIEE (statut actuel: {})", 
                        planificationId, planification.getStatut());
                return false;
            }

            StatutVisite ancienStatut = planification.getStatut();
            planification.setStatut(StatutVisite.NON_ACCOMPLIE);
            
            // Ajouter un commentaire
            String commentaire = String.format("Marquée comme NON_ACCOMPLIE le %s - Délai dépassé", 
                    LocalDateTime.now());
            
            if (planification.getCommentaire() == null || planification.getCommentaire().isEmpty()) {
                planification.setCommentaire(commentaire);
            } else {
                planification.setCommentaire(planification.getCommentaire() + "\n" + commentaire);
            }

            planifRepository.save(planification);
            
            // Envoyer une notification de planification en retard
            notificationService.notifyOverduePlanification(planification);
            
            // Envoyer aussi une notification WebSocket
            if (webSocketService != null) {
                webSocketService.sendOverdueNotification(
                    planification.getMerchandiser().getId(),
                    planification.getMagasin().getNom(),
                    planification.getDateVisite().toString(),
                    planification.getId()
                );
            }
            
            logger.info("Planification ID {} marquée comme NON_ACCOMPLIE manuellement", planificationId);
            return true;

        } catch (Exception e) {
            logger.error("Erreur lors de la mise à jour manuelle de la planification ID {}", planificationId, e);
            return false;
        }
    }

    /**
     * Récupère les statistiques des planifications en retard
     * @return nombre de planifications NON_ACCOMPLIE
     */
    public long getOverduePlanificationsCount() {
        return planifRepository.countByStatut(StatutVisite.NON_ACCOMPLIE);
    }

    /**
     * Récupère toutes les planifications NON_ACCOMPLIE
     * @return liste des planifications NON_ACCOMPLIE
     */
    public List<Planification> getOverduePlanifications() {
        return planifRepository.findByStatut(StatutVisite.NON_ACCOMPLIE);
    }

    /**
     * Récupère les planifications qui vont bientôt être en retard (dans les 2 prochaines heures)
     * @return liste des planifications qui vont être en retard
     */
    public List<Planification> getSoonToBeOverduePlanifications() {
        LocalDateTime soonThreshold = LocalDateTime.now().plusHours(2);
        LocalDateTime now = LocalDateTime.now();
        
        return planifRepository.findByStatutAndDateVisiteBetween(
                StatutVisite.PLANIFIEE, now, soonThreshold);
    }
    
    /**
     * Notifier qu'une planification va bientôt être en retard
     */
    public void notifySoonToBeOverdue(Planification planification) {
        notificationService.notifySoonToBeOverdue(planification);
        
        // Envoyer aussi une notification WebSocket
        if (webSocketService != null) {
            webSocketService.sendReminderNotification(
                planification.getMerchandiser().getId(),
                planification.getMagasin().getNom(),
                planification.getDateVisite().toString(),
                planification.getId()
            );
        }
    }
}

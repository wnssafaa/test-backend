package com.example.Richbondbakend.service;

import com.example.Richbondbakend.entity.Planification;
import com.example.Richbondbakend.entity.StatutVisite;
import com.example.Richbondbakend.repository.planifRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class PlanificationServiceImpl implements PlanificationService {

    @Autowired
    private planifRepository planificationRepository;

//    @Override
//    public List<Planification> findByMerchandiserIdAndDateVisiteBetween(Long merchandiserId, LocalDateTime start, LocalDateTime end) {
//        return List.of();
//    }

    @Override
    public Planification savePlanification(Planification planification) {
        LocalDateTime dateDebut = planification.getDateVisite();
        LocalDateTime dateFin = dateDebut.plusMinutes((long)(planification.getDureeVisite() * 60));

        boolean conflit = isPlanificationChevauchante(planification.getMerchandiser().getId(), dateDebut, dateFin);
        if (conflit) {
            throw new RuntimeException("Conflit de planification : le merchandiser a déjà une visite à cette heure.");
        }

        return planificationRepository.save(planification);
    }


    @Override
    public Planification updatePlanification(Long id, Planification planification) {
        Optional<Planification> existing = planificationRepository.findById(id);
        if (existing.isPresent()) {
            Planification existingPlanif = existing.get();

            // Mettre à jour seulement les champs fournis, en gardant les autres intacts
            if (planification.getStatut() != null) {
                existingPlanif.setStatut(planification.getStatut());
            }
            if (planification.getCommentaire() != null) {
                existingPlanif.setCommentaire(planification.getCommentaire());
            }
            if (planification.getDureeVisite() != null) {
                existingPlanif.setDureeVisite(planification.getDureeVisite());
            }
            if (planification.getDateVisite() != null) {
                existingPlanif.setDateVisite(planification.getDateVisite());
            }
            // Ne pas modifier magasin et merchandiser car ils sont requis

            return planificationRepository.save(existingPlanif);
        }
        throw new RuntimeException("Planification non trouvée avec ID: " + id);
    }
    @Override
    public void deletePlanification(Long id) {
        planificationRepository.deleteById(id);
    }

    @Override
    public Planification getPlanificationById(Long id) {
        return planificationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Planification non trouvée avec ID: " + id));
    }




    @Override
    public List<Planification> getAllPlanifications() {
        return planificationRepository.findAll();
    }

//    @Override
//    public List<Planification> getPlanificationsByMerchandiserId(Long merchandiserId) {
//        return planificationRepository.findByMerchandiserId(merchandiserId);
//    }

    @Override
    public List<Planification> getPlanificationsByMagasinId(Long magasinId) {
        return planificationRepository.findByMagasinId(magasinId);
    }

    @Override
    public List<Planification> getPlanificationsByDate(LocalDateTime dateVisite) {
        return planificationRepository.findByDateVisite(dateVisite);
    }

    @Override
    public List<Planification> getPlanificationsBetweenDates(LocalDateTime start, LocalDateTime end) {
        return planificationRepository.findByDateVisiteBetween(start, end);
    }

    @Override
    public List<Planification> getPlanificationsByValidationStatus(boolean valide) {
        return planificationRepository.findByValide(valide);
    }

    @Override
    public List<Planification> getPlanificationsByStatut(String statut) {
        StatutVisite s;
        try {
            s = StatutVisite.valueOf(statut);
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("Statut non reconnu : " + statut);
        }
        return planificationRepository.findByStatut(s);
    }

    @Override
    public Planification validerPlanification(Long id) {
        Planification planif = getPlanificationById(id);
        planif.setValide(true);
        return planificationRepository.save(planif);
    }

    @Override
    public List<Planification> getPlanningHebdomadaire(Long merchandiserId, LocalDateTime startOfWeek) {
        LocalDateTime endOfWeek = startOfWeek.plusDays(6);
        return planificationRepository.findByMerchandiserIdAndDateVisiteBetween(merchandiserId, startOfWeek, endOfWeek);
    }

    @Override
    public List<Planification> getPlanningJournalier(Long merchandiserId, LocalDateTime date) {
        LocalDateTime startOfDay = date.withHour(0).withMinute(0);
        LocalDateTime endOfDay = date.withHour(23).withMinute(59);
        return planificationRepository.findByMerchandiserIdAndDateVisiteBetween(merchandiserId, startOfDay, endOfDay);
    }

    @Override
    public List<Planification> getPlanificationsAujourdhui(Long merchandiserId) {
        System.out.println("=== DEBUG getPlanificationsAujourdhui ===");
        System.out.println("Merchandiser ID: " + merchandiserId);
        System.out.println("Date aujourd'hui: " + LocalDateTime.now());
        
        // Utiliser la nouvelle requête native qui compare seulement la date (pas l'heure)
        List<Planification> result = planificationRepository.findTodayPlanificationsByMerchandiserId(merchandiserId);
        
        System.out.println("Nombre de planifications trouvées: " + result.size());
        for (Planification p : result) {
            System.out.println("Planification ID: " + p.getId() + 
                             ", Date: " + p.getDateVisite() + 
                             ", Statut: " + p.getStatut());
        }
        System.out.println("=== FIN DEBUG ===");
        
        return result;
    }
    @Override
    public List<Planification> findByMerchandiserIdAndDateVisiteBetween(Long merchandiserId, LocalDateTime start, LocalDateTime end) {
        return planificationRepository.findByMerchandiserIdAndDateVisiteBetween(merchandiserId, start, end);
    }
    @Override
    public boolean isPlanificationChevauchante(Long merchandiserId, LocalDateTime dateDebut, LocalDateTime dateFin) {
        // Vérifier que la date de fin est après la date de début
        if (dateFin.isBefore(dateDebut)) {
            throw new IllegalArgumentException("La date de fin doit être après la date de début");
        }

        // Récupère les planifications du merchandiser dans la plage demandée
        List<Planification> planifsExistantes = planificationRepository.findByMerchandiserIdAndDateVisiteBetween(
                merchandiserId,
                dateDebut.minusDays(1), // Chercher un jour avant pour couvrir les chevauchements
                dateFin.plusDays(1)    // Chercher un jour après pour couvrir les chevauchements
        );

        for (Planification p : planifsExistantes) {
            LocalDateTime pDebut = p.getDateVisite();
            LocalDateTime pFin = pDebut.plusMinutes((long)(p.getDureeVisite() * 60));

            // Vérifier chevauchement : (startA < endB) && (endA > startB)
            if (dateDebut.isBefore(pFin) && dateFin.isAfter(pDebut)) {
                return true; // Conflit détecté
            }
        }

        return false; // Aucun conflit
    }

    @Override
    public Planification findNextByMarchandiseurId(Long marchandiseurId) {
        return null;
    }
    @Override
    public List<Planification> getPlanificationsByMerchandiserId(Long merchandiserId) {
        return planificationRepository.findByMerchandiserId(merchandiserId); // ✅ Correct
    }



}

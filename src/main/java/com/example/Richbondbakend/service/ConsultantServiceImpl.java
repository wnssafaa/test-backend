package com.example.Richbondbakend.service;

import com.example.Richbondbakend.entity.*;
import com.example.Richbondbakend.repository.ConsultantRepository;
import com.example.Richbondbakend.repository.planifRepository;
import com.example.Richbondbakend.repository.MerchendiseurRepository;
import com.example.Richbondbakend.repository.ResponsableAnimateurRepository;
import com.example.Richbondbakend.repository.SuperviseurRepository;
import com.example.Richbondbakend.repository.MagasinRepository;
import com.example.Richbondbakend.repository.NotificationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.HashMap;
import java.util.Map;

@Service
public class ConsultantServiceImpl implements ConsultantService {

    @Autowired
    private ConsultantRepository consultantRepository;

    @Autowired
    private planifRepository planificationRepository;

    @Autowired
    private MerchendiseurRepository merchandiseurRepository;

    @Autowired
    private ResponsableAnimateurRepository responsableAnimateurRepository;

    @Autowired
    private SuperviseurRepository superviseurRepository;

    @Autowired
    private MagasinRepository magasinRepository;

    @Autowired
    private NotificationRepository notificationRepository;

    // CRUD Operations
    @Override
    public Consultant saveConsultant(Consultant consultant) {
        return consultantRepository.save(consultant);
    }

    @Override
    public List<Consultant> getAllConsultants() {
        return consultantRepository.findAll();
    }

    @Override
    public Optional<Consultant> getConsultantById(Long id) {
        return consultantRepository.findById(id);
    }

    @Override
    public Consultant updateConsultant(Long id, Consultant consultant) {
        if (consultantRepository.existsById(id)) {
            consultant.setId(id);
            return consultantRepository.save(consultant);
        }
        throw new RuntimeException("Consultant non trouvé avec l'id : " + id);
    }

    @Override
    public void deleteConsultant(Long id) {
        consultantRepository.deleteById(id);
    }

    // Recherche et filtrage
    @Override
    public List<Consultant> searchConsultants(String searchTerm) {
        return consultantRepository.findByNomContainingIgnoreCaseOrPrenomContainingIgnoreCase(searchTerm, searchTerm);
    }

    @Override
    public List<Consultant> getConsultantsByRegion(String region) {
        return consultantRepository.findByRegion(region);
    }

    @Override
    public List<Consultant> getConsultantsByVille(String ville) {
        return consultantRepository.findByVille(ville);
    }

    @Override
    public List<Consultant> getConsultantsByStatus(String status) {
        return consultantRepository.findByStatus(status);
    }

    @Override
    public List<Consultant> getConsultantsBySpecialite(String specialite) {
        return consultantRepository.findBySpecialiteContainingIgnoreCase(specialite);
    }

    @Override
    public List<Consultant> getConsultantsByNiveauAcces(String niveauAcces) {
        return consultantRepository.findByNiveauAcces(niveauAcces);
    }

    // ===== ACCÈS LECTURE SEULE (MÊME QUE ADMIN) =====

    // Planifications
    @Override
    public List<Planification> getAllPlanificationsForConsultant(Long consultantId) {
        validateConsultantAccess(consultantId);
        return planificationRepository.findAll();
    }

    @Override
    public List<Planification> getPlanificationsByRegionForConsultant(Long consultantId, String region) {
        validateConsultantAccess(consultantId);
        return planificationRepository.findByDateVisiteBetween(
            LocalDateTime.now().minusYears(1),
            LocalDateTime.now().plusYears(1)
        );
    }

    @Override
    public List<Planification> getPlanificationsByDateRangeForConsultant(Long consultantId, String startDate, String endDate) {
        validateConsultantAccess(consultantId);
        LocalDateTime start = LocalDateTime.parse(startDate + "T00:00:00");
        LocalDateTime end = LocalDateTime.parse(endDate + "T23:59:59");
        return planificationRepository.findByDateVisiteBetween(start, end);
    }

    @Override
    public List<Planification> getPlanificationsByStatutForConsultant(Long consultantId, String statut) {
        validateConsultantAccess(consultantId);
        return planificationRepository.findByStatut(com.example.Richbondbakend.entity.StatutVisite.valueOf(statut));
    }

    @Override
    public List<Planification> getPlanificationsByMerchandiseurForConsultant(Long consultantId, Long merchandiseurId) {
        validateConsultantAccess(consultantId);
        return planificationRepository.findByMerchandiserId(merchandiseurId);
    }

    @Override
    public List<Planification> getPlanificationsAujourdhuiForConsultant(Long consultantId) {
        validateConsultantAccess(consultantId);
        LocalDateTime aujourdhui = LocalDateTime.now();
        LocalDateTime startOfDay = aujourdhui.withHour(0).withMinute(0).withSecond(0).withNano(0);
        LocalDateTime endOfDay = aujourdhui.withHour(23).withMinute(59).withSecond(59).withNano(999999999);
        return planificationRepository.findByDateVisiteBetween(startOfDay, endOfDay);
    }

    // Marchandiseurs
    @Override
    public List<Merchendiseur> getAllMerchandiseursForConsultant(Long consultantId) {
        validateConsultantAccess(consultantId);
        return merchandiseurRepository.findAll();
    }

    @Override
    public List<Merchendiseur> getMerchandiseursByRegionForConsultant(Long consultantId, String region) {
        validateConsultantAccess(consultantId);
        return merchandiseurRepository.findByRegion(region);
    }

    @Override
    public List<Merchendiseur> getMerchandiseursByStatusForConsultant(Long consultantId, String status) {
        validateConsultantAccess(consultantId);
        // Utiliser la méthode existante du repository
        return merchandiseurRepository.findAll().stream()
            .filter(m -> status.equals(m.getStatus()))
            .collect(java.util.stream.Collectors.toList());
    }

    @Override
    public Merchendiseur getMerchandiseurByIdForConsultant(Long consultantId, Long merchandiseurId) {
        validateConsultantAccess(consultantId);
        return merchandiseurRepository.findById(merchandiseurId)
            .orElseThrow(() -> new RuntimeException("Merchandiseur non trouvé"));
    }

    // Responsables/Animateurs
    @Override
    public List<ResponsableAnimateur> getAllResponsableAnimateursForConsultant(Long consultantId) {
        validateConsultantAccess(consultantId);
        return responsableAnimateurRepository.findAll();
    }

    @Override
    public List<ResponsableAnimateur> getResponsableAnimateursByRegionForConsultant(Long consultantId, String region) {
        validateConsultantAccess(consultantId);
        return responsableAnimateurRepository.findByRegion(region);
    }

    @Override
    public ResponsableAnimateur getResponsableAnimateurByIdForConsultant(Long consultantId, Long responsableId) {
        validateConsultantAccess(consultantId);
        return responsableAnimateurRepository.findById(responsableId)
            .orElseThrow(() -> new RuntimeException("ResponsableAnimateur non trouvé"));
    }

    // Superviseurs
    @Override
    public List<com.example.Richbondbakend.entity.superviseur> getAllSuperviseursForConsultant(Long consultantId) {
        validateConsultantAccess(consultantId);
        return superviseurRepository.findAll();
    }

    @Override
    public com.example.Richbondbakend.entity.superviseur getSuperviseurByIdForConsultant(Long consultantId, Long superviseurId) {
        validateConsultantAccess(consultantId);
        return superviseurRepository.findById(superviseurId)
            .orElseThrow(() -> new RuntimeException("Superviseur non trouvé"));
    }

    // Magasins
    @Override
    public List<com.example.Richbondbakend.entity.Magasin> getAllMagasinsForConsultant(Long consultantId) {
        validateConsultantAccess(consultantId);
        return magasinRepository.findAll();
    }

    @Override
    public List<com.example.Richbondbakend.entity.Magasin> getMagasinsByRegionForConsultant(Long consultantId, String region) {
        validateConsultantAccess(consultantId);
        try {
            Region regionEnum = Region.valueOf(region.toUpperCase());
            return magasinRepository.findByRegion(regionEnum);
        } catch (IllegalArgumentException e) {
            // Si la région n'existe pas dans l'enum, retourner tous les magasins
            return magasinRepository.findAll();
        }
    }

    @Override
    public com.example.Richbondbakend.entity.Magasin getMagasinByIdForConsultant(Long consultantId, Long magasinId) {
        validateConsultantAccess(consultantId);
        return magasinRepository.findById(magasinId)
            .orElseThrow(() -> new RuntimeException("Magasin non trouvé"));
    }

    // Notifications
    @Override
    public List<Notification> getAllNotificationsForConsultant(Long consultantId) {
        validateConsultantAccess(consultantId);
        return notificationRepository.findAll();
    }

    @Override
    public List<Notification> getNotificationsByMerchandiseurForConsultant(Long consultantId, Long merchandiseurId) {
        validateConsultantAccess(consultantId);
        return notificationRepository.findByMerchandiserId(merchandiseurId);
    }

    @Override
    public Long getUnreadNotificationsCountForConsultant(Long consultantId) {
        validateConsultantAccess(consultantId);
        return notificationRepository.findAll().stream()
            .filter(n -> n.getStatut() == com.example.Richbondbakend.entity.StatutNotification.NON_LU)
            .count();
    }

    // Statistiques
    @Override
    public Object getDashboardStatistics(Long consultantId) {
        validateConsultantAccess(consultantId);

        Map<String, Object> stats = new HashMap<>();
        stats.put("totalPlanifications", planificationRepository.count());
        stats.put("totalMerchandiseurs", merchandiseurRepository.count());
        stats.put("totalResponsables", responsableAnimateurRepository.count());
        stats.put("totalSuperviseurs", superviseurRepository.count());
        stats.put("totalMagasins", magasinRepository.count());
        stats.put("totalNotifications", notificationRepository.count());
        stats.put("unreadNotifications", getUnreadNotificationsCountForConsultant(consultantId));

        return stats;
    }

    @Override
    public Object getPlanificationStatistics(Long consultantId) {
        validateConsultantAccess(consultantId);

        Map<String, Object> stats = new HashMap<>();
        stats.put("totalPlanifications", planificationRepository.count());
        stats.put("planificationsAujourdhui", getPlanificationsAujourdhuiForConsultant(consultantId).size());
        stats.put("planificationsEffectuees", planificationRepository.countByStatut(com.example.Richbondbakend.entity.StatutVisite.EFFECTUEE));
        stats.put("planificationsPlanifiees", planificationRepository.countByStatut(com.example.Richbondbakend.entity.StatutVisite.PLANIFIEE));
        stats.put("planificationsEnCours", planificationRepository.countByStatut(com.example.Richbondbakend.entity.StatutVisite.EN_COURS));

        return stats;
    }

    @Override
    public Object getMerchandiseurStatistics(Long consultantId) {
        validateConsultantAccess(consultantId);

        Map<String, Object> stats = new HashMap<>();
        stats.put("totalMerchandiseurs", merchandiseurRepository.count());
        
        long actifs = merchandiseurRepository.findAll().stream()
            .filter(m -> "ACTIVE".equals(m.getStatus()))
            .count();
        long inactifs = merchandiseurRepository.findAll().stream()
            .filter(m -> "INACTIVE".equals(m.getStatus()))
            .count();
            
        stats.put("merchandiseursActifs", actifs);
        stats.put("merchandiseursInactifs", inactifs);

        return stats;
    }

    @Override
    public Object getRegionalStatistics(Long consultantId) {
        validateConsultantAccess(consultantId);

        Map<String, Object> stats = new HashMap<>();
        
        // Compter les marchandiseurs par région
        Map<String, Long> marchandiseursParRegion = merchandiseurRepository.findAll().stream()
            .collect(java.util.stream.Collectors.groupingBy(
                m -> m.getRegion() != null ? m.getRegion() : "Non défini",
                java.util.stream.Collectors.counting()
            ));
        
        // Compter les magasins par région
        Map<String, Long> magasinsParRegion = magasinRepository.findAll().stream()
            .collect(java.util.stream.Collectors.groupingBy(
                m -> m.getRegion() != null ? m.getRegion().toString() : "Non défini",
                java.util.stream.Collectors.counting()
            ));
        
        stats.put("regions", marchandiseursParRegion);
        stats.put("magasinsParRegion", magasinsParRegion);

        return stats;
    }

    // Permissions
    @Override
    public boolean canAccessRegion(Long consultantId, String region) {
        return isConsultantActive(consultantId);
    }

    @Override
    public boolean canAccessMerchandiseur(Long consultantId, Long merchandiseurId) {
        return isConsultantActive(consultantId) && merchandiseurRepository.existsById(merchandiseurId);
    }

    @Override
    public boolean canAccessPlanification(Long consultantId, Long planificationId) {
        return isConsultantActive(consultantId) && planificationRepository.existsById(planificationId);
    }

    // Validation
    @Override
    public boolean isConsultantActive(Long id) {
        Optional<Consultant> consultant = consultantRepository.findById(id);
        return consultant.isPresent() && "ACTIVE".equals(consultant.get().getStatus());
    }

    @Override
    public boolean isConsultationPeriodValid(Long consultantId) {
        Optional<Consultant> consultant = consultantRepository.findById(consultantId);
        if (!consultant.isPresent()) return false;

        Consultant c = consultant.get();
        LocalDateTime now = LocalDateTime.now();

        if (c.getDateDebutConsultation() != null && now.isBefore(c.getDateDebutConsultation())) {
            return false;
        }

        if (c.getDateFinConsultation() != null && now.isAfter(c.getDateFinConsultation())) {
            return false;
        }

        return true;
    }

    // Statistiques
    @Override
    public long countConsultants() {
        return consultantRepository.count();
    }

    @Override
    public long countConsultantsByRegion(String region) {
        return consultantRepository.findByRegion(region).size();
    }

    @Override
    public long countConsultantsByStatus(String status) {
        return consultantRepository.findByStatus(status).size();
    }

    @Override
    public long countConsultantsBySpecialite(String specialite) {
        return consultantRepository.findBySpecialiteContainingIgnoreCase(specialite).size();
    }

    // Méthode privée pour valider l'accès consultant
    private void validateConsultantAccess(Long consultantId) {
        if (!isConsultantActive(consultantId)) {
            throw new RuntimeException("Consultant non trouvé ou inactif");
        }
    }
}

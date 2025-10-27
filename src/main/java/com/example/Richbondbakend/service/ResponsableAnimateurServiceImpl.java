package com.example.Richbondbakend.service;

import com.example.Richbondbakend.entity.ResponsableAnimateur;
import com.example.Richbondbakend.entity.Planification;
import com.example.Richbondbakend.repository.ResponsableAnimateurRepository;
import com.example.Richbondbakend.repository.planifRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class ResponsableAnimateurServiceImpl implements ResponsableAnimateurService {
    
    @Autowired
    private ResponsableAnimateurRepository responsableAnimateurRepository;
    
    @Autowired
    private planifRepository planificationRepository;
    
    @Override
    public ResponsableAnimateur saveResponsableAnimateur(ResponsableAnimateur responsableAnimateur) {
        return responsableAnimateurRepository.save(responsableAnimateur);
    }
    
    @Override
    public List<ResponsableAnimateur> getAllResponsableAnimateurs() {
        return responsableAnimateurRepository.findAll();
    }
    
    @Override
    public Optional<ResponsableAnimateur> getResponsableAnimateurById(Long id) {
        return responsableAnimateurRepository.findById(id);
    }
    
    @Override
    public ResponsableAnimateur updateResponsableAnimateur(Long id, ResponsableAnimateur responsableAnimateur) {
        if (responsableAnimateurRepository.existsById(id)) {
            responsableAnimateur.setId(id);
            return responsableAnimateurRepository.save(responsableAnimateur);
        }
        throw new RuntimeException("ResponsableAnimateur non trouvé avec l'id : " + id);
    }
    
    @Override
    public void deleteResponsableAnimateur(Long id) {
        responsableAnimateurRepository.deleteById(id);
    }
    
    @Override
    public List<ResponsableAnimateur> searchResponsableAnimateurs(String searchTerm) {
        return responsableAnimateurRepository.findByNomContainingIgnoreCaseOrPrenomContainingIgnoreCase(searchTerm, searchTerm);
    }
    
    @Override
    public List<ResponsableAnimateur> getResponsableAnimateursByRegion(String region) {
        return responsableAnimateurRepository.findByRegion(region);
    }
    
    @Override
    public List<ResponsableAnimateur> getResponsableAnimateursByVille(String ville) {
        return responsableAnimateurRepository.findByVille(ville);
    }
    
    @Override
    public List<ResponsableAnimateur> getResponsableAnimateursByStatus(String status) {
        return responsableAnimateurRepository.findByStatus(status);
    }
    
    @Override
    public List<ResponsableAnimateur> getResponsableAnimateursBySuperviseur(Long superviseurId) {
        return responsableAnimateurRepository.findBySuperviseurId(superviseurId);
    }
    
    @Override
    public List<Planification> getPlanificationsByResponsableAnimateur(Long responsableId) {
        return planificationRepository.findByMerchandiserId(responsableId);
    }
    
    @Override
    public List<Planification> getPlanificationsAujourdhui(Long responsableId) {
        LocalDateTime aujourdhui = LocalDateTime.now();
        LocalDateTime startOfDay = aujourdhui.withHour(0).withMinute(0).withSecond(0).withNano(0);
        LocalDateTime endOfDay = aujourdhui.withHour(23).withMinute(59).withSecond(59).withNano(999999999);
        
        return planificationRepository.findByMerchandiserIdAndDateVisiteBetween(responsableId, startOfDay, endOfDay);
    }
    
    @Override
    public List<Planification> getPlanificationsByDate(Long responsableId, String date) {
        // Implémentation pour récupérer les planifications par date
        return planificationRepository.findByMerchandiserId(responsableId);
    }
    
    @Override
    public List<Planification> getPlanificationsByStatut(Long responsableId, String statut) {
        return planificationRepository.findByMerchandiserIdAndStatut(responsableId, 
            com.example.Richbondbakend.entity.StatutVisite.valueOf(statut));
    }
    
    @Override
    public List<Long> getMagasinIdsByResponsableAnimateur(Long responsableId) {
        Optional<ResponsableAnimateur> responsable = responsableAnimateurRepository.findById(responsableId);
        return responsable.map(ResponsableAnimateur::getMagasinIds).orElse(List.of());
    }
    
    @Override
    public void assignMagasinsToResponsableAnimateur(Long responsableId, List<Long> magasinIds) {
        Optional<ResponsableAnimateur> responsable = responsableAnimateurRepository.findById(responsableId);
        if (responsable.isPresent()) {
            ResponsableAnimateur r = responsable.get();
            r.setMagasinIds(magasinIds);
            responsableAnimateurRepository.save(r);
        }
    }
    
    @Override
    public List<String> getMarquesByResponsableAnimateur(Long responsableId) {
        Optional<ResponsableAnimateur> responsable = responsableAnimateurRepository.findById(responsableId);
        return responsable.map(ResponsableAnimateur::getMarques).orElse(List.of());
    }
    
    @Override
    public List<String> getEnseignesByResponsableAnimateur(Long responsableId) {
        Optional<ResponsableAnimateur> responsable = responsableAnimateurRepository.findById(responsableId);
        return responsable.map(ResponsableAnimateur::getEnseignes).orElse(List.of());
    }
    
    @Override
    public void assignMarquesToResponsableAnimateur(Long responsableId, List<String> marques) {
        Optional<ResponsableAnimateur> responsable = responsableAnimateurRepository.findById(responsableId);
        if (responsable.isPresent()) {
            ResponsableAnimateur r = responsable.get();
            r.setMarques(marques);
            responsableAnimateurRepository.save(r);
        }
    }
    
    @Override
    public void assignEnseignesToResponsableAnimateur(Long responsableId, List<String> enseignes) {
        Optional<ResponsableAnimateur> responsable = responsableAnimateurRepository.findById(responsableId);
        if (responsable.isPresent()) {
            ResponsableAnimateur r = responsable.get();
            r.setEnseignes(enseignes);
            responsableAnimateurRepository.save(r);
        }
    }
    
    @Override
    public long countResponsableAnimateurs() {
        return responsableAnimateurRepository.count();
    }
    
    @Override
    public long countResponsableAnimateursByRegion(String region) {
        return responsableAnimateurRepository.findByRegion(region).size();
    }
    
    @Override
    public long countResponsableAnimateursByStatus(String status) {
        return responsableAnimateurRepository.findByStatus(status).size();
    }
    
    @Override
    public boolean isResponsableAnimateurActive(Long id) {
        Optional<ResponsableAnimateur> responsable = responsableAnimateurRepository.findById(id);
        return responsable.isPresent() && "ACTIVE".equals(responsable.get().getStatus());
    }
    
    @Override
    public boolean canAccessRegion(Long responsableId, String region) {
        // Les responsables/animateurs ont accès à toutes les régions
        return isResponsableAnimateurActive(responsableId);
    }
    
    @Override
    public boolean canAccessMagasin(Long responsableId, Long magasinId) {
        List<Long> magasinIds = getMagasinIdsByResponsableAnimateur(responsableId);
        return magasinIds.contains(magasinId);
    }
}







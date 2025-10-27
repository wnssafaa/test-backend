package com.example.Richbondbakend.service;

import com.example.Richbondbakend.dto.RelevePrixDTO;
import com.example.Richbondbakend.dto.RelevePrixRequestDTO;
import com.example.Richbondbakend.dto.RelevePrixImageFileDTO;
import com.example.Richbondbakend.dto.RelevePrixWithImagesDTO;
import com.example.Richbondbakend.entity.Merchendiseur;
import com.example.Richbondbakend.entity.Planification;
import com.example.Richbondbakend.entity.RelevePrix;
import com.example.Richbondbakend.entity.RelevePrixImageFile;
import com.example.Richbondbakend.repository.MerchendiseurRepository;
import com.example.Richbondbakend.repository.RelevePrixRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class RelevePrixService {
    
    private static final Logger logger = LoggerFactory.getLogger(RelevePrixService.class);
    
    @Autowired
    private RelevePrixRepository relevePrixRepository;
    
    @Autowired
    private MerchendiseurRepository merchandiserRepository;
    
    @Autowired
    private PlanificationService planificationService;
    
    @Autowired
    private RelevePrixImageService relevePrixImageService;
    
    /**
     * Créer ou mettre à jour un relevé de prix
     */
    public RelevePrix saveRelevePrix(RelevePrixRequestDTO request) {
        try {
            logger.info("Sauvegarde du relevé de prix pour merchandiser {} et planification {}", 
                       request.getMerchandiserId(), request.getPlanificationId());
            
            // Vérifier que le merchandiser existe
            Merchendiseur merchandiser = merchandiserRepository.findById(request.getMerchandiserId())
                .orElseThrow(() -> new RuntimeException("Merchandiser non trouvé avec l'ID: " + request.getMerchandiserId()));
            
            // Vérifier que la planification existe
            Planification planification = planificationService.getPlanificationById(request.getPlanificationId());
            
            // Vérifier si un relevé existe déjà pour cette marque
            Optional<RelevePrix> existingReleve = relevePrixRepository.findByMerchandiserAndPlanificationAndMarque(
                request.getMerchandiserId(), 
                request.getPlanificationId(), 
                request.getMarqueNom()
            );
            
            RelevePrix relevePrix;
            if (existingReleve.isPresent()) {
                // Mettre à jour le relevé existant
                relevePrix = existingReleve.get();
                relevePrix.setPrix(request.getPrix());
                relevePrix.setCategorie(request.getCategorie());
                relevePrix.setRemarque(request.getRemarque());
                // Supprimer les anciennes images
                relevePrixImageService.deleteAllImagesByRelevePrix(relevePrix.getId());
                logger.info("Mise à jour du relevé existant ID: {}", relevePrix.getId());
            } else {
                // Créer un nouveau relevé
                relevePrix = new RelevePrix();
                relevePrix.setMerchandiser(merchandiser);
                relevePrix.setPlanification(planification);
                relevePrix.setMarqueNom(request.getMarqueNom());
                relevePrix.setPrix(request.getPrix());
                relevePrix.setCategorie(request.getCategorie());
                relevePrix.setRemarque(request.getRemarque());
                logger.info("Création d'un nouveau relevé pour la marque: {}", request.getMarqueNom());
            }
            
            // Note: Les images sont maintenant gérées via l'endpoint dédié /api/releve-prix/{id}/images
            // L'ancien système d'URLs d'images est conservé pour la compatibilité mais n'est plus utilisé
            
            RelevePrix saved = relevePrixRepository.save(relevePrix);
            logger.info("Relevé de prix sauvegardé avec succès, ID: {}", saved.getId());
            
            return saved;
        } catch (Exception e) {
            logger.error("Erreur lors de la sauvegarde du relevé de prix", e);
            throw e;
        }
    }
    
    /**
     * Récupérer les relevés de prix d'un merchandiser pour une planification
     */
    public List<RelevePrixDTO> getRelevesByMerchandiserAndPlanification(Long merchandiserId, Long planificationId) {
        try {
            logger.info("Récupération des relevés pour merchandiser {} et planification {}", 
                       merchandiserId, planificationId);
            
            List<RelevePrix> releves = relevePrixRepository.findByMerchandiserIdAndPlanificationIdWithImages(merchandiserId, planificationId);
            List<RelevePrixDTO> dtos = releves.stream().map(this::convertToDTO).collect(Collectors.toList());
            
            logger.info("Trouvé {} relevés pour cette combinaison", dtos.size());
            return dtos;
        } catch (Exception e) {
            logger.error("Erreur lors de la récupération des relevés", e);
            throw e;
        }
    }
    
    /**
     * Récupérer tous les relevés d'un merchandiser
     */
    public List<RelevePrixDTO> getRelevesByMerchandiser(Long merchandiserId) {
        try {
            logger.info("Récupération de tous les relevés pour merchandiser {}", merchandiserId);
            
            List<RelevePrix> releves = relevePrixRepository.findByMerchandiserId(merchandiserId);
            List<RelevePrixDTO> dtos = releves.stream().map(this::convertToDTO).collect(Collectors.toList());
            
            logger.info("Trouvé {} relevés pour le merchandiser", dtos.size());
            return dtos;
        } catch (Exception e) {
            logger.error("Erreur lors de la récupération des relevés du merchandiser", e);
            throw e;
        }
    }
    
    /**
     * Récupérer les marques disponibles pour un merchandiser
     */
    public List<String> getMarquesDisponibles(Long merchandiserId) {
        try {
            logger.info("Récupération des marques disponibles pour merchandiser {}", merchandiserId);
            
            List<String> marques = relevePrixRepository.findDistinctMarquesByMerchandiserId(merchandiserId);
            logger.info("Trouvé {} marques distinctes", marques.size());
            
            return marques;
        } catch (Exception e) {
            logger.error("Erreur lors de la récupération des marques", e);
            throw e;
        }
    }
    
    /**
     * Vérifier si une marque a déjà un relevé
     */
    public boolean isMarqueRelevee(Long merchandiserId, Long planificationId, String marqueNom) {
        try {
            logger.info("Vérification si la marque {} est déjà relevée pour merchandiser {} et planification {}", 
                       marqueNom, merchandiserId, planificationId);
            
            Optional<RelevePrix> existing = relevePrixRepository.findByMerchandiserAndPlanificationAndMarque(
                merchandiserId, planificationId, marqueNom);
            
            boolean isRelevee = existing.isPresent();
            logger.info("Marque {} est relevée: {}", marqueNom, isRelevee);
            
            return isRelevee;
        } catch (Exception e) {
            logger.error("Erreur lors de la vérification de la marque", e);
            throw e;
        }
    }
    
    /**
     * Récupérer un relevé par ID
     */
    public RelevePrixDTO getReleveById(Long id) {
        try {
            logger.info("Récupération du relevé ID {}", id);
            
            RelevePrix releve = relevePrixRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Relevé non trouvé avec l'ID: " + id));
            
            return convertToDTO(releve);
        } catch (Exception e) {
            logger.error("Erreur lors de la récupération du relevé", e);
            throw e;
        }
    }
    
    /**
     * Supprimer un relevé
     */
    public void deleteReleve(Long id) {
        try {
            logger.info("Suppression du relevé ID {}", id);
            
            if (!relevePrixRepository.existsById(id)) {
                throw new RuntimeException("Relevé non trouvé avec l'ID: " + id);
            }
            
            relevePrixRepository.deleteById(id);
            logger.info("Relevé supprimé avec succès");
        } catch (Exception e) {
            logger.error("Erreur lors de la suppression du relevé", e);
            throw e;
        }
    }
    
    /**
     * Compter les relevés d'un merchandiser pour une planification
     */
    public long countRelevesByMerchandiserAndPlanification(Long merchandiserId, Long planificationId) {
        try {
            logger.info("Comptage des relevés pour merchandiser {} et planification {}", 
                       merchandiserId, planificationId);
            
            long count = relevePrixRepository.countByMerchandiserIdAndPlanificationId(merchandiserId, planificationId);
            logger.info("Nombre de relevés trouvés: {}", count);
            
            return count;
        } catch (Exception e) {
            logger.error("Erreur lors du comptage des relevés", e);
            throw e;
        }
    }
    
    /**
     * Récupérer les relevés récents d'un merchandiser (derniers 30 jours)
     */
    public List<RelevePrixDTO> getRecentRelevesByMerchandiser(Long merchandiserId) {
        try {
            logger.info("Récupération des relevés récents pour merchandiser {}", merchandiserId);
            
            LocalDateTime dateLimite = LocalDateTime.now().minusDays(30);
            List<RelevePrix> releves = relevePrixRepository.findRecentRelevesByMerchandiserId(merchandiserId, dateLimite);
            List<RelevePrixDTO> dtos = releves.stream().map(this::convertToDTO).collect(Collectors.toList());
            
            logger.info("Trouvé {} relevés récents", dtos.size());
            return dtos;
        } catch (Exception e) {
            logger.error("Erreur lors de la récupération des relevés récents", e);
            throw e;
        }
    }
    
    /**
     * Convertir une entité RelevePrix en DTO
     */
    public RelevePrixDTO convertToDTO(RelevePrix releve) {
        RelevePrixDTO dto = new RelevePrixDTO();
        dto.setId(releve.getId());
        dto.setMerchandiserId(releve.getMerchandiser().getId());
        dto.setMerchandiserNom(releve.getMerchandiser().getNom() + " " + releve.getMerchandiser().getPrenom());
        dto.setPlanificationId(releve.getPlanification().getId());
        dto.setPlanificationMagasin(releve.getPlanification().getMagasin() != null ? 
                                   releve.getPlanification().getMagasin().getNom() : "N/A");
        dto.setMarqueNom(releve.getMarqueNom());
        dto.setPrix(releve.getPrix());
        dto.setCategorie(releve.getCategorie());
        dto.setRemarque(releve.getRemarque());
        dto.setDateCreation(releve.getDateCreation());
        // Récupérer les URLs des images via le service d'images
        List<String> imageUrls = relevePrixImageService.getImagesByRelevePrix(releve.getId())
            .stream()
            .map(RelevePrixImageFileDTO::getImageUrl)
            .collect(Collectors.toList());
        dto.setImageUrls(imageUrls);
        
        return dto;
    }
    
    /**
     * Récupérer un relevé par ID avec les métadonnées des images
     */
    public RelevePrixWithImagesDTO getReleveWithImagesById(Long id) {
        try {
            logger.info("Récupération du relevé avec images ID {}", id);
            
            RelevePrix releve = relevePrixRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Relevé non trouvé avec l'ID: " + id));
            
            return convertToWithImagesDTO(releve);
        } catch (Exception e) {
            logger.error("Erreur lors de la récupération du relevé avec images", e);
            throw e;
        }
    }
    
    /**
     * Récupérer les relevés d'un merchandiser pour une planification avec les métadonnées des images
     */
    public List<RelevePrixWithImagesDTO> getRelevesWithImagesByMerchandiserAndPlanification(Long merchandiserId, Long planificationId) {
        try {
            logger.info("Récupération des relevés avec images pour merchandiser {} et planification {}", 
                       merchandiserId, planificationId);
            
            List<RelevePrix> releves = relevePrixRepository.findByMerchandiserIdAndPlanificationIdWithImages(merchandiserId, planificationId);
            List<RelevePrixWithImagesDTO> dtos = releves.stream()
                .map(this::convertToWithImagesDTO)
                .collect(Collectors.toList());
            
            logger.info("Trouvé {} relevés avec images pour cette combinaison", dtos.size());
            return dtos;
        } catch (Exception e) {
            logger.error("Erreur lors de la récupération des relevés avec images", e);
            throw e;
        }
    }
    
    /**
     * Convertir une entité RelevePrix en DTO avec métadonnées des images
     */
    public RelevePrixWithImagesDTO convertToWithImagesDTO(RelevePrix releve) {
        RelevePrixWithImagesDTO dto = new RelevePrixWithImagesDTO();
        dto.setId(releve.getId());
        dto.setMerchandiserId(releve.getMerchandiser().getId());
        dto.setMerchandiserNom(releve.getMerchandiser().getNom() + " " + releve.getMerchandiser().getPrenom());
        dto.setPlanificationId(releve.getPlanification().getId());
        dto.setPlanificationMagasin(releve.getPlanification().getMagasin() != null ? 
                                   releve.getPlanification().getMagasin().getNom() : "N/A");
        dto.setMarqueNom(releve.getMarqueNom());
        dto.setPrix(releve.getPrix());
        dto.setCategorie(releve.getCategorie());
        dto.setRemarque(releve.getRemarque());
        dto.setDateCreation(releve.getDateCreation());
        
        // Récupérer les métadonnées complètes des images
        List<RelevePrixImageFileDTO> imageFiles = relevePrixImageService.getImagesByRelevePrix(releve.getId());
        dto.setImages(imageFiles);
        
        return dto;
    }
}

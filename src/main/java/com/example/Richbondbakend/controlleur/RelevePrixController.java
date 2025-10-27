package com.example.Richbondbakend.controlleur;

import com.example.Richbondbakend.dto.RelevePrixDTO;
import com.example.Richbondbakend.dto.RelevePrixRequestDTO;
import com.example.Richbondbakend.dto.RelevePrixWithImagesDTO;
import com.example.Richbondbakend.entity.RelevePrix;
import com.example.Richbondbakend.service.RelevePrixService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/releve-prix")
@CrossOrigin(origins = "*")
public class RelevePrixController {
    
    private static final Logger logger = LoggerFactory.getLogger(RelevePrixController.class);
    
    @Autowired
    private RelevePrixService relevePrixService;
    
    /**
     * Créer ou mettre à jour un relevé de prix
     */
    @PostMapping
    public ResponseEntity<RelevePrixDTO> saveRelevePrix(@RequestBody RelevePrixRequestDTO request) {
        try {
            logger.info("Requête POST pour sauvegarder un relevé de prix: merchandiser={}, planification={}, marque={}", 
                       request.getMerchandiserId(), request.getPlanificationId(), request.getMarqueNom());
            
            RelevePrix releve = relevePrixService.saveRelevePrix(request);
            RelevePrixDTO dto = relevePrixService.convertToDTO(releve);
            
            logger.info("Relevé de prix sauvegardé avec succès, ID: {}", dto.getId());
            return ResponseEntity.ok(dto);
        } catch (Exception e) {
            logger.error("Erreur lors de la sauvegarde du relevé de prix", e);
            return ResponseEntity.badRequest().build();
        }
    }
    
    /**
     * Récupérer les relevés d'un merchandiser pour une planification
     */
    @GetMapping("/merchandiser/{merchandiserId}/planification/{planificationId}")
    public ResponseEntity<List<RelevePrixDTO>> getRelevesByMerchandiserAndPlanification(
            @PathVariable Long merchandiserId, 
            @PathVariable Long planificationId) {
        try {
            logger.info("Requête GET pour récupérer les relevés: merchandiser={}, planification={}", 
                       merchandiserId, planificationId);
            
            List<RelevePrixDTO> releves = relevePrixService.getRelevesByMerchandiserAndPlanification(merchandiserId, planificationId);
            
            logger.info("Retour de {} relevés", releves.size());
            return ResponseEntity.ok(releves);
        } catch (Exception e) {
            logger.error("Erreur lors de la récupération des relevés", e);
            return ResponseEntity.badRequest().build();
        }
    }
    
    /**
     * Récupérer tous les relevés d'un merchandiser
     */
    @GetMapping("/merchandiser/{merchandiserId}")
    public ResponseEntity<List<RelevePrixDTO>> getRelevesByMerchandiser(@PathVariable Long merchandiserId) {
        try {
            logger.info("Requête GET pour récupérer tous les relevés du merchandiser: {}", merchandiserId);
            
            List<RelevePrixDTO> releves = relevePrixService.getRelevesByMerchandiser(merchandiserId);
            
            logger.info("Retour de {} relevés pour le merchandiser", releves.size());
            return ResponseEntity.ok(releves);
        } catch (Exception e) {
            logger.error("Erreur lors de la récupération des relevés du merchandiser", e);
            return ResponseEntity.badRequest().build();
        }
    }
    
    /**
     * Récupérer les marques disponibles pour un merchandiser
     */
    @GetMapping("/marques/{merchandiserId}")
    public ResponseEntity<List<String>> getMarquesDisponibles(@PathVariable Long merchandiserId) {
        try {
            logger.info("Requête GET pour récupérer les marques disponibles du merchandiser: {}", merchandiserId);
            
            List<String> marques = relevePrixService.getMarquesDisponibles(merchandiserId);
            
            logger.info("Retour de {} marques distinctes", marques.size());
            return ResponseEntity.ok(marques);
        } catch (Exception e) {
            logger.error("Erreur lors de la récupération des marques", e);
            return ResponseEntity.badRequest().build();
        }
    }
    
    /**
     * Vérifier si une marque a déjà un relevé
     */
    @GetMapping("/check/{merchandiserId}/{planificationId}/{marqueNom}")
    public ResponseEntity<Boolean> isMarqueRelevee(
            @PathVariable Long merchandiserId, 
            @PathVariable Long planificationId, 
            @PathVariable String marqueNom) {
        try {
            logger.info("Requête GET pour vérifier si la marque {} est relevée: merchandiser={}, planification={}", 
                       marqueNom, merchandiserId, planificationId);
            
            boolean isRelevee = relevePrixService.isMarqueRelevee(merchandiserId, planificationId, marqueNom);
            
            logger.info("Marque {} est relevée: {}", marqueNom, isRelevee);
            return ResponseEntity.ok(isRelevee);
        } catch (Exception e) {
            logger.error("Erreur lors de la vérification de la marque", e);
            return ResponseEntity.badRequest().build();
        }
    }
    
    /**
     * Récupérer un relevé par ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<RelevePrixDTO> getReleveById(@PathVariable Long id) {
        try {
            logger.info("Requête GET pour récupérer le relevé ID: {}", id);
            
            RelevePrixDTO releve = relevePrixService.getReleveById(id);
            
            logger.info("Relevé trouvé: {}", releve.getMarqueNom());
            return ResponseEntity.ok(releve);
        } catch (Exception e) {
            logger.error("Erreur lors de la récupération du relevé", e);
            return ResponseEntity.badRequest().build();
        }
    }
    
    /**
     * Supprimer un relevé
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> deleteReleve(@PathVariable Long id) {
        try {
            logger.info("Requête DELETE pour supprimer le relevé ID: {}", id);
            
            relevePrixService.deleteReleve(id);
            
            Map<String, String> response = new HashMap<>();
            response.put("message", "Relevé supprimé avec succès");
            response.put("id", id.toString());
            
            logger.info("Relevé supprimé avec succès");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Erreur lors de la suppression du relevé", e);
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    /**
     * Compter les relevés d'un merchandiser pour une planification
     */
    @GetMapping("/count/{merchandiserId}/{planificationId}")
    public ResponseEntity<Map<String, Long>> countRelevesByMerchandiserAndPlanification(
            @PathVariable Long merchandiserId, 
            @PathVariable Long planificationId) {
        try {
            logger.info("Requête GET pour compter les relevés: merchandiser={}, planification={}", 
                       merchandiserId, planificationId);
            
            long count = relevePrixService.countRelevesByMerchandiserAndPlanification(merchandiserId, planificationId);
            
            Map<String, Long> response = new HashMap<>();
            response.put("count", count);
            
            logger.info("Nombre de relevés trouvés: {}", count);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Erreur lors du comptage des relevés", e);
            return ResponseEntity.badRequest().build();
        }
    }
    
    /**
     * Endpoint de test pour vérifier le bon fonctionnement
     */
    @GetMapping("/test")
    public ResponseEntity<Map<String, String>> testEndpoint() {
        Map<String, String> response = new HashMap<>();
        response.put("message", "API Relevé de Prix fonctionne correctement");
        response.put("status", "OK");
        response.put("timestamp", java.time.LocalDateTime.now().toString());
        
        logger.info("Test endpoint appelé");
        return ResponseEntity.ok(response);
    }
    
    /**
     * Récupérer un relevé par ID avec les métadonnées des images
     */
    @GetMapping("/{id}/with-images")
    public ResponseEntity<RelevePrixWithImagesDTO> getReleveWithImagesById(@PathVariable Long id) {
        try {
            logger.info("Requête GET pour récupérer le relevé avec images ID: {}", id);
            
            RelevePrixWithImagesDTO releve = relevePrixService.getReleveWithImagesById(id);
            
            logger.info("Relevé avec images trouvé: {}", releve.getMarqueNom());
            return ResponseEntity.ok(releve);
        } catch (Exception e) {
            logger.error("Erreur lors de la récupération du relevé avec images", e);
            return ResponseEntity.badRequest().build();
        }
    }
    
    /**
     * Récupérer les relevés d'un merchandiser pour une planification avec les métadonnées des images
     */
    @GetMapping("/merchandiser/{merchandiserId}/planification/{planificationId}/with-images")
    public ResponseEntity<List<RelevePrixWithImagesDTO>> getRelevesWithImagesByMerchandiserAndPlanification(
            @PathVariable Long merchandiserId, 
            @PathVariable Long planificationId) {
        try {
            logger.info("Requête GET pour récupérer les relevés avec images: merchandiser={}, planification={}", 
                       merchandiserId, planificationId);
            
            List<RelevePrixWithImagesDTO> releves = relevePrixService.getRelevesWithImagesByMerchandiserAndPlanification(merchandiserId, planificationId);
            
            logger.info("Retour de {} relevés avec images", releves.size());
            return ResponseEntity.ok(releves);
        } catch (Exception e) {
            logger.error("Erreur lors de la récupération des relevés avec images", e);
            return ResponseEntity.badRequest().build();
        }
    }
}



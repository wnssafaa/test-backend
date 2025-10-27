package com.example.Richbondbakend.controlleur;

import com.example.Richbondbakend.dto.RelevePrixImageFileDTO;
import com.example.Richbondbakend.service.RelevePrixImageService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/releve-prix/{relevePrixId}/images")
@CrossOrigin(origins = "*")
public class RelevePrixImageController {
    
    private static final Logger logger = LoggerFactory.getLogger(RelevePrixImageController.class);
    
    @Autowired
    private RelevePrixImageService relevePrixImageService;
    
    /**
     * Uploader une image pour un relevé de prix
     *
     * @param relevePrixId ID du relevé de prix
     * @param file Fichier image à uploader
     * @param description Description de l'image (optionnel)
     * @return DTO de l'image uploadée
     */
    @PostMapping
    public ResponseEntity<RelevePrixImageFileDTO> uploadImage(
            @PathVariable Long relevePrixId,
            @RequestParam(value = "file", required = false) MultipartFile file,
            @RequestParam(value = "image", required = false) MultipartFile image,
            @RequestParam(value = "description", required = false) String description) {

        // Utiliser le paramètre qui est présent
        MultipartFile fileToUpload = file != null ? file : image;

        if (fileToUpload == null || fileToUpload.isEmpty()) {
            logger.warn("Aucun fichier fourni pour l'upload d'image du relevé de prix {}", relevePrixId);
            return ResponseEntity.badRequest().build();
        }
        
        try {
            logger.info("Upload d'image pour le relevé de prix {}: {}", relevePrixId, fileToUpload.getOriginalFilename());
            
            RelevePrixImageFileDTO result = relevePrixImageService.uploadImage(relevePrixId, fileToUpload, description);
            
            logger.info("Image uploadée avec succès pour le relevé de prix {}: {}", relevePrixId, result.getFileName());
            return ResponseEntity.ok(result);
            
        } catch (IllegalArgumentException e) {
            logger.warn("Erreur de validation lors de l'upload d'image pour le relevé de prix {}: {}", relevePrixId, e.getMessage());
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            logger.error("Erreur lors de l'upload d'image pour le relevé de prix {}", relevePrixId, e);
            return ResponseEntity.internalServerError().build();
        }
    }
    
    /**
     * Récupérer toutes les images d'un relevé de prix
     *
     * @param relevePrixId ID du relevé de prix
     * @return Liste des images du relevé de prix
     */
    @GetMapping
    public ResponseEntity<List<RelevePrixImageFileDTO>> getImages(@PathVariable Long relevePrixId) {
        try {
            logger.info("Récupération des images pour le relevé de prix {}", relevePrixId);
            
            List<RelevePrixImageFileDTO> images = relevePrixImageService.getImagesByRelevePrix(relevePrixId);
            
            logger.info("Retour de {} images pour le relevé de prix {}", images.size(), relevePrixId);
            return ResponseEntity.ok(images);
            
        } catch (Exception e) {
            logger.error("Erreur lors de la récupération des images du relevé de prix {}", relevePrixId, e);
            return ResponseEntity.internalServerError().build();
        }
    }
    
    /**
     * Récupérer l'image principale d'un relevé de prix
     *
     * @param relevePrixId ID du relevé de prix
     * @return Image principale du relevé de prix
     */
    @GetMapping("/primary")
    public ResponseEntity<RelevePrixImageFileDTO> getPrimaryImage(@PathVariable Long relevePrixId) {
        try {
            logger.info("Récupération de l'image principale pour le relevé de prix {}", relevePrixId);
            
            RelevePrixImageFileDTO primaryImage = relevePrixImageService.getPrimaryImage(relevePrixId);
            
            if (primaryImage != null) {
                logger.info("Image principale trouvée pour le relevé de prix {}: {}", relevePrixId, primaryImage.getFileName());
                return ResponseEntity.ok(primaryImage);
            } else {
                logger.info("Aucune image trouvée pour le relevé de prix {}", relevePrixId);
                return ResponseEntity.notFound().build();
            }
            
        } catch (Exception e) {
            logger.error("Erreur lors de la récupération de l'image principale du relevé de prix {}", relevePrixId, e);
            return ResponseEntity.internalServerError().build();
        }
    }
    
    /**
     * Supprimer une image spécifique
     *
     * @param relevePrixId ID du relevé de prix
     * @param imageId ID de l'image à supprimer
     * @return Réponse de confirmation
     */
    @DeleteMapping("/{imageId}")
    public ResponseEntity<String> deleteImage(@PathVariable Long relevePrixId, @PathVariable Long imageId) {
        try {
            logger.info("Suppression de l'image {} pour le relevé de prix {}", imageId, relevePrixId);
            
            relevePrixImageService.deleteImage(imageId);
            
            logger.info("Image {} supprimée avec succès pour le relevé de prix {}", imageId, relevePrixId);
            return ResponseEntity.ok("Image supprimée avec succès");
            
        } catch (Exception e) {
            logger.error("Erreur lors de la suppression de l'image {} pour le relevé de prix {}", imageId, relevePrixId, e);
            return ResponseEntity.internalServerError().build();
        }
    }
    
    /**
     * Supprimer toutes les images d'un relevé de prix
     *
     * @param relevePrixId ID du relevé de prix
     * @return Réponse de confirmation
     */
    @DeleteMapping
    public ResponseEntity<String> deleteAllImages(@PathVariable Long relevePrixId) {
        try {
            logger.info("Suppression de toutes les images pour le relevé de prix {}", relevePrixId);
            
            relevePrixImageService.deleteAllImagesByRelevePrix(relevePrixId);
            
            logger.info("Toutes les images supprimées avec succès pour le relevé de prix {}", relevePrixId);
            return ResponseEntity.ok("Toutes les images ont été supprimées avec succès");
            
        } catch (Exception e) {
            logger.error("Erreur lors de la suppression de toutes les images du relevé de prix {}", relevePrixId, e);
            return ResponseEntity.internalServerError().build();
        }
    }
    
    /**
     * Récupérer une image en tant que ressource (pour l'affichage)
     *
     * @param fileName Nom du fichier image
     * @return Ressource de l'image
     */
    @GetMapping("/file/{fileName}")
    public ResponseEntity<Resource> getImageFile(@PathVariable String fileName) {
        try {
            logger.info("Récupération du fichier image: {}", fileName);
            
            Resource resource = relevePrixImageService.loadImageAsResource(fileName);
            
            if (resource.exists()) {
                String contentType = "application/octet-stream";
                if (fileName.toLowerCase().endsWith(".jpg") || fileName.toLowerCase().endsWith(".jpeg")) {
                    contentType = "image/jpeg";
                } else if (fileName.toLowerCase().endsWith(".png")) {
                    contentType = "image/png";
                } else if (fileName.toLowerCase().endsWith(".gif")) {
                    contentType = "image/gif";
                } else if (fileName.toLowerCase().endsWith(".webp")) {
                    contentType = "image/webp";
                }
                
                return ResponseEntity.ok()
                        .contentType(MediaType.parseMediaType(contentType))
                        .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + fileName + "\"")
                        .body(resource);
            } else {
                logger.warn("Fichier image non trouvé: {}", fileName);
                return ResponseEntity.notFound().build();
            }
            
        } catch (Exception e) {
            logger.error("Erreur lors de la récupération du fichier image {}", fileName, e);
            return ResponseEntity.internalServerError().build();
        }
    }
    
    /**
     * Récupérer une thumbnail en tant que ressource
     *
     * @param fileName Nom du fichier thumbnail
     * @return Ressource de la thumbnail
     */
    @GetMapping("/thumbnail/{fileName}")
    public ResponseEntity<Resource> getThumbnailFile(@PathVariable String fileName) {
        try {
            logger.info("Récupération de la thumbnail: {}", fileName);
            
            Resource resource = relevePrixImageService.loadThumbnailAsResource(fileName);
            
            if (resource.exists()) {
                String contentType = "application/octet-stream";
                if (fileName.toLowerCase().endsWith(".jpg") || fileName.toLowerCase().endsWith(".jpeg")) {
                    contentType = "image/jpeg";
                } else if (fileName.toLowerCase().endsWith(".png")) {
                    contentType = "image/png";
                } else if (fileName.toLowerCase().endsWith(".gif")) {
                    contentType = "image/gif";
                } else if (fileName.toLowerCase().endsWith(".webp")) {
                    contentType = "image/webp";
                }
                
                return ResponseEntity.ok()
                        .contentType(MediaType.parseMediaType(contentType))
                        .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + fileName + "\"")
                        .body(resource);
            } else {
                logger.warn("Thumbnail non trouvée: {}", fileName);
                return ResponseEntity.notFound().build();
            }
            
        } catch (Exception e) {
            logger.error("Erreur lors de la récupération de la thumbnail {}", fileName, e);
            return ResponseEntity.internalServerError().build();
        }
    }
}



package com.example.Richbondbakend.controlleur;

import com.example.Richbondbakend.dto.VisitImageDto;
import com.example.Richbondbakend.service.VisitImageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/visits/{visitId}/images")

public class VisitImageController {

    @Autowired
    private VisitImageService visitImageService;

    /**
     * Uploader une image pour une visite
     *
     * @param visitId ID de la visite
     * @param file Fichier image à uploader
     * @param description Description de l'image (optionnel)
     * @return DTO de l'image uploadée
     */
    @PostMapping
    public ResponseEntity<VisitImageDto> uploadImage(
            @PathVariable Long visitId,
            @RequestParam(value = "file", required = false) MultipartFile file,
            @RequestParam(value = "image", required = false) MultipartFile image,
            @RequestParam(value = "description", required = false) String description) {

        // Utiliser le paramètre qui est présent
        MultipartFile fileToUpload = file != null ? file : image;

        if (fileToUpload == null || fileToUpload.isEmpty()) {
            return ResponseEntity.badRequest().build();
        }
        try {
            VisitImageDto result = visitImageService.uploadImage(visitId, fileToUpload, description);
            return ResponseEntity.ok(result);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * Récupérer toutes les images d'une visite
     *
     * @param visitId ID de la visite
     * @return Liste des images de la visite
     */
    @GetMapping
    public ResponseEntity<List<VisitImageDto>> getImagesByVisit(@PathVariable Long visitId) {
        try {
            List<VisitImageDto> images = visitImageService.getImagesByVisit(visitId);
            return ResponseEntity.ok(images);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * Récupérer une image par son ID
     *
     * @param visitId ID de la visite
     * @param imageId ID de l'image
     * @return Image binaire
     */
    @GetMapping("/{imageId}")
    public ResponseEntity<Resource> getImage(
            @PathVariable Long visitId,
            @PathVariable Long imageId) {
        try {
            Resource resource = visitImageService.getImageAsResource(imageId);

            return ResponseEntity.ok()
                    .contentType(MediaType.IMAGE_JPEG)
                    .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + resource.getFilename() + "\"")
                    .body(resource);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Récupérer la thumbnail d'une image
     *
     * @param visitId ID de la visite
     * @param imageId ID de l'image
     * @return Thumbnail binaire
     */
    @GetMapping("/{imageId}/thumbnail")
    public ResponseEntity<Resource> getThumbnail(
            @PathVariable Long visitId,
            @PathVariable Long imageId) {
        try {
            Resource resource = visitImageService.getThumbnailAsResource(imageId);

            return ResponseEntity.ok()
                    .contentType(MediaType.IMAGE_JPEG)
                    .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"thumb_" + resource.getFilename() + "\"")
                    .body(resource);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Télécharger une image
     *
     * @param visitId ID de la visite
     * @param imageId ID de l'image
     * @return Fichier à télécharger
     */
    @GetMapping("/{imageId}/download")
    public ResponseEntity<Resource> downloadImage(
            @PathVariable Long visitId,
            @PathVariable Long imageId) {
        try {
            Resource resource = visitImageService.getImageAsResource(imageId);

            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + resource.getFilename() + "\"")
                    .body(resource);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Supprimer une image
     *
     * @param visitId ID de la visite
     * @param imageId ID de l'image
     * @return Réponse de succès
     */
    @DeleteMapping("/{imageId}")
    public ResponseEntity<Void> deleteImage(
            @PathVariable Long visitId,
            @PathVariable Long imageId) {
        try {
            visitImageService.deleteImage(imageId);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Supprimer toutes les images d'une visite
     *
     * @param visitId ID de la visite
     * @return Réponse de succès
     */
    @DeleteMapping
    public ResponseEntity<Void> deleteAllImages(@PathVariable Long visitId) {
        try {
            visitImageService.deleteAllImagesByVisit(visitId);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
}

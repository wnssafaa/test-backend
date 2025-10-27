package com.example.Richbondbakend.controlleur;

import com.example.Richbondbakend.dto.UserImageDTO;
import com.example.Richbondbakend.service.UserImageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/users/{userId}/images")

public class UserImageController {

    @Autowired
    private UserImageService userImageService;

    /**
     * Upload une image pour un utilisateur (remplace l'ancienne si elle existe)
     *
     * @param userId ID de l'utilisateur
     * @param file Fichier image à uploader
     * @param description Description de l'image (optionnel)
     * @return DTO de l'image uploadée
     */
    @PostMapping
    public ResponseEntity<UserImageDTO> uploadImage(
            @PathVariable Long userId,
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "description", required = false) String description) {
        try {
            UserImageDTO image = userImageService.uploadImage(userId, file, description);
            return ResponseEntity.ok(image);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * Récupérer l'image d'un utilisateur (OneToOne)
     *
     * @param userId ID de l'utilisateur
     * @return Image de l'utilisateur
     */
    @GetMapping
    public ResponseEntity<UserImageDTO> getImageByUser(@PathVariable Long userId) {
        try {
            UserImageDTO image = userImageService.getImageByUser(userId);
            if (image != null) {
                return ResponseEntity.ok(image);
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * Récupérer une image par son ID
     *
     * @param userId ID de l'utilisateur
     * @param imageId ID de l'image
     * @return Image binaire
     */
    @GetMapping("/{imageId}")
    public ResponseEntity<Resource> getImage(
            @PathVariable Long userId,
            @PathVariable Long imageId) {
        try {
            Resource resource = userImageService.getImageAsResource(imageId);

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
     * @param userId ID de l'utilisateur
     * @param imageId ID de l'image
     * @return Thumbnail binaire
     */
    @GetMapping("/{imageId}/thumbnail")
    public ResponseEntity<Resource> getThumbnail(
            @PathVariable Long userId,
            @PathVariable Long imageId) {
        try {
            Resource resource = userImageService.getThumbnailAsResource(imageId);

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
     * @param userId ID de l'utilisateur
     * @param imageId ID de l'image
     * @return Fichier à télécharger
     */
    @GetMapping("/{imageId}/download")
    public ResponseEntity<Resource> downloadImage(
            @PathVariable Long userId,
            @PathVariable Long imageId) {
        try {
            Resource resource = userImageService.getImageAsResource(imageId);

            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + resource.getFilename() + "\"")
                    .body(resource);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Mettre à jour l'image d'un utilisateur
     *
     * @param userId ID de l'utilisateur
     * @param file Nouveau fichier image
     * @param description Nouvelle description de l'image (optionnel)
     * @return DTO de l'image mise à jour
     */
    @PutMapping
    public ResponseEntity<UserImageDTO> updateImage(
            @PathVariable Long userId,
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "description", required = false) String description) {
        try {
            UserImageDTO image = userImageService.updateImage(userId, file, description);
            return ResponseEntity.ok(image);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * Supprimer une image
     *
     * @param userId ID de l'utilisateur
     * @param imageId ID de l'image
     * @return Réponse de succès
     */
    @DeleteMapping("/{imageId}")
    public ResponseEntity<Void> deleteImage(
            @PathVariable Long userId,
            @PathVariable Long imageId) {
        try {
            userImageService.deleteImage(imageId);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }
}

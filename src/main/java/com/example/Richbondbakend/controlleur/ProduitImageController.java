package com.example.Richbondbakend.controlleur;

import com.example.Richbondbakend.dto.ProduitImageDTO;
import com.example.Richbondbakend.entity.ProduitImage;
import com.example.Richbondbakend.service.ProduitImageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/produits/{produitId}/images")

public class ProduitImageController {

    @Autowired
    private ProduitImageService produitImageService;

    /**
     * Upload une image pour un produit (remplace l'ancienne si elle existe)
     *
     * @param produitId ID du produit
     * @param file Fichier image à uploader
     * @param description Description de l'image (optionnel)
     * @return DTO de l'image uploadée
     */
    @PostMapping
    public ResponseEntity<ProduitImageDTO> uploadImage(
            @PathVariable Long produitId,
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "description", required = false) String description) {
        try {
            ProduitImageDTO image = produitImageService.uploadImage(produitId, file, description);
            return ResponseEntity.ok(image);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * Récupérer l'image d'un produit (OneToOne)
     *
     * @param produitId ID du produit
     * @return Image du produit
     */
    @GetMapping
    public ResponseEntity<ProduitImageDTO> getImageByProduit(@PathVariable Long produitId) {
        try {
            ProduitImageDTO image = produitImageService.getImageByProduit(produitId);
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
     * Récupérer l'image principale d'un produit
     *
     * @param produitId ID du produit
     * @return Image principale du produit
     */
    @GetMapping("/primary")
    public ResponseEntity<ProduitImageDTO> getPrimaryImage(@PathVariable Long produitId) {
        try {
            ProduitImageDTO image = produitImageService.getPrimaryImage(produitId);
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
     * Récupérer une image spécifique
     *
     * @param imageId ID de l'image
     * @return Fichier image
     */
    @GetMapping("/{imageId}")
    public ResponseEntity<Resource> getImage(
            @PathVariable Long produitId,
            @PathVariable Long imageId) {
        try {
            ProduitImage image = produitImageService.getImageById(imageId);
            Resource resource = produitImageService.getImageAsResource(imageId);

            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(image.getMimeType()))
                    .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + image.getOriginalFileName() + "\"")
                    .body(resource);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Récupérer la thumbnail d'une image
     *
     * @param imageId ID de l'image
     * @return Fichier thumbnail
     */
    @GetMapping("/{imageId}/thumbnail")
    public ResponseEntity<Resource> getThumbnail(
            @PathVariable Long produitId,
            @PathVariable Long imageId) {
        try {
            Resource resource = produitImageService.getThumbnailAsResource(imageId);

            return ResponseEntity.ok()
                    .contentType(MediaType.IMAGE_JPEG)
                    .body(resource);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Télécharger une image
     *
     * @param imageId ID de l'image
     * @return Fichier image en téléchargement
     */
    @GetMapping("/{imageId}/download")
    public ResponseEntity<Resource> downloadImage(
            @PathVariable Long produitId,
            @PathVariable Long imageId) {
        try {
            ProduitImage image = produitImageService.getImageById(imageId);
            Resource resource = produitImageService.getImageAsResource(imageId);

            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + image.getOriginalFileName() + "\"")
                    .body(resource);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Définir une image comme principale
     *
     * @param imageId ID de l'image
     * @return Message de confirmation
     */
    @PutMapping("/{imageId}/set-primary")
    public ResponseEntity<Map<String, String>> setPrimaryImage(
            @PathVariable Long produitId,
            @PathVariable Long imageId) {
        try {
            produitImageService.setPrimaryImage(imageId);

            Map<String, String> response = new HashMap<>();
            response.put("message", "Image définie comme principale");

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * Supprimer une image
     *
     * @param imageId ID de l'image
     * @return Réponse vide
     */
    @DeleteMapping("/{imageId}")
    public ResponseEntity<Void> deleteImage(
            @PathVariable Long produitId,
            @PathVariable Long imageId) {
        try {
            produitImageService.deleteImage(imageId);
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
}




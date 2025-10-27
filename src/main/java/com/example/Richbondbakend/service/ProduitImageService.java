package com.example.Richbondbakend.service;

import com.example.Richbondbakend.dto.ProduitImageDTO;
import com.example.Richbondbakend.entity.Produit;
import com.example.Richbondbakend.entity.ProduitImage;
import com.example.Richbondbakend.repository.ProduitImageRepository;
import com.example.Richbondbakend.repository.ProduitRespository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class ProduitImageService {
    
    private static final Logger logger = LoggerFactory.getLogger(ProduitImageService.class);
    
    @Value("${app.upload.dir:./upload-dir}")
    private String uploadDir;
    
    @Autowired
    private ProduitImageRepository imageRepository;
    
    @Autowired
    private ProduitRespository produitRepository;
    
    /**
     * Upload une image pour un produit (remplace l'ancienne si elle existe)
     */
    public ProduitImageDTO uploadImage(Long produitId, MultipartFile file, String description) {
        try {
            // Vérifier que le produit existe
            Produit produit = produitRepository.findById(produitId)
                    .orElseThrow(() -> new RuntimeException("Produit non trouvé: " + produitId));
            
            // Validation du fichier
            validateFile(file);
            
            // Supprimer l'ancienne image si elle existe
            deleteExistingImage(produitId);
            
            // Génération du nom de fichier unique
            String fileName = generateFileName(file.getOriginalFilename(), produitId);
            
            // Sauvegarde du fichier
            String filePath = storeFile(file, fileName, produitId);
            
            // Vérifier que le fichier a été sauvegardé correctement
            if (filePath == null || filePath.isEmpty()) {
                throw new RuntimeException("Erreur lors de la sauvegarde du fichier");
            }
            
            // Génération de la thumbnail (optionnelle, en cas d'erreur on continue sans thumbnail)
            String thumbnailPath = null;
            try {
                thumbnailPath = generateThumbnail(filePath, fileName, produitId);
            } catch (Exception e) {
                logger.warn("Impossible de générer la thumbnail pour l'image {}: {}", fileName, e.getMessage());
                // On continue sans thumbnail
            }
            
            // Récupération des métadonnées de l'image (optionnelle)
            ImageMetadata metadata = null;
            try {
                metadata = getImageMetadata(file);
            } catch (Exception e) {
                logger.warn("Impossible de récupérer les métadonnées de l'image {}: {}", fileName, e.getMessage());
                // On continue sans métadonnées
            }
            
            // Créer l'entité ProduitImage
            ProduitImage image = new ProduitImage();
            image.setProduit(produit);
            image.setFileName(fileName);
            image.setOriginalFileName(file.getOriginalFilename());
            image.setFilePath(filePath);
            image.setThumbnailPath(thumbnailPath);
            image.setMimeType(file.getContentType());
            image.setFileSize(file.getSize());
            
            // Définir les dimensions si les métadonnées sont disponibles
            if (metadata != null) {
                image.setWidth(metadata.width);
                image.setHeight(metadata.height);
            } else {
                // Valeurs par défaut si les métadonnées ne sont pas disponibles
                image.setWidth(0);
                image.setHeight(0);
            }
            
            image.setPrimary(true); // Toujours principale car c'est la seule
            image.setDescription(description);
            
            // Sauvegarder en base de données
            ProduitImage savedImage = imageRepository.save(image);
            
            logger.info("Image uploadée pour le produit {}: {}", produitId, fileName);
            
            // Convertir en DTO
            return convertToDTO(savedImage);
            
        } catch (Exception e) {
            logger.error("Erreur lors de l'upload de l'image pour le produit {}", produitId, e);
            throw new RuntimeException("Erreur lors de l'upload de l'image", e);
        }
    }
    
    /**
     * Récupérer l'image d'un produit (OneToOne)
     */
    public ProduitImageDTO getImageByProduit(Long produitId) {
        Optional<ProduitImage> image = imageRepository.findByProduitId(produitId);
        return image.map(this::convertToDTO).orElse(null);
    }
    
    /**
     * Récupérer l'image principale d'un produit (alias pour getImageByProduit)
     */
    public ProduitImageDTO getPrimaryImage(Long produitId) {
        return getImageByProduit(produitId);
    }
    
    /**
     * Récupérer une image par son ID
     */
    public ProduitImage getImageById(Long imageId) {
        return imageRepository.findById(imageId)
                .orElseThrow(() -> new RuntimeException("Image non trouvée: " + imageId));
    }
    
    /**
     * Supprimer une image
     */
    public void deleteImage(Long imageId) {
        try {
            ProduitImage image = imageRepository.findById(imageId)
                    .orElseThrow(() -> new RuntimeException("Image non trouvée: " + imageId));
            
            // Supprimer les fichiers physiques
            deletePhysicalFile(image.getFilePath());
            if (image.getThumbnailPath() != null) {
                deletePhysicalFile(image.getThumbnailPath());
            }
            
            // Supprimer de la base de données
            imageRepository.delete(image);
            
            logger.info("Image supprimée: {}", imageId);
            
        } catch (Exception e) {
            logger.error("Erreur lors de la suppression de l'image {}", imageId, e);
            throw new RuntimeException("Erreur lors de la suppression de l'image", e);
        }
    }
    
    /**
     * Définir une image comme principale (non utilisé avec OneToOne)
     */
    public void setPrimaryImage(Long imageId) {
        // Avec la relation OneToOne, cette méthode n'est plus nécessaire
        // car il n'y a qu'une seule image par produit
        logger.warn("setPrimaryImage appelée mais non nécessaire avec la relation OneToOne");
    }
    
    /**
     * Récupérer une image comme ressource pour téléchargement
     */
    public Resource getImageAsResource(Long imageId) {
        ProduitImage image = imageRepository.findById(imageId)
                .orElseThrow(() -> new RuntimeException("Image non trouvée: " + imageId));
        
        return loadFileAsResource(image.getFilePath());
    }
    
    /**
     * Récupérer une thumbnail comme ressource
     */
    public Resource getThumbnailAsResource(Long imageId) {
        ProduitImage image = imageRepository.findById(imageId)
                .orElseThrow(() -> new RuntimeException("Image non trouvée: " + imageId));
        
        return loadFileAsResource(image.getThumbnailPath());
    }
    
    // ========== Méthodes privées ==========
    
    private void validateFile(MultipartFile file) {
        if (file.isEmpty()) {
            throw new IllegalArgumentException("Le fichier est vide");
        }
        
        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            throw new IllegalArgumentException("Le fichier doit être une image");
        }
        
        if (file.getSize() > 10 * 1024 * 1024) { // 10MB
            throw new IllegalArgumentException("Le fichier est trop volumineux (max 10MB)");
        }
    }
    
    private String generateFileName(String originalFilename, Long produitId) {
        String extension = getFileExtension(originalFilename);
        return String.format("produit_%d_%s%s", 
            produitId, 
            LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")),
            extension);
    }
    
    private String getFileExtension(String filename) {
        int lastDot = filename.lastIndexOf('.');
        return (lastDot == -1) ? ".jpg" : filename.substring(lastDot);
    }
    
    private String storeFile(MultipartFile file, String fileName, Long produitId) throws IOException {
        Path produitDir = Paths.get(uploadDir, "produits", produitId.toString());
        Files.createDirectories(produitDir);
        
        Path targetLocation = produitDir.resolve(fileName);
        Files.copy(file.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);
        
        return targetLocation.toString();
    }
    
    private String generateThumbnail(String filePath, String fileName, Long produitId) throws IOException {
        Path sourcePath = Paths.get(filePath);
        Path thumbnailDir = Paths.get(uploadDir, "produits", produitId.toString(), "thumbnails");
        Files.createDirectories(thumbnailDir);
        
        String thumbnailName = "thumb_" + fileName;
        Path thumbnailPath = thumbnailDir.resolve(thumbnailName);
        
        // Vérifier que le fichier source existe
        if (!Files.exists(sourcePath)) {
            throw new IOException("Le fichier source n'existe pas : " + sourcePath);
        }
        
        // Générer la thumbnail
        BufferedImage originalImage = ImageIO.read(sourcePath.toFile());
        
        // Vérifier que l'image a été lue correctement
        if (originalImage == null) {
            throw new IOException("Impossible de lire l'image. Format non supporté ou fichier corrompu : " + sourcePath);
        }
        
        BufferedImage thumbnail = createThumbnail(originalImage, 300, 300);
        
        // Vérifier que la thumbnail a été créée
        if (thumbnail == null) {
            throw new IOException("Impossible de créer la thumbnail pour : " + sourcePath);
        }
        
        ImageIO.write(thumbnail, "jpg", thumbnailPath.toFile());
        
        return thumbnailPath.toString();
    }
    
    private BufferedImage createThumbnail(BufferedImage original, int maxWidth, int maxHeight) {
        // Vérifier que l'image originale n'est pas null
        if (original == null) {
            throw new IllegalArgumentException("L'image originale ne peut pas être null");
        }
        
        int width = original.getWidth();
        int height = original.getHeight();
        
        // Calculer le ratio
        double ratio = Math.min((double) maxWidth / width, (double) maxHeight / height);
        int newWidth = (int) (width * ratio);
        int newHeight = (int) (height * ratio);
        
        BufferedImage thumbnail = new BufferedImage(newWidth, newHeight, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2d = thumbnail.createGraphics();
        g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g2d.drawImage(original, 0, 0, newWidth, newHeight, null);
        g2d.dispose();
        
        return thumbnail;
    }
    
    private ImageMetadata getImageMetadata(MultipartFile file) throws IOException {
        BufferedImage image = ImageIO.read(file.getInputStream());
        
        // Vérifier que l'image a été lue correctement
        if (image == null) {
            throw new IOException("Impossible de lire les métadonnées de l'image. Format non supporté ou fichier corrompu.");
        }
        
        return new ImageMetadata(image.getWidth(), image.getHeight());
    }
    
    private void deleteExistingImage(Long produitId) {
        Optional<ProduitImage> existingImage = imageRepository.findByProduitId(produitId);
        if (existingImage.isPresent()) {
            ProduitImage image = existingImage.get();
            
            // Supprimer les fichiers physiques
            try {
                if (image.getFilePath() != null) {
                    Files.deleteIfExists(Paths.get(image.getFilePath()));
                }
                if (image.getThumbnailPath() != null) {
                    Files.deleteIfExists(Paths.get(image.getThumbnailPath()));
                }
            } catch (IOException e) {
                logger.warn("Erreur lors de la suppression des fichiers de l'ancienne image: {}", e.getMessage());
            }
            
            // Supprimer de la base de données
            imageRepository.delete(image);
            logger.info("Ancienne image supprimée pour le produit {}", produitId);
        }
    }
    
    private void deletePhysicalFile(String filePath) {
        try {
            Files.deleteIfExists(Paths.get(filePath));
        } catch (IOException e) {
            logger.warn("Impossible de supprimer le fichier: {}", filePath, e);
        }
    }
    
    private Resource loadFileAsResource(String filePath) {
        try {
            Path file = Paths.get(filePath);
            Resource resource = new UrlResource(file.toUri());
            
            if (resource.exists()) {
                return resource;
            } else {
                throw new RuntimeException("Fichier non trouvé: " + filePath);
            }
        } catch (MalformedURLException e) {
            throw new RuntimeException("Fichier non trouvé: " + filePath, e);
        }
    }
    
    private ProduitImageDTO convertToDTO(ProduitImage image) {
        ProduitImageDTO dto = new ProduitImageDTO();
        dto.setId(image.getId());
        dto.setProduitId(image.getProduit().getId());
        dto.setFileName(image.getFileName());
        dto.setOriginalFileName(image.getOriginalFileName());
        dto.setMimeType(image.getMimeType());
        dto.setFileSize(image.getFileSize());
        dto.setWidth(image.getWidth());
        dto.setHeight(image.getHeight());
        dto.setPrimary(image.isPrimary());
        dto.setUploadDate(image.getUploadDate());
        dto.setDescription(image.getDescription());
        
        // Générer les URLs
        dto.setImageUrl("/api/produits/" + image.getProduit().getId() + "/images/" + image.getId());
        dto.setThumbnailUrl("/api/produits/" + image.getProduit().getId() + "/images/" + image.getId() + "/thumbnail");
        dto.setDownloadUrl("/api/produits/" + image.getProduit().getId() + "/images/" + image.getId() + "/download");
        
        return dto;
    }
    
    // Classe interne pour les métadonnées d'image
    private static class ImageMetadata {
        int width;
        int height;
        
        ImageMetadata(int width, int height) {
            this.width = width;
            this.height = height;
        }
    }
}




package com.example.Richbondbakend.service;

import com.example.Richbondbakend.dto.RelevePrixImageFileDTO;
import com.example.Richbondbakend.entity.RelevePrix;
import com.example.Richbondbakend.entity.RelevePrixImageFile;
import com.example.Richbondbakend.repository.RelevePrixImageFileRepository;
import com.example.Richbondbakend.repository.RelevePrixRepository;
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
public class RelevePrixImageService {
    
    private static final Logger logger = LoggerFactory.getLogger(RelevePrixImageService.class);
    
    @Value("${app.upload.dir:./upload-dir}")
    private String uploadDir;
    
    @Autowired
    private RelevePrixImageFileRepository imageRepository;
    
    @Autowired
    private RelevePrixRepository relevePrixRepository;
    
    /**
     * Upload une image pour un relevé de prix
     */
    public RelevePrixImageFileDTO uploadImage(Long relevePrixId, MultipartFile file, String description) {
        try {
            // Vérifier que le relevé de prix existe
            RelevePrix relevePrix = relevePrixRepository.findById(relevePrixId)
                    .orElseThrow(() -> new RuntimeException("Relevé de prix non trouvé: " + relevePrixId));
            
            // Validation du fichier
            validateFile(file);
            
            // Génération du nom de fichier unique
            String fileName = generateFileName(file.getOriginalFilename(), relevePrixId);
            
            // Sauvegarde du fichier
            String filePath = storeFile(file, fileName, relevePrixId);
            
            // Vérifier que le fichier a été sauvegardé correctement
            if (filePath == null || filePath.isEmpty()) {
                throw new RuntimeException("Erreur lors de la sauvegarde du fichier");
            }
            
            // Génération de la thumbnail (optionnelle, en cas d'erreur on continue sans thumbnail)
            String thumbnailPath = null;
            try {
                thumbnailPath = generateThumbnail(filePath, fileName, relevePrixId);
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
            
            // Créer l'entité RelevePrixImageFile
            RelevePrixImageFile image = new RelevePrixImageFile();
            image.setRelevePrix(relevePrix);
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
            
            // Définir comme image principale si c'est la première image
            long imageCount = imageRepository.countByRelevePrixId(relevePrixId);
            image.setPrimary(imageCount == 0);
            
            image.setDescription(description);
            
            // Sauvegarder en base de données
            RelevePrixImageFile savedImage = imageRepository.save(image);
            
            logger.info("Image uploadée pour le relevé de prix {}: {}", relevePrixId, fileName);
            
            // Convertir en DTO
            return convertToDTO(savedImage);
            
        } catch (Exception e) {
            logger.error("Erreur lors de l'upload de l'image pour le relevé de prix {}", relevePrixId, e);
            throw new RuntimeException("Erreur lors de l'upload de l'image", e);
        }
    }
    
    /**
     * Récupérer toutes les images d'un relevé de prix
     */
    public List<RelevePrixImageFileDTO> getImagesByRelevePrix(Long relevePrixId) {
        try {
            logger.info("Récupération des images pour le relevé de prix {}", relevePrixId);
            
            List<RelevePrixImageFile> images = imageRepository.findByRelevePrixIdOrderByUploadDateAsc(relevePrixId);
            List<RelevePrixImageFileDTO> dtos = images.stream()
                    .map(this::convertToDTO)
                    .collect(Collectors.toList());
            
            logger.info("Trouvé {} images pour le relevé de prix {}", dtos.size(), relevePrixId);
            return dtos;
            
        } catch (Exception e) {
            logger.error("Erreur lors de la récupération des images du relevé de prix {}", relevePrixId, e);
            throw new RuntimeException("Erreur lors de la récupération des images", e);
        }
    }
    
    /**
     * Récupérer l'image principale d'un relevé de prix
     */
    public RelevePrixImageFileDTO getPrimaryImage(Long relevePrixId) {
        try {
            logger.info("Récupération de l'image principale pour le relevé de prix {}", relevePrixId);
            
            Optional<RelevePrixImageFile> primaryImage = imageRepository.findPrimaryImageByRelevePrixId(relevePrixId);
            
            if (primaryImage.isPresent()) {
                return convertToDTO(primaryImage.get());
            } else {
                // Si pas d'image principale, prendre la première image
                List<RelevePrixImageFile> images = imageRepository.findByRelevePrixIdOrderByUploadDateAsc(relevePrixId);
                if (!images.isEmpty()) {
                    return convertToDTO(images.get(0));
                }
                return null;
            }
            
        } catch (Exception e) {
            logger.error("Erreur lors de la récupération de l'image principale du relevé de prix {}", relevePrixId, e);
            throw new RuntimeException("Erreur lors de la récupération de l'image principale", e);
        }
    }
    
    /**
     * Supprimer une image
     */
    public void deleteImage(Long imageId) {
        try {
            logger.info("Suppression de l'image {}", imageId);
            
            RelevePrixImageFile image = imageRepository.findById(imageId)
                    .orElseThrow(() -> new RuntimeException("Image non trouvée: " + imageId));
            
            // Supprimer le fichier physique
            deletePhysicalFile(image.getFilePath());
            if (image.getThumbnailPath() != null) {
                deletePhysicalFile(image.getThumbnailPath());
            }
            
            // Supprimer de la base de données
            imageRepository.delete(image);
            
            logger.info("Image {} supprimée avec succès", imageId);
            
        } catch (Exception e) {
            logger.error("Erreur lors de la suppression de l'image {}", imageId, e);
            throw new RuntimeException("Erreur lors de la suppression de l'image", e);
        }
    }
    
    /**
     * Supprimer toutes les images d'un relevé de prix
     */
    public void deleteAllImagesByRelevePrix(Long relevePrixId) {
        try {
            logger.info("Suppression de toutes les images du relevé de prix {}", relevePrixId);
            
            List<RelevePrixImageFile> images = imageRepository.findByRelevePrixIdOrderByUploadDateAsc(relevePrixId);
            
            for (RelevePrixImageFile image : images) {
                // Supprimer les fichiers physiques
                deletePhysicalFile(image.getFilePath());
                if (image.getThumbnailPath() != null) {
                    deletePhysicalFile(image.getThumbnailPath());
                }
            }
            
            // Supprimer de la base de données
            imageRepository.deleteByRelevePrixId(relevePrixId);
            
            logger.info("Toutes les images du relevé de prix {} ont été supprimées", relevePrixId);
            
        } catch (Exception e) {
            logger.error("Erreur lors de la suppression des images du relevé de prix {}", relevePrixId, e);
            throw new RuntimeException("Erreur lors de la suppression des images", e);
        }
    }
    
    /**
     * Récupérer une image en tant que ressource
     */
    public Resource loadImageAsResource(String fileName) {
        try {
            Path filePath = Paths.get(uploadDir).resolve("releve-prix").resolve(fileName).normalize();
            Resource resource = new UrlResource(filePath.toUri());
            
            if (resource.exists()) {
                return resource;
            } else {
                throw new RuntimeException("Fichier non trouvé: " + fileName);
            }
        } catch (MalformedURLException ex) {
            throw new RuntimeException("Fichier non trouvé: " + fileName, ex);
        }
    }
    
    /**
     * Récupérer une thumbnail en tant que ressource
     */
    public Resource loadThumbnailAsResource(String fileName) {
        try {
            Path filePath = Paths.get(uploadDir).resolve("releve-prix").resolve("thumbnails").resolve(fileName).normalize();
            Resource resource = new UrlResource(filePath.toUri());
            
            if (resource.exists()) {
                return resource;
            } else {
                // Si la thumbnail n'existe pas, retourner l'image originale
                return loadImageAsResource(fileName);
            }
        } catch (MalformedURLException ex) {
            throw new RuntimeException("Thumbnail non trouvée: " + fileName, ex);
        }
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
    
    private String generateFileName(String originalFilename, Long relevePrixId) {
        String extension = getFileExtension(originalFilename);
        return String.format("releve_%d_%s%s", 
            relevePrixId, 
            LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")),
            extension);
    }
    
    private String getFileExtension(String filename) {
        int lastDot = filename.lastIndexOf('.');
        return (lastDot == -1) ? ".jpg" : filename.substring(lastDot);
    }
    
    private String storeFile(MultipartFile file, String fileName, Long relevePrixId) throws IOException {
        Path releveDir = Paths.get(uploadDir, "releve-prix", relevePrixId.toString());
        Files.createDirectories(releveDir);
        
        Path targetLocation = releveDir.resolve(fileName);
        Files.copy(file.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);
        
        return targetLocation.toString();
    }
    
    private String generateThumbnail(String originalPath, String fileName, Long relevePrixId) throws IOException {
        try {
            // Créer le répertoire des thumbnails
            Path thumbnailDir = Paths.get(uploadDir, "releve-prix", relevePrixId.toString(), "thumbnails");
            Files.createDirectories(thumbnailDir);
            
            // Charger l'image originale
            BufferedImage originalImage = ImageIO.read(Paths.get(originalPath).toFile());
            
            // Calculer les nouvelles dimensions (max 300x300)
            int maxSize = 300;
            int newWidth = originalImage.getWidth();
            int newHeight = originalImage.getHeight();
            
            if (newWidth > maxSize || newHeight > maxSize) {
                double ratio = Math.min((double) maxSize / newWidth, (double) maxSize / newHeight);
                newWidth = (int) (newWidth * ratio);
                newHeight = (int) (newHeight * ratio);
            }
            
            // Créer la thumbnail
            BufferedImage thumbnail = new BufferedImage(newWidth, newHeight, BufferedImage.TYPE_INT_RGB);
            Graphics2D g2d = thumbnail.createGraphics();
            g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g2d.drawImage(originalImage, 0, 0, newWidth, newHeight, null);
            g2d.dispose();
            
            // Sauvegarder la thumbnail
            String thumbnailFileName = "thumb_" + fileName;
            Path thumbnailPath = thumbnailDir.resolve(thumbnailFileName);
            String format = getFileExtension(fileName).substring(1);
            ImageIO.write(thumbnail, format, thumbnailPath.toFile());
            
            return thumbnailPath.toString();
            
        } catch (Exception e) {
            logger.error("Erreur lors de la génération de la thumbnail pour {}", fileName, e);
            throw new IOException("Impossible de générer la thumbnail", e);
        }
    }
    
    private ImageMetadata getImageMetadata(MultipartFile file) throws IOException {
        BufferedImage image = ImageIO.read(file.getInputStream());
        if (image != null) {
            return new ImageMetadata(image.getWidth(), image.getHeight());
        }
        return null;
    }
    
    private void deletePhysicalFile(String filePath) {
        try {
            if (filePath != null && !filePath.isEmpty()) {
                Path path = Paths.get(filePath);
                if (Files.exists(path)) {
                    Files.delete(path);
                    logger.info("Fichier physique supprimé: {}", filePath);
                }
            }
        } catch (IOException e) {
            logger.warn("Impossible de supprimer le fichier physique {}: {}", filePath, e.getMessage());
        }
    }
    
    private RelevePrixImageFileDTO convertToDTO(RelevePrixImageFile image) {
        RelevePrixImageFileDTO dto = new RelevePrixImageFileDTO();
        dto.setId(image.getId());
        dto.setRelevePrixId(image.getRelevePrix().getId());
        dto.setFileName(image.getFileName());
        dto.setOriginalFileName(image.getOriginalFileName());
        dto.setFilePath(image.getFilePath());
        dto.setThumbnailPath(image.getThumbnailPath());
        dto.setMimeType(image.getMimeType());
        dto.setFileSize(image.getFileSize());
        dto.setWidth(image.getWidth());
        dto.setHeight(image.getHeight());
        dto.setPrimary(image.isPrimary());
        dto.setUploadDate(image.getUploadDate());
        dto.setDescription(image.getDescription());
        
        // Générer l'URL complète pour l'accès
        String imageUrl = "/api/releve-prix/images/" + image.getFileName();
        dto.setImageUrl(imageUrl);
        
        return dto;
    }
    
    // Classe interne pour les métadonnées d'image
    private static class ImageMetadata {
        final int width;
        final int height;
        
        ImageMetadata(int width, int height) {
            this.width = width;
            this.height = height;
        }
    }
}



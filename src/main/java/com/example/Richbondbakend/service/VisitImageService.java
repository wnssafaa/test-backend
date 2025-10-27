package com.example.Richbondbakend.service;

import com.example.Richbondbakend.dto.VisitImageDto;
import com.example.Richbondbakend.entity.Visit;
import com.example.Richbondbakend.entity.VisitImage;
import com.example.Richbondbakend.repository.VisitImageRepository;
import com.example.Richbondbakend.repository.VisiteRepository;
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
public class VisitImageService {
    
    private static final Logger logger = LoggerFactory.getLogger(VisitImageService.class);
    
    @Value("${app.upload.dir:./upload-dir}")
    private String uploadDir;
    
    @Autowired
    private VisitImageRepository imageRepository;
    
    @Autowired
    private VisiteRepository visitRepository;
    
    /**
     * Upload une image pour une visite
     */
    public VisitImageDto uploadImage(Long visitId, MultipartFile file, String description) {
        try {
            // Vérifier que la visite existe
            Visit visit = visitRepository.findById(visitId)
                    .orElseThrow(() -> new RuntimeException("Visite non trouvée: " + visitId));
            
            // Validation du fichier
            validateFile(file);
            
            // Génération du nom de fichier unique
            String fileName = generateFileName(file.getOriginalFilename(), visitId);
            
            // Sauvegarde du fichier
            String filePath = storeFile(file, fileName, visitId);
            
            // Vérifier que le fichier a été sauvegardé correctement
            if (filePath == null || filePath.isEmpty()) {
                throw new RuntimeException("Erreur lors de la sauvegarde du fichier");
            }
            
            // Génération de la thumbnail (optionnelle, en cas d'erreur on continue sans thumbnail)
            String thumbnailPath = null;
            try {
                thumbnailPath = generateThumbnail(filePath, fileName, visitId);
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
            
            // Créer l'entité VisitImage
            VisitImage image = new VisitImage();
            image.setVisit(visit);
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
            
            image.setDescription(description);
            
            // Sauvegarder en base de données
            VisitImage savedImage = imageRepository.save(image);
            
            logger.info("Image uploadée pour la visite {}: {}", visitId, fileName);
            
            // Convertir en DTO
            return convertToDTO(savedImage);
            
        } catch (Exception e) {
            logger.error("Erreur lors de l'upload de l'image pour la visite {}", visitId, e);
            throw new RuntimeException("Erreur lors de l'upload de l'image", e);
        }
    }
    
    /**
     * Récupérer toutes les images d'une visite
     */
    public List<VisitImageDto> getImagesByVisit(Long visitId) {
        List<VisitImage> images = imageRepository.findByVisitIdOrderByUploadDate(visitId);
        return images.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    /**
     * Récupérer une image par son ID
     */
    public VisitImageDto getImageById(Long imageId) {
        Optional<VisitImage> image = imageRepository.findById(imageId);
        return image.map(this::convertToDTO).orElse(null);
    }
    
    /**
     * Récupérer une image comme ressource
     */
    public Resource getImageAsResource(Long imageId) {
        VisitImage image = imageRepository.findById(imageId)
                .orElseThrow(() -> new RuntimeException("Image non trouvée: " + imageId));
        
        return loadFileAsResource(image.getFilePath());
    }
    
    /**
     * Récupérer une thumbnail comme ressource
     */
    public Resource getThumbnailAsResource(Long imageId) {
        VisitImage image = imageRepository.findById(imageId)
                .orElseThrow(() -> new RuntimeException("Image non trouvée: " + imageId));
        
        return loadFileAsResource(image.getThumbnailPath());
    }
    
    /**
     * Supprimer une image
     */
    public void deleteImage(Long imageId) {
        VisitImage image = imageRepository.findById(imageId)
                .orElseThrow(() -> new RuntimeException("Image non trouvée: " + imageId));
        
        try {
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
     * Supprimer toutes les images d'une visite
     */
    public void deleteAllImagesByVisit(Long visitId) {
        List<VisitImage> images = imageRepository.findByVisitId(visitId);
        
        for (VisitImage image : images) {
            try {
                // Supprimer les fichiers physiques
                deletePhysicalFile(image.getFilePath());
                if (image.getThumbnailPath() != null) {
                    deletePhysicalFile(image.getThumbnailPath());
                }
            } catch (Exception e) {
                logger.warn("Impossible de supprimer le fichier physique pour l'image {}: {}", image.getId(), e.getMessage());
            }
        }
        
        // Supprimer de la base de données
        imageRepository.deleteByVisitId(visitId);
        
        logger.info("Toutes les images de la visite {} ont été supprimées", visitId);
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
    
    private String generateFileName(String originalFilename, Long visitId) {
        String extension = getFileExtension(originalFilename);
        return String.format("visit_%d_%s%s", 
            visitId, 
            LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")),
            extension);
    }
    
    private String getFileExtension(String filename) {
        int lastDot = filename.lastIndexOf('.');
        return (lastDot == -1) ? ".jpg" : filename.substring(lastDot);
    }
    
    private String storeFile(MultipartFile file, String fileName, Long visitId) throws IOException {
        Path visitDir = Paths.get(uploadDir, "visits", visitId.toString());
        Files.createDirectories(visitDir);
        
        Path targetLocation = visitDir.resolve(fileName);
        Files.copy(file.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);
        
        return targetLocation.toString();
    }
    
    private String generateThumbnail(String originalFilePath, String fileName, Long visitId) throws IOException {
        Path originalPath = Paths.get(originalFilePath);
        Path visitDir = Paths.get(uploadDir, "visits", visitId.toString(), "thumbnails");
        Files.createDirectories(visitDir);
        
        String thumbnailFileName = "thumb_" + fileName;
        Path thumbnailPath = visitDir.resolve(thumbnailFileName);
        
        // Créer la thumbnail
        BufferedImage originalImage = ImageIO.read(originalPath.toFile());
        BufferedImage thumbnail = new BufferedImage(200, 200, BufferedImage.TYPE_INT_RGB);
        
        Graphics2D g2d = thumbnail.createGraphics();
        g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g2d.drawImage(originalImage, 0, 0, 200, 200, null);
        g2d.dispose();
        
        ImageIO.write(thumbnail, "jpg", thumbnailPath.toFile());
        
        return thumbnailPath.toString();
    }
    
    private ImageMetadata getImageMetadata(MultipartFile file) throws IOException {
        BufferedImage image = ImageIO.read(file.getInputStream());
        if (image != null) {
            return new ImageMetadata(image.getWidth(), image.getHeight());
        }
        return null;
    }
    
    private Resource loadFileAsResource(String filePath) {
        try {
            Path path = Paths.get(filePath);
            Resource resource = new UrlResource(path.toUri());
            if (resource.exists() && resource.isReadable()) {
                return resource;
            } else {
                throw new RuntimeException("Fichier non trouvé: " + filePath);
            }
        } catch (Exception e) {
            throw new RuntimeException("Erreur lors du chargement du fichier: " + filePath, e);
        }
    }
    
    private void deletePhysicalFile(String filePath) {
        try {
            Path path = Paths.get(filePath);
            Files.deleteIfExists(path);
        } catch (IOException e) {
            logger.warn("Impossible de supprimer le fichier physique: {}", filePath);
        }
    }
    
    private VisitImageDto convertToDTO(VisitImage image) {
        VisitImageDto dto = new VisitImageDto();
        dto.setId(image.getId());
        dto.setVisitId(image.getVisit() != null ? image.getVisit().getId() : null);
        dto.setFileName(image.getFileName());
        dto.setOriginalFileName(image.getOriginalFileName());
        dto.setMimeType(image.getMimeType());
        dto.setFileSize(image.getFileSize());
        dto.setWidth(image.getWidth());
        dto.setHeight(image.getHeight());
        dto.setUploadDate(image.getUploadDate());
        dto.setDescription(image.getDescription());
        
        // Générer les URLs
        dto.setImageUrl("/api/visits/" + image.getVisit().getId() + "/images/" + image.getId());
        dto.setThumbnailUrl("/api/visits/" + image.getVisit().getId() + "/images/" + image.getId() + "/thumbnail");
        dto.setDownloadUrl("/api/visits/" + image.getVisit().getId() + "/images/" + image.getId() + "/download");
        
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
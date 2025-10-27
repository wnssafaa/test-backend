package com.example.Richbondbakend.service;

import com.example.Richbondbakend.dto.UserImageDTO;
import com.example.Richbondbakend.entity.user;
import com.example.Richbondbakend.entity.UserImage;
import com.example.Richbondbakend.repository.UserImageRepository;
import com.example.Richbondbakend.repository.userRepository;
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
import java.util.Optional;

@Service
@Transactional
public class UserImageService {
    
    private static final Logger logger = LoggerFactory.getLogger(UserImageService.class);
    
    @Value("${app.upload.dir:./upload-dir}")
    private String uploadDir;
    
    @Autowired
    private UserImageRepository imageRepository;
    
    @Autowired
    private userRepository userRepository;
    
    /**
     * Upload une image pour un utilisateur (remplace l'ancienne si elle existe)
     */
    public UserImageDTO uploadImage(Long userId, MultipartFile file, String description) {
        try {
            // Vérifier que l'utilisateur existe
            user user = userRepository.findById(userId)
                    .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé: " + userId));
            
            // Validation du fichier
            validateFile(file);
            
            // Supprimer l'ancienne image si elle existe
            deleteExistingImage(userId);
            
            // Génération du nom de fichier unique
            String fileName = generateFileName(file.getOriginalFilename(), userId);
            
            // Sauvegarde du fichier
            String filePath = storeFile(file, fileName, userId);
            
            // Vérifier que le fichier a été sauvegardé correctement
            if (filePath == null || filePath.isEmpty()) {
                throw new RuntimeException("Erreur lors de la sauvegarde du fichier");
            }
            
            // Génération de la thumbnail (optionnelle, en cas d'erreur on continue sans thumbnail)
            String thumbnailPath = null;
            try {
                thumbnailPath = generateThumbnail(filePath, fileName, userId);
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
            
            // Créer l'entité UserImage
            UserImage image = new UserImage();
            image.setUser(user);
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
            UserImage savedImage = imageRepository.save(image);
            
            logger.info("Image uploadée pour l'utilisateur {}: {}", userId, fileName);
            
            // Convertir en DTO
            return convertToDTO(savedImage);
            
        } catch (Exception e) {
            logger.error("Erreur lors de l'upload de l'image pour l'utilisateur {}", userId, e);
            throw new RuntimeException("Erreur lors de l'upload de l'image", e);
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
    public UserImageDTO updateImage(Long userId, MultipartFile file, String description) {
        try {
            // Vérifier que l'utilisateur existe
            user user = userRepository.findById(userId)
                    .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé: " + userId));
            
            // Vérifier que l'utilisateur a déjà une image
            Optional<UserImage> existingImageOpt = imageRepository.findByUserId(userId);
            if (existingImageOpt.isEmpty()) {
                throw new RuntimeException("Aucune image existante pour cet utilisateur. Utilisez l'endpoint POST pour créer une nouvelle image.");
            }
            UserImage existingImage = existingImageOpt.get();
            
            // Validation du fichier
            validateFile(file);
            
            // Supprimer l'ancien fichier physique
            deletePhysicalFile(existingImage.getFilePath());
            if (existingImage.getThumbnailPath() != null) {
                deletePhysicalFile(existingImage.getThumbnailPath());
            }
            
            // Génération du nouveau nom de fichier unique
            String fileName = generateFileName(file.getOriginalFilename(), userId);
            
            // Sauvegarde du nouveau fichier
            String filePath = storeFile(file, fileName, userId);
            
            // Vérifier que le fichier a été sauvegardé correctement
            if (filePath == null || filePath.isEmpty()) {
                throw new RuntimeException("Erreur lors de la sauvegarde du fichier");
            }
            
            // Génération de la nouvelle thumbnail (optionnelle, en cas d'erreur on continue sans thumbnail)
            String thumbnailPath = null;
            try {
                thumbnailPath = generateThumbnail(filePath, fileName, userId);
            } catch (Exception e) {
                logger.warn("Impossible de générer la thumbnail pour l'image {}: {}", fileName, e.getMessage());
                // On continue sans thumbnail
            }
            
            // Récupération des métadonnées de la nouvelle image (optionnelle)
            ImageMetadata metadata = null;
            try {
                metadata = getImageMetadata(file);
            } catch (Exception e) {
                logger.warn("Impossible de récupérer les métadonnées de l'image {}: {}", fileName, e.getMessage());
                // On continue sans métadonnées
            }
            
            // Mettre à jour l'entité UserImage existante
            existingImage.setFileName(fileName);
            existingImage.setOriginalFileName(file.getOriginalFilename());
            existingImage.setFilePath(filePath);
            existingImage.setThumbnailPath(thumbnailPath);
            existingImage.setMimeType(file.getContentType());
            existingImage.setFileSize(file.getSize());
            
            // Définir les dimensions si les métadonnées sont disponibles
            if (metadata != null) {
                existingImage.setWidth(metadata.width);
                existingImage.setHeight(metadata.height);
            } else {
                // Valeurs par défaut si les métadonnées ne sont pas disponibles
                existingImage.setWidth(0);
                existingImage.setHeight(0);
            }
            
            // Mettre à jour la description si fournie
            if (description != null) {
                existingImage.setDescription(description);
            }
            
            // Sauvegarder les modifications en base de données
            UserImage updatedImage = imageRepository.save(existingImage);
            
            logger.info("Image mise à jour pour l'utilisateur {}: {}", userId, fileName);
            
            // Convertir en DTO
            return convertToDTO(updatedImage);
            
        } catch (Exception e) {
            logger.error("Erreur lors de la mise à jour de l'image pour l'utilisateur {}", userId, e);
            throw new RuntimeException("Erreur lors de la mise à jour de l'image", e);
        }
    }
    
    /**
     * Récupérer l'image d'un utilisateur (OneToOne)
     */
    public UserImageDTO getImageByUser(Long userId) {
        Optional<UserImage> image = imageRepository.findByUserId(userId);
        return image.map(this::convertToDTO).orElse(null);
    }
    
    /**
     * Récupérer une image par son ID
     */
    public UserImage getImageById(Long imageId) {
        return imageRepository.findById(imageId)
                .orElseThrow(() -> new RuntimeException("Image non trouvée: " + imageId));
    }
    
    /**
     * Supprimer une image
     */
    public void deleteImage(Long imageId) {
        try {
            UserImage image = imageRepository.findById(imageId)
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
     * Récupérer une image comme ressource pour téléchargement
     */
    public Resource getImageAsResource(Long imageId) {
        UserImage image = imageRepository.findById(imageId)
                .orElseThrow(() -> new RuntimeException("Image non trouvée: " + imageId));
        
        return loadFileAsResource(image.getFilePath());
    }
    
    /**
     * Récupérer une thumbnail comme ressource
     */
    public Resource getThumbnailAsResource(Long imageId) {
        UserImage image = imageRepository.findById(imageId)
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
    
    private String generateFileName(String originalFilename, Long userId) {
        String extension = getFileExtension(originalFilename);
        return String.format("user_%d_%s%s", 
            userId, 
            LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")),
            extension);
    }
    
    private String getFileExtension(String filename) {
        int lastDot = filename.lastIndexOf('.');
        return (lastDot == -1) ? ".jpg" : filename.substring(lastDot);
    }
    
    private String storeFile(MultipartFile file, String fileName, Long userId) throws IOException {
        Path userDir = Paths.get(uploadDir, "users", userId.toString());
        Files.createDirectories(userDir);
        
        Path targetLocation = userDir.resolve(fileName);
        Files.copy(file.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);
        
        return targetLocation.toString();
    }
    
    private String generateThumbnail(String filePath, String fileName, Long userId) throws IOException {
        Path sourcePath = Paths.get(filePath);
        Path thumbnailDir = Paths.get(uploadDir, "users", userId.toString(), "thumbnails");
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
    
    private void deleteExistingImage(Long userId) {
        Optional<UserImage> existingImage = imageRepository.findByUserId(userId);
        if (existingImage.isPresent()) {
            UserImage image = existingImage.get();
            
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
            logger.info("Ancienne image supprimée pour l'utilisateur {}", userId);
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
    
    private UserImageDTO convertToDTO(UserImage image) {
        UserImageDTO dto = new UserImageDTO();
        dto.setId(image.getId());
        dto.setUserId(image.getUser().getId());
        dto.setFileName(image.getFileName());
        dto.setOriginalFileName(image.getOriginalFileName());
        dto.setMimeType(image.getMimeType());
        dto.setFileSize(image.getFileSize());
        dto.setWidth(image.getWidth());
        dto.setHeight(image.getHeight());
        dto.setUploadDate(image.getUploadDate());
        dto.setDescription(image.getDescription());
        
        // Générer les URLs
        dto.setImageUrl("/api/users/" + image.getUser().getId() + "/images/" + image.getId());
        dto.setThumbnailUrl("/api/users/" + image.getUser().getId() + "/images/" + image.getId() + "/thumbnail");
        dto.setDownloadUrl("/api/users/" + image.getUser().getId() + "/images/" + image.getId() + "/download");
        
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

package com.example.Richbondbakend.repository;

import com.example.Richbondbakend.entity.RelevePrixImageFile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RelevePrixImageFileRepository extends JpaRepository<RelevePrixImageFile, Long> {
    
    /**
     * Trouver toutes les images d'un relevé de prix
     */
    List<RelevePrixImageFile> findByRelevePrixIdOrderByUploadDateAsc(Long relevePrixId);
    
    /**
     * Trouver l'image principale d'un relevé de prix
     */
    @Query("SELECT r FROM RelevePrixImageFile r WHERE r.relevePrix.id = :relevePrixId AND r.isPrimary = true")
    Optional<RelevePrixImageFile> findPrimaryImageByRelevePrixId(@Param("relevePrixId") Long relevePrixId);
    
    /**
     * Compter le nombre d'images d'un relevé de prix
     */
    long countByRelevePrixId(Long relevePrixId);
    
    /**
     * Supprimer toutes les images d'un relevé de prix
     */
    void deleteByRelevePrixId(Long relevePrixId);
    
    /**
     * Trouver une image par son nom de fichier
     */
    Optional<RelevePrixImageFile> findByFileName(String fileName);
}



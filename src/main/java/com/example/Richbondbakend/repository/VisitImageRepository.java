package com.example.Richbondbakend.repository;

import com.example.Richbondbakend.entity.VisitImage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface VisitImageRepository extends JpaRepository<VisitImage, Long> {
    
    /**
     * Récupérer toutes les images d'une visite
     */
    List<VisitImage> findByVisitId(Long visitId);
    
    /**
     * Récupérer toutes les images d'une visite avec eager loading
     */
    @Query("SELECT vi FROM VisitImage vi WHERE vi.visit.id = :visitId ORDER BY vi.uploadDate ASC")
    List<VisitImage> findByVisitIdOrderByUploadDate(Long visitId);
    
    /**
     * Compter le nombre d'images d'une visite
     */
    long countByVisitId(Long visitId);
    
    /**
     * Supprimer toutes les images d'une visite
     */
    void deleteByVisitId(Long visitId);
    
    /**
     * Vérifier si une visite a des images
     */
    boolean existsByVisitId(Long visitId);
}
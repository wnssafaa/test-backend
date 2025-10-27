package com.example.Richbondbakend.repository;

import com.example.Richbondbakend.entity.RelevePrix;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RelevePrixRepository extends JpaRepository<RelevePrix, Long> {
    
    /**
     * Récupérer les relevés de prix d'un merchandiser pour une planification
     */
    List<RelevePrix> findByMerchandiserIdAndPlanificationId(Long merchandiserId, Long planificationId);
    
    /**
     * Récupérer tous les relevés d'un merchandiser
     */
    List<RelevePrix> findByMerchandiserId(Long merchandiserId);
    
    /**
     * Récupérer tous les relevés d'une planification
     */
    List<RelevePrix> findByPlanificationId(Long planificationId);
    
    /**
     * Récupérer les relevés par nom de marque
     */
    List<RelevePrix> findByMarqueNom(String marqueNom);
    
    /**
     * Récupérer les noms de marques distinctes pour un merchandiser
     */
    @Query("SELECT DISTINCT r.marqueNom FROM RelevePrix r WHERE r.merchandiser.id = :merchandiserId ORDER BY r.marqueNom")
    List<String> findDistinctMarquesByMerchandiserId(@Param("merchandiserId") Long merchandiserId);
    
    /**
     * Vérifier si un relevé existe déjà pour une combinaison merchandiser/planification/marque
     */
    @Query("SELECT r FROM RelevePrix r WHERE r.merchandiser.id = :merchandiserId AND r.planification.id = :planificationId AND r.marqueNom = :marqueNom")
    Optional<RelevePrix> findByMerchandiserAndPlanificationAndMarque(@Param("merchandiserId") Long merchandiserId, 
                                                                     @Param("planificationId") Long planificationId, 
                                                                     @Param("marqueNom") String marqueNom);
    
    /**
     * Récupérer les relevés d'un merchandiser pour une planification avec les images
     */
    @Query("SELECT DISTINCT r FROM RelevePrix r LEFT JOIN FETCH r.imageFiles WHERE r.merchandiser.id = :merchandiserId AND r.planification.id = :planificationId")
    List<RelevePrix> findByMerchandiserIdAndPlanificationIdWithImages(@Param("merchandiserId") Long merchandiserId, 
                                                                      @Param("planificationId") Long planificationId);
    
    /**
     * Compter le nombre de relevés pour un merchandiser et une planification
     */
    @Query("SELECT COUNT(r) FROM RelevePrix r WHERE r.merchandiser.id = :merchandiserId AND r.planification.id = :planificationId")
    long countByMerchandiserIdAndPlanificationId(@Param("merchandiserId") Long merchandiserId, 
                                                @Param("planificationId") Long planificationId);
    
    /**
     * Récupérer les relevés récents d'un merchandiser (derniers 30 jours)
     */
    @Query("SELECT r FROM RelevePrix r WHERE r.merchandiser.id = :merchandiserId AND r.dateCreation >= :dateLimite ORDER BY r.dateCreation DESC")
    List<RelevePrix> findRecentRelevesByMerchandiserId(@Param("merchandiserId") Long merchandiserId, 
                                                      @Param("dateLimite") java.time.LocalDateTime dateLimite);
}

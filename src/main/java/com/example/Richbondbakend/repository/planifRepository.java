package com.example.Richbondbakend.repository;

import com.example.Richbondbakend.entity.Merchendiseur;
import com.example.Richbondbakend.entity.Planification;
import com.example.Richbondbakend.entity.StatutVisite;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface planifRepository extends JpaRepository<Planification,Long>  {


//    static Long countByMerchandiserId(Long merchandiserId) {
//    }
//
//    static Long countByMerchandiserIdAndValideTrue(Long merchandiserId) {
//    }
//
//    static Long countByMerchandiserIdAndDateVisiteAfter(Long merchandiserId, LocalDateTime now) {
//    }
//
//    static Long countByMerchandiserIdAndDateVisiteBefore(Long merchandiserId, LocalDateTime now) {
//    }
//
//    static List<Planification> findByMerchandiserIsNull() {
//    }

    List<Planification> findByMerchandiserIdAndStatut(Long merchandiserId, StatutVisite statut);

    List<Planification> findByMerchandiserId(Long merchandiserId);

    List<Planification> findByMagasinId(Long magasinId);

    List<Planification> findByDateVisite(LocalDateTime dateVisite);

    List<Planification> findByDateVisiteBetween(LocalDateTime start, LocalDateTime end);

    List<Planification> findByValide(boolean valide);

    List<Planification> findByStatut(StatutVisite s);



    java.util.Optional<Planification> findFirstByMerchandiserIdAndDateVisiteAfterOrderByDateVisiteAsc(Long merchandiserId, java.time.LocalDateTime date);

    List<Planification> findByMerchandiserIdOrderByDateVisiteAsc(Long merchandiserId);

    List<Planification> findByMerchandiserIdAndDateVisiteAfterOrderByDateVisiteAsc(Long merchandiserId, LocalDateTime now);

    List<Planification> findByMerchandiserIdAndDateVisiteBeforeOrderByDateVisiteDesc(Long merchandiserId, LocalDateTime now);

    List<Planification> findByMerchandiserIdAndDateVisiteBetween(Long merchandiserId, LocalDateTime startOfWeek, LocalDateTime endOfWeek);

    // Méthodes pour la mise à jour automatique des statuts
    List<Planification> findByStatutAndDateVisiteBefore(StatutVisite statut, LocalDateTime date);
    
    List<Planification> findByStatutAndDateVisiteBetween(StatutVisite statut, LocalDateTime start, LocalDateTime end);
    
    long countByStatut(StatutVisite statut);

    //static List<Planification> findByMerchandiserIdAndDateVisiteBetween(Long merchandiserId, LocalDateTime start, LocalDateTime end);

    // Requête native pour récupérer toutes les planifications d'aujourd'hui (tous statuts)
    @org.springframework.data.jpa.repository.Query(
        "SELECT p FROM Planification p WHERE p.merchandiser.id = :merchandiserId " +
        "AND DATE(p.dateVisite) = CURRENT_DATE"
    )
    List<Planification> findTodayPlanificationsByMerchandiserId(@org.springframework.data.repository.query.Param("merchandiserId") Long merchandiserId);

}
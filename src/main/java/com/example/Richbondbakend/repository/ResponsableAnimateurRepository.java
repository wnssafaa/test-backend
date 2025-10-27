package com.example.Richbondbakend.repository;

import com.example.Richbondbakend.entity.ResponsableAnimateur;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ResponsableAnimateurRepository extends JpaRepository<ResponsableAnimateur, Long> {
    
    // Recherche par nom ou prénom
    List<ResponsableAnimateur> findByNomContainingIgnoreCaseOrPrenomContainingIgnoreCase(String nom, String prenom);
    
    // Recherche par région
    List<ResponsableAnimateur> findByRegion(String region);
    
    // Recherche par ville
    List<ResponsableAnimateur> findByVille(String ville);
    
    // Recherche par email
    Optional<ResponsableAnimateur> findByEmail(String email);
    
    // Recherche par username
    Optional<ResponsableAnimateur> findByUsername(String username);
    
    // Recherche par statut
    List<ResponsableAnimateur> findByStatus(String status);
    
    // Recherche par superviseur
    List<ResponsableAnimateur> findBySuperviseurId(Long superviseurId);
    
    // Recherche par marque couverte
    List<ResponsableAnimateur> findByMarqueCouverteContainingIgnoreCase(String marque);
    
    // Recherche par enseigne
    @Query("SELECT r FROM ResponsableAnimateur r JOIN r.enseignes e WHERE e = :enseigne")
    List<ResponsableAnimateur> findByEnseigne(@Param("enseigne") String enseigne);
    
    // Recherche par type
    List<ResponsableAnimateur> findByType(String type);
    
    // Recherche par statut d'invitation
    List<ResponsableAnimateur> findByInviteStatus(String inviteStatus);
    
    // Recherche des responsables actifs
    @Query("SELECT r FROM ResponsableAnimateur r WHERE r.status = 'ACTIVE'")
    List<ResponsableAnimateur> findActiveResponsables();
    
    // Recherche par plage de dates d'intégration
    @Query("SELECT r FROM ResponsableAnimateur r WHERE r.dateDebutIntegration BETWEEN :startDate AND :endDate")
    List<ResponsableAnimateur> findByDateDebutIntegrationBetween(@Param("startDate") String startDate, @Param("endDate") String endDate);
    
    // Compter les responsables par région
    @Query("SELECT r.region, COUNT(r) FROM ResponsableAnimateur r GROUP BY r.region")
    List<Object[]> countByRegion();
    
    // Compter les responsables par statut
    @Query("SELECT r.status, COUNT(r) FROM ResponsableAnimateur r GROUP BY r.status")
    List<Object[]> countByStatus();
}







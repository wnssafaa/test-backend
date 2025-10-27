package com.example.Richbondbakend.repository;

import com.example.Richbondbakend.entity.Consultant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ConsultantRepository extends JpaRepository<Consultant, Long> {
    
    // Recherche par nom ou prénom
    List<Consultant> findByNomContainingIgnoreCaseOrPrenomContainingIgnoreCase(String nom, String prenom);
    
    // Recherche par région
    List<Consultant> findByRegion(String region);
    
    // Recherche par ville
    List<Consultant> findByVille(String ville);
    
    // Recherche par email
    Optional<Consultant> findByEmail(String email);
    
    // Recherche par username
    Optional<Consultant> findByUsername(String username);
    
    // Recherche par statut
    List<Consultant> findByStatus(String status);
    
    // Recherche par superviseur
    List<Consultant> findBySuperviseurId(Long superviseurId);
    
    // Recherche par spécialité
    List<Consultant> findBySpecialiteContainingIgnoreCase(String specialite);
    
    // Recherche par niveau d'accès
    List<Consultant> findByNiveauAcces(String niveauAcces);
    
    // Recherche par statut de consultation
    List<Consultant> findByStatutConsultation(String statutConsultation);
    
    // Recherche des consultants actifs
    @Query("SELECT c FROM Consultant c WHERE c.status = 'ACTIVE'")
    List<Consultant> findActiveConsultants();
    
    // Recherche par plage de dates de consultation
    @Query("SELECT c FROM Consultant c WHERE c.dateDebutConsultation BETWEEN :startDate AND :endDate")
    List<Consultant> findByDateDebutConsultationBetween(@Param("startDate") String startDate, @Param("endDate") String endDate);
    
    // Compter les consultants par région
    @Query("SELECT c.region, COUNT(c) FROM Consultant c GROUP BY c.region")
    List<Object[]> countByRegion();
    
    // Compter les consultants par spécialité
    @Query("SELECT c.specialite, COUNT(c) FROM Consultant c GROUP BY c.specialite")
    List<Object[]> countBySpecialite();
    
    // Compter les consultants par statut
    @Query("SELECT c.status, COUNT(c) FROM Consultant c GROUP BY c.status")
    List<Object[]> countByStatus();
}







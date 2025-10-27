package com.example.Richbondbakend.repository;

import com.example.Richbondbakend.entity.Merchendiseur;
import com.example.Richbondbakend.entity.superviseur;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface MerchendiseurRepository extends JpaRepository<Merchendiseur,Long> {
    List<Merchendiseur> findByNom(String nom);

    List<Merchendiseur> findByRegion(String region);

    List<Merchendiseur> findBySuperviseur_Id(Long superviseurId);

    List<Merchendiseur> findByType(String type);

    Merchendiseur findByEmail(String email);
    
    Optional<Merchendiseur> findByEmailIgnoreCase(String email);
    
    // Query pour charger les merchandiseurs avec leurs images
    @Query("SELECT m FROM Merchendiseur m LEFT JOIN FETCH m.image")
    List<Merchendiseur> findAllWithImages();

    List<Merchendiseur> findByStatus(String status);
}

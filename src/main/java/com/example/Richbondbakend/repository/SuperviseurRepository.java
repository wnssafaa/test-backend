package com.example.Richbondbakend.repository;

import com.example.Richbondbakend.entity.Region;
import com.example.Richbondbakend.entity.superviseur;
import org.apache.catalina.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface SuperviseurRepository extends JpaRepository<superviseur,Long> {
    List<superviseur> findByNom(String nom);

    List<superviseur> findByRegion(Region region);

    Optional<superviseur> findByEmail(String email);
    
    // Query pour charger les superviseurs avec leurs images
    @Query("SELECT s FROM superviseur s LEFT JOIN FETCH s.image")
    List<superviseur> findAllWithImages();
}

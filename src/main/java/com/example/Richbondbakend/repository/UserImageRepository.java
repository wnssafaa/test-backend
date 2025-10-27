package com.example.Richbondbakend.repository;

import com.example.Richbondbakend.entity.UserImage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserImageRepository extends JpaRepository<UserImage, Long> {
    
    /**
     * Récupérer l'image d'un utilisateur (OneToOne)
     */
    Optional<UserImage> findByUserId(Long userId);
    
    /**
     * Supprimer l'image d'un utilisateur
     */
    void deleteByUserId(Long userId);
    
    /**
     * Vérifier si un utilisateur a une image
     */
    boolean existsByUserId(Long userId);
}


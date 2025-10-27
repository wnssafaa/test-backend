package com.example.Richbondbakend.repository;

import com.example.Richbondbakend.entity.Produit;
import com.example.Richbondbakend.entity.ProduitImage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProduitImageRepository extends JpaRepository<ProduitImage, Long> {
    
    /**
     * Récupérer l'image d'un produit (OneToOne)
     */
    Optional<ProduitImage> findByProduitId(Long produitId);
    
    /**
     * Récupérer l'image principale d'un produit (alias pour findByProduitId)
     */
    Optional<ProduitImage> findByProduitIdAndIsPrimaryTrue(Long produitId);
    
    /**
     * Supprimer l'image d'un produit
     */
    void deleteByProduitId(Long produitId);
    
    /**
     * Vérifier si un produit a une image
     */
    boolean existsByProduitId(Long produitId);
}




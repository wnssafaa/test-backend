package com.example.Richbondbakend.repository;


import com.example.Richbondbakend.dto.VisitProduit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface VisitProduitRepository extends JpaRepository<VisitProduit, Long> {
    
    List<VisitProduit> findByVisitId(Long visitId);
    
    @Query("SELECT vp FROM VisitProduit vp WHERE vp.visit.id = :visitId")
    List<VisitProduit> findVisitProduitsByVisitId(@Param("visitId") Long visitId);
    
    @Query("SELECT vp FROM VisitProduit vp JOIN FETCH vp.produit WHERE vp.visit.id = :visitId")
    List<VisitProduit> findVisitProduitsWithProduitByVisitId(@Param("visitId") Long visitId);
    
    void deleteByVisitId(Long visitId);
}

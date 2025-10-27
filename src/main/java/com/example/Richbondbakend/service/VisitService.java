package com.example.Richbondbakend.service;

import com.example.Richbondbakend.dto.VisitDTO;
import com.example.Richbondbakend.entity.Visit;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface VisitService {
    Visit createVisit(VisitDTO request);

    List<Visit> getAllVisits();

    Visit getVisitById(Long id);

    Visit updateVisit(Long id, VisitDTO request);

    void deleteVisit(Long id);

    // ✅ Version avec DTO
//    Visit getVisitDTOByPlanningId(Long planningId);

    Visit getVisitByPlanningIdWithDetails(Long planningId);

    // ✅ Méthode pour récupérer une Visit par ID de planification
    Visit getVisitByPlanningId(Long planningId);

    /**
     * ✅ NOUVEAU : Récupérer toutes les visites d'un magasin
     */
    List<Visit> getVisitsByMagasinId(Long magasinId);

    /**
     * ✅ NOUVEAU : Récupérer toutes les visites d'un magasin avec détails des produits
     * (pour l'historique du magasin)
     */
    List<VisitDTO> getVisitsHistoryByMagasinId(Long magasinId);
}

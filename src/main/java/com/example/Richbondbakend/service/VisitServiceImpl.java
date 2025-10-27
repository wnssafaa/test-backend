package com.example.Richbondbakend.service;

import com.example.Richbondbakend.dto.VisitDTO;
import com.example.Richbondbakend.dto.VisitProduit;
import com.example.Richbondbakend.dto.VisitProduitDTO;
import com.example.Richbondbakend.entity.Planification;
import com.example.Richbondbakend.entity.Produit;
import com.example.Richbondbakend.entity.Visit;
import com.example.Richbondbakend.entity.VisitImage;

import com.example.Richbondbakend.repository.ProduitRespository;
import com.example.Richbondbakend.repository.VisiteRepository;
import com.example.Richbondbakend.repository.VisitProduitRepository;
import com.example.Richbondbakend.repository.planifRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class VisitServiceImpl implements VisitService {

    @Autowired
    private VisiteRepository visitRepository;

    @Autowired
    private planifRepository planningRepository;
    @Autowired
    private ProduitRespository produitRepository;

    @Autowired
    private VisitProduitRepository visitProduitRepository;

    @Autowired
    private StockService stockService;
    
    @Autowired
    private HistoriqueStockService historiqueStockService;

    @Override
    public Visit createVisit(VisitDTO request) {
        Planification planning = planningRepository.findById(request.getPlanningId())
                .orElseThrow(() -> new RuntimeException("Planning non trouvé"));

        Visit visit = new Visit();
        visit.setPlanning(planning);
        visit.setHeureArrivee(request.getHeureArrivee());
        visit.setHeureDepart(request.getHeureDepart());
        visit.setNombreFacings(request.getNombreFacings());
        visit.setNombreFacingsTotal(request.getNombreFacingsTotal());
        visit.setPrixNormal(request.getPrixNormal());
        visit.setPrixPromotionnel(request.getPrixPromotionnel());
        visit.setNiveauStock(request.getNiveauStock());
        visit.setNouveauteConcurrente(request.getNouveauteConcurrente());
        visit.setPrixNouveaute(request.getPrixNouveaute());
        visit.setLatitude(request.getLatitude());
        visit.setLongitude(request.getLongitude());
        visit.setPhotoPrise(request.isPhotoPrise());


        Visit savedVisit = visitRepository.save(visit);

        if (request.getProduits() != null && !request.getProduits().isEmpty()) {
            final Visit finalVisit = savedVisit; // Variable finale pour la lambda
            List<VisitProduit> visitProduits = request.getProduits().stream()
                    .map(visitProduitDTO -> {
                        Produit produit = produitRepository.findById(visitProduitDTO.getProduitId())
                                .orElseThrow(() -> new RuntimeException("Produit non trouvé avec l'ID: " + visitProduitDTO.getProduitId()));
                        return new VisitProduit(finalVisit, produit,
                                visitProduitDTO.getPrixNouveaute(),
                                visitProduitDTO.getPrixPromotionnel(),
                                visitProduitDTO.getStock(),
                                visitProduitDTO.getFacing());
                    })
                    .collect(Collectors.toList());

            // Sauvegarder les VisitProduit
            visitProduitRepository.saveAll(visitProduits);
            savedVisit.setVisitProduits(visitProduits);

            // Calculer automatiquement le total des facings de tous les produits
            savedVisit.calculerTotalFacingsProduits();

            // Mettre à jour les stocks du magasin pour chaque produit de la visite
            Long magasinId = planning.getMagasin().getId();
            for (VisitProduit visitProduit : visitProduits) {
                // Mettre à jour le stock
                stockService.mettreAJourStockDepuisVisite(
                    visitProduit.getProduit().getId(),
                    magasinId,
                    visitProduit.getStock(),
                    visitProduit.getFacing(),
                    visitProduit.getPrixPromotionnel(),
                    visitProduit.getPrixNouveaute(),
                    savedVisit.getId()
                );
                
                // Capturer dans l'historique
                historiqueStockService.capturerStock(
                    visitProduit.getProduit().getId(),
                    magasinId,
                    savedVisit.getId(),
                    visitProduit.getStock(),
                    visitProduit.getFacing(),
                    visitProduit.getPrixPromotionnel(),
                    visitProduit.getPrixNouveaute()
                );
            }

            // Sauvegarder à nouveau pour persister le totalFacingsProduits
            savedVisit = visitRepository.save(savedVisit);
        }

        return savedVisit;
    }

    @Override
    public List<Visit> getAllVisits() {
        return visitRepository.findAll();
    }

    public List<VisitDTO> getAllVisitDTOs() {
        return visitRepository.findAll().stream()
                .map(VisitDTO::new)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Visit getVisitById(Long id) {
        Visit visit = visitRepository.findVisitWithDetailsById(id).orElse(null);

        // Force le chargement des collections lazy
        if (visit != null) {
            visit.getImages().size();
            visit.getVisitProduits().size();
        }

        return visit;
    }

    @Transactional(readOnly = true)
    public VisitDTO getVisitDTOById(Long id) {
        Visit visit = visitRepository.findVisitWithDetailsById(id)
                .orElseThrow(() -> new RuntimeException("Visite non trouvée"));

        // Force le chargement des collections lazy avant de créer le DTO
        visit.getImages().size();
        visit.getVisitProduits().size();

        return new VisitDTO(visit);
    }

    @Override
    public Visit updateVisit(Long id, VisitDTO request) {
        Visit visit = visitRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Visite non trouvée"));

        Planification planning = planningRepository.findById(request.getPlanningId())
                .orElseThrow(() -> new RuntimeException("Planning non trouvé"));

        visit.setPlanning(planning);
        visit.setHeureArrivee(request.getHeureArrivee());
        visit.setHeureDepart(request.getHeureDepart());
        visit.setNombreFacings(request.getNombreFacings());
        visit.setNombreFacingsTotal(request.getNombreFacingsTotal());
        visit.setPrixNormal(request.getPrixNormal());
        visit.setPrixPromotionnel(request.getPrixPromotionnel());
        visit.setNiveauStock(request.getNiveauStock());
        visit.setNouveauteConcurrente(request.getNouveauteConcurrente());
        visit.setPrixNouveaute(request.getPrixNouveaute());
        visit.setLatitude(request.getLatitude());
        visit.setLongitude(request.getLongitude());
        visit.setPhotoPrise(request.isPhotoPrise());

        // Remplacer complètement les images
        visit.getImages().clear();

        Visit savedVisit = visitRepository.save(visit);

        visitProduitRepository.deleteByVisitId(visit.getId());

        if (request.getProduits() != null && !request.getProduits().isEmpty()) {
            final Visit finalVisit = savedVisit; // Variable finale pour la lambda
            List<VisitProduit> visitProduits = request.getProduits().stream()
                    .map(visitProduitDTO -> {
                        Produit produit = produitRepository.findById(visitProduitDTO.getProduitId())
                                .orElseThrow(() -> new RuntimeException("Produit non trouvé avec l'ID: " + visitProduitDTO.getProduitId()));
                        return new VisitProduit(finalVisit, produit,
                                visitProduitDTO.getPrixNouveaute(),
                                visitProduitDTO.getPrixPromotionnel(),
                                visitProduitDTO.getStock(),
                                visitProduitDTO.getFacing());
                    })
                    .collect(Collectors.toList());

            // Sauvegarder les nouveaux VisitProduit
            visitProduitRepository.saveAll(visitProduits);
            savedVisit.setVisitProduits(visitProduits);

            // Calculer automatiquement le total des facings de tous les produits
            savedVisit.calculerTotalFacingsProduits();

            // Mettre à jour les stocks du magasin pour chaque produit de la visite
            Long magasinId = planning.getMagasin().getId();
            for (VisitProduit visitProduit : visitProduits) {
                // Mettre à jour le stock
                stockService.mettreAJourStockDepuisVisite(
                    visitProduit.getProduit().getId(),
                    magasinId,
                    visitProduit.getStock(),
                    visitProduit.getFacing(),
                    visitProduit.getPrixPromotionnel(),
                    visitProduit.getPrixNouveaute(),
                    savedVisit.getId()
                );
                
                // Capturer dans l'historique
                historiqueStockService.capturerStock(
                    visitProduit.getProduit().getId(),
                    magasinId,
                    savedVisit.getId(),
                    visitProduit.getStock(),
                    visitProduit.getFacing(),
                    visitProduit.getPrixPromotionnel(),
                    visitProduit.getPrixNouveaute()
                );
            }

            // Sauvegarder à nouveau pour persister le totalFacingsProduits
            savedVisit = visitRepository.save(savedVisit);
        }

        return savedVisit;
    }

    @Override
    public void deleteVisit(Long id) {
        visitRepository.deleteById(id);
    }



    @Override
    public Visit getVisitByPlanningId(Long planningId) {
        return visitRepository.findByPlanningId(planningId)
                .orElse(null); // Retourne null si aucune visite trouvée
    }

    // ✅ Méthode pour récupérer une Visit avec détails par ID de planification
    @Override
    @Transactional(readOnly = true)
    public Visit getVisitByPlanningIdWithDetails(Long planningId) {
        Visit visit = visitRepository.findVisitWithDetailsByPlanningId(planningId)
                .orElse(null);

        // Force le chargement des collections lazy pour éviter LazyInitializationException
        if (visit != null) {
            visit.getImages().size(); // Force le chargement des images
            visit.getVisitProduits().size(); // Force le chargement des visitProduits
        }

        return visit;
    }

    /**
     * ✅ NOUVEAU : Récupérer toutes les visites d'un magasin
     */
    @Override
    @Transactional(readOnly = true)
    public List<Visit> getVisitsByMagasinId(Long magasinId) {
        return visitRepository.findByMagasinId(magasinId);
    }

    /**
     * ✅ NOUVEAU : Récupérer l'historique complet des visites d'un magasin avec détails des produits
     * Cette méthode retourne toutes les visites avec les produits et leurs stocks
     */
    @Override
    @Transactional(readOnly = true)
    public List<VisitDTO> getVisitsHistoryByMagasinId(Long magasinId) {
        List<Visit> visits = visitRepository.findByMagasinId(magasinId);
        
        return visits.stream().map(visit -> {
            // Force le chargement des collections lazy
            visit.getImages().size();
            visit.getVisitProduits().size();
            
            // Convertir en DTO
            return new VisitDTO(visit);
        }).collect(Collectors.toList());
    }

}

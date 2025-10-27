package com.example.Richbondbakend.service;

import com.example.Richbondbakend.dto.HistoriqueStockDTO;
import com.example.Richbondbakend.dto.ProduitVariationDTO;
import com.example.Richbondbakend.dto.RapportStockDTO;
import com.example.Richbondbakend.entity.*;
import com.example.Richbondbakend.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
public class HistoriqueStockServiceImpl implements HistoriqueStockService {

    @Autowired
    private HistoriqueStockRepository historiqueStockRepository;

    @Autowired
    private ProduitRespository produitRepository;

    @Autowired
    private MagasinRepository magasinRepository;

    @Autowired
    private VisiteRepository visitRepository;

    @Override
    public HistoriqueStock capturerStock(Long produitId, Long magasinId, Long visitId,
                                         Integer quantite, Integer facing,
                                         Double prixPromotionnel, Double prixNouveaute) {
        Produit produit = produitRepository.findById(produitId)
                .orElseThrow(() -> new RuntimeException("Produit non trouvé"));
        
        Magasin magasin = magasinRepository.findById(magasinId)
                .orElseThrow(() -> new RuntimeException("Magasin non trouvé"));
        
        Visit visit = visitId != null ? visitRepository.findById(visitId).orElse(null) : null;

        // Déterminer le statut
        StatutStock statut;
        if (quantite == null || quantite == 0) {
            statut = StatutStock.RUPTURE;
        } else if (quantite < 5) {
            statut = StatutStock.STOCK_BAS;
        } else {
            statut = StatutStock.DISPONIBLE;
        }

        // Créer l'historique
        HistoriqueStock historique = new HistoriqueStock(
                produit, magasin, visit, quantite, facing,
                prixPromotionnel, prixNouveaute, statut
        );

        // Calculer la variation par rapport à la dernière capture
        Optional<HistoriqueStock> derniereCapture = historiqueStockRepository
                .findFirstByProduitIdAndMagasinIdOrderByDateCaptureDesc(produitId, magasinId);
        
        if (derniereCapture.isPresent()) {
            Integer ancienneQuantite = derniereCapture.get().getQuantite();
            historique.setVariation(quantite - ancienneQuantite);
        } else {
            historique.setVariation(0); // Première capture
        }

        return historiqueStockRepository.save(historique);
    }

    @Override
    @Transactional(readOnly = true)
    public List<HistoriqueStockDTO> getHistorique(Long produitId, Long magasinId) {
        return historiqueStockRepository
                .findByProduitIdAndMagasinIdOrderByDateCaptureDesc(produitId, magasinId)
                .stream()
                .map(HistoriqueStockDTO::new)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<HistoriqueStockDTO> getHistoriqueMagasinPeriode(Long magasinId, 
                                                                  LocalDateTime debut, 
                                                                  LocalDateTime fin) {
        return historiqueStockRepository
                .findByMagasinIdAndDateCaptureBetweenOrderByDateCaptureDesc(magasinId, debut, fin)
                .stream()
                .map(HistoriqueStockDTO::new)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public RapportStockDTO genererRapportHebdomadaire(Long magasinId) {
        LocalDateTime fin = LocalDateTime.now();
        LocalDateTime debut = fin.minusDays(7);
        return genererRapport(magasinId, debut, fin, "SEMAINE");
    }

    @Override
    @Transactional(readOnly = true)
    public RapportStockDTO genererRapportMensuel(Long magasinId) {
        LocalDateTime fin = LocalDateTime.now();
        LocalDateTime debut = fin.minusDays(30);
        return genererRapport(magasinId, debut, fin, "MOIS");
    }

    @Override
    @Transactional(readOnly = true)
    public RapportStockDTO genererRapportPersonnalise(Long magasinId, 
                                                       LocalDateTime debut, 
                                                       LocalDateTime fin) {
        return genererRapport(magasinId, debut, fin, "CUSTOM");
    }

    private RapportStockDTO genererRapport(Long magasinId, LocalDateTime debut, 
                                           LocalDateTime fin, String typePeriode) {
        Magasin magasin = magasinRepository.findById(magasinId)
                .orElseThrow(() -> new RuntimeException("Magasin non trouvé"));

        // Récupérer l'historique de la période
        List<HistoriqueStock> historiques = historiqueStockRepository
                .findByMagasinIdAndDateCaptureBetweenOrderByDateCaptureDesc(magasinId, debut, fin);

        RapportStockDTO rapport = new RapportStockDTO();
        rapport.setMagasinId(magasinId);
        rapport.setMagasinNom(magasin.getNom());
        rapport.setPeriodeDebut(debut);
        rapport.setPeriodeFin(fin);
        rapport.setTypePeriode(typePeriode);

        if (!historiques.isEmpty()) {
            // Calculer le stock au début et à la fin
            Integer stockDebut = historiques.stream()
                    .filter(h -> h.getDateCapture().isBefore(debut.plusHours(24)))
                    .mapToInt(HistoriqueStock::getQuantite)
                    .sum();
            
            Integer stockFin = historiques.stream()
                    .filter(h -> h.getDateCapture().isAfter(fin.minusHours(24)))
                    .mapToInt(HistoriqueStock::getQuantite)
                    .sum();

            rapport.setStockDebutPeriode(stockDebut);
            rapport.setStockFinPeriode(stockFin);
            rapport.setVariationTotale(stockFin - stockDebut);

            // Calculer la variation moyenne
            Double variationMoyenne = historiqueStockRepository
                    .calculerVariationMoyenne(magasinId, debut, fin);
            rapport.setVariationMoyenne(variationMoyenne);

            // Compter le nombre de visites
            Set<Long> visitIds = historiques.stream()
                    .map(h -> h.getVisit() != null ? h.getVisit().getId() : null)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toSet());
            rapport.setNombreVisites(visitIds.size());

            // Convertir l'historique
            List<HistoriqueStockDTO> historiqueDTOs = historiques.stream()
                    .map(HistoriqueStockDTO::new)
                    .collect(Collectors.toList());
            rapport.setHistorique(historiqueDTOs);

            // Top variations
            List<ProduitVariationDTO> topVariations = calculerTopVariations(historiques);
            rapport.setTopVariations(topVariations);
        }

        return rapport;
    }

    private List<ProduitVariationDTO> calculerTopVariations(List<HistoriqueStock> historiques) {
        // Grouper par produit
        Map<Long, List<HistoriqueStock>> parProduit = historiques.stream()
                .collect(Collectors.groupingBy(h -> h.getProduit().getId()));

        List<ProduitVariationDTO> variations = new ArrayList<>();

        for (Map.Entry<Long, List<HistoriqueStock>> entry : parProduit.entrySet()) {
            List<HistoriqueStock> histProduit = entry.getValue();
            if (histProduit.size() >= 2) {
                histProduit.sort(Comparator.comparing(HistoriqueStock::getDateCapture));
                
                HistoriqueStock premier = histProduit.get(0);
                HistoriqueStock dernier = histProduit.get(histProduit.size() - 1);

                ProduitVariationDTO variation = new ProduitVariationDTO(
                        premier.getProduit().getId(),
                        premier.getProduit().getMarque(),
                        premier.getProduit().getArticle(),
                        premier.getQuantite(),
                        dernier.getQuantite()
                );

                variations.add(variation);
            }
        }

        // Trier par variation absolue décroissante
        variations.sort((a, b) -> Math.abs(b.getVariation()) - Math.abs(a.getVariation()));

        return variations.stream().limit(10).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<HistoriqueStockDTO> getHistoriqueSemaine(Long magasinId) {
        LocalDateTime dateDebut = LocalDateTime.now().minusDays(7);
        return historiqueStockRepository
                .findHistoriqueSemaine(magasinId, dateDebut)
                .stream()
                .map(HistoriqueStockDTO::new)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<HistoriqueStockDTO> getHistoriqueVisite(Long visitId) {
        return historiqueStockRepository
                .findByVisitId(visitId)
                .stream()
                .map(HistoriqueStockDTO::new)
                .collect(Collectors.toList());
    }
}


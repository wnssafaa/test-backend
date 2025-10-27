package com.example.Richbondbakend.service;

import com.example.Richbondbakend.dto.ProduitStockInfoDTO;
import com.example.Richbondbakend.dto.StockMagasinDTO;
import com.example.Richbondbakend.dto.StockStatistiquesDTO;
import com.example.Richbondbakend.entity.Magasin;
import com.example.Richbondbakend.entity.Produit;
import com.example.Richbondbakend.entity.StockMagasin;
import com.example.Richbondbakend.entity.StatutStock;
import com.example.Richbondbakend.repository.MagasinRepository;
import com.example.Richbondbakend.repository.ProduitRespository;
import com.example.Richbondbakend.repository.StockMagasinRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class StockServiceImpl implements StockService {

    @Autowired
    private StockMagasinRepository stockMagasinRepository;

    @Autowired
    private ProduitRespository produitRepository;

    @Autowired
    private MagasinRepository magasinRepository;

    @Override
    @Transactional(readOnly = true)
    public StockMagasinDTO getStockByProduitAndMagasin(Long produitId, Long magasinId) {
        Optional<StockMagasin> stock = stockMagasinRepository.findByProduitIdAndMagasinId(produitId, magasinId);
        return stock.map(StockMagasinDTO::new).orElse(null);
    }

    @Override
    @Transactional(readOnly = true)
    public List<StockMagasinDTO> getStocksByMagasin(Long magasinId) {
        return stockMagasinRepository.findByMagasinId(magasinId).stream()
                .map(StockMagasinDTO::new)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<StockMagasinDTO> getStocksByProduit(Long produitId) {
        return stockMagasinRepository.findByProduitId(produitId).stream()
                .map(StockMagasinDTO::new)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public StockStatistiquesDTO getStatistiquesByMagasin(Long magasinId) {
        Magasin magasin = magasinRepository.findById(magasinId)
                .orElseThrow(() -> new RuntimeException("Magasin non trouvé"));

        List<StockMagasin> stocks = stockMagasinRepository.findByMagasinId(magasinId);
        
        Long total = (long) stocks.size();
        Long disponibles = stocks.stream()
                .filter(s -> s.getStatut() == StatutStock.DISPONIBLE)
                .count();
        Long stocksBas = stocks.stream()
                .filter(s -> s.getStatut() == StatutStock.STOCK_BAS)
                .count();
        Long ruptures = stocks.stream()
                .filter(s -> s.getStatut() == StatutStock.RUPTURE)
                .count();
        Long promotions = stocks.stream()
                .filter(s -> s.getPrixPromotionnel() != null)
                .count();
        
        // Calculer le stock total (somme de toutes les quantités)
        Integer stockTotal = stocks.stream()
                .mapToInt(s -> s.getQuantite() != null ? s.getQuantite() : 0)
                .sum();

        return new StockStatistiquesDTO(
                magasinId, 
                magasin.getNom(), 
                total, 
                disponibles, 
                stocksBas, 
                ruptures, 
                promotions,
                stockTotal
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<StockMagasinDTO> getStocksEnRupture() {
        return stockMagasinRepository.findRuptures().stream()
                .map(StockMagasinDTO::new)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<StockMagasinDTO> getStocksBas() {
        return stockMagasinRepository.findStocksBas().stream()
                .map(StockMagasinDTO::new)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<StockMagasinDTO> getStocksEnRuptureByMagasin(Long magasinId) {
        return stockMagasinRepository.findByMagasinIdAndStatut(magasinId, StatutStock.RUPTURE).stream()
                .map(StockMagasinDTO::new)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<StockMagasinDTO> getStocksBasByMagasin(Long magasinId) {
        return stockMagasinRepository.findByMagasinIdAndStatut(magasinId, StatutStock.STOCK_BAS).stream()
                .map(StockMagasinDTO::new)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<StockMagasinDTO> getProduitsEnPromotion() {
        return stockMagasinRepository.findProduitsEnPromotion().stream()
                .map(StockMagasinDTO::new)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<StockMagasinDTO> getProduitsEnPromotionByMagasin(Long magasinId) {
        return stockMagasinRepository.findProduitsEnPromotionByMagasin(magasinId).stream()
                .map(StockMagasinDTO::new)
                .collect(Collectors.toList());
    }

    @Override
    public StockMagasin mettreAJourStockDepuisVisite(Long produitId, Long magasinId, 
                                                      Integer quantite, Integer facing, 
                                                      Double prixPromotionnel, Double prixNouveaute, 
                                                      Long visiteId) {
        // Chercher si le stock existe déjà
        Optional<StockMagasin> existingStock = stockMagasinRepository.findByProduitIdAndMagasinId(produitId, magasinId);

        StockMagasin stock;
        if (existingStock.isPresent()) {
            // Mettre à jour le stock existant
            stock = existingStock.get();
            stock.mettreAJourDepuisVisite(quantite, facing, prixPromotionnel, prixNouveaute, visiteId);
        } else {
            // Créer un nouveau stock
            Produit produit = produitRepository.findById(produitId)
                    .orElseThrow(() -> new RuntimeException("Produit non trouvé"));
            Magasin magasin = magasinRepository.findById(magasinId)
                    .orElseThrow(() -> new RuntimeException("Magasin non trouvé"));

            stock = new StockMagasin(produit, magasin, quantite);
            stock.setFacing(facing);
            stock.setPrixPromotionnel(prixPromotionnel);
            stock.setPrixNouveaute(prixNouveaute);
            stock.setDerniereVisiteId(visiteId);
        }

        return stockMagasinRepository.save(stock);
    }

    @Override
    @Transactional(readOnly = true)
    public List<StockMagasinDTO> getStocksMisAJourApres(LocalDateTime date) {
        return stockMagasinRepository.findByDerniereMiseAJourAfter(date).stream()
                .map(StockMagasinDTO::new)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<StockMagasinDTO> getAllStocks() {
        return stockMagasinRepository.findAll().stream()
                .map(StockMagasinDTO::new)
                .collect(Collectors.toList());
    }

    @Override
    public void deleteStock(Long stockId) {
        stockMagasinRepository.deleteById(stockId);
    }

    @Override
    @Transactional(readOnly = true)
    public Integer calculerStockTotalMagasin(Long magasinId) {
        return stockMagasinRepository.calculerStockTotalMagasin(magasinId);
    }

    @Override
    @Transactional(readOnly = true)
    public Integer calculerStockTotalGlobal() {
        return stockMagasinRepository.calculerStockTotalGlobal();
    }

    @Override
    @Transactional(readOnly = true)
    public ProduitStockInfoDTO getInfoStockProduit(Long produitId) {
        Produit produit = produitRepository.findById(produitId)
                .orElseThrow(() -> new RuntimeException("Produit non trouvé"));

        Integer stockTotalGlobal = stockMagasinRepository.calculerStockTotalProduit(produitId);
        Integer nombreMagasinsAvecStock = stockMagasinRepository.compterMagasinsAvecStockProduit(produitId);
        Integer nombreMagasinsEnRupture = stockMagasinRepository.compterMagasinsEnRuptureProduit(produitId);

        return new ProduitStockInfoDTO(
                produit.getId(),
                produit.getMarque(),
                produit.getReference(),
                produit.getArticle(),
                stockTotalGlobal,
                nombreMagasinsAvecStock,
                nombreMagasinsEnRupture
        );
    }

    @Override
    @Transactional(readOnly = true)
    public Integer calculerStockTotalProduit(Long produitId) {
        return stockMagasinRepository.calculerStockTotalProduit(produitId);
    }

    @Override
    @Transactional(readOnly = true)
    public Integer compterMagasinsAvecStockProduit(Long produitId) {
        return stockMagasinRepository.compterMagasinsAvecStockProduit(produitId);
    }
}


package com.example.Richbondbakend.controlleur;

import com.example.Richbondbakend.dto.ProduitDTO;
import com.example.Richbondbakend.entity.Produit;
import com.example.Richbondbakend.service.ProduitService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/produits")

public class ProduitController {

    @Autowired
    private ProduitService produitService;

    @PostMapping("/add")
    public Produit createProduit(@RequestBody Produit produit) {
        return produitService.createProduit(produit);
    }

    @GetMapping("/all")
    public List<ProduitDTO> getAllProduits() {
        return produitService.getAllProduitsWithImages();
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProduitDTO> getProduitById(@PathVariable Long id) {
        return produitService.getProduitByIdWithImages(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public Produit updateProduit(@PathVariable Long id, @RequestBody Produit produit) {
        return produitService.updateProduit(id, produit);
    }

    @DeleteMapping("/{id}")
    public void deleteProduit(@PathVariable Long id) {
        produitService.deleteProduit(id);
    }

    @GetMapping("/marque/{marque}")
    public List<ProduitDTO> getProduitsByMarque(@PathVariable String marque) {
        return produitService.getProduitsByMarqueWithImages(marque);
    }
}

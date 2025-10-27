package com.example.Richbondbakend.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "releve_prix")
public class RelevePrix {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne
    @JoinColumn(name = "merchandiser_id", nullable = false)
    @JsonIgnoreProperties({"planifications", "notifications"})
    private Merchendiseur merchandiser;
    
    @ManyToOne
    @JoinColumn(name = "planification_id", nullable = false)
    @JsonIgnoreProperties({"notifications"})
    private Planification planification;
    
    @Column(name = "marque_nom", nullable = false)
    private String marqueNom;
    
    @Column(name = "prix", nullable = false, precision = 10, scale = 2)
    private BigDecimal prix;
    
    @Column(name = "categorie", length = 100)
    private String categorie;
    
    @Column(name = "remarque", columnDefinition = "TEXT")
    private String remarque;
    
    @Column(name = "date_creation")
    private LocalDateTime dateCreation = LocalDateTime.now();
    
    @OneToMany(mappedBy = "relevePrix", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @JsonIgnoreProperties("relevePrix")
    private List<RelevePrixImageFile> imageFiles = new ArrayList<>();
    
    // Constructeurs
    public RelevePrix() {}
    
    public RelevePrix(Merchendiseur merchandiser, Planification planification, String marqueNom, BigDecimal prix) {
        this.merchandiser = merchandiser;
        this.planification = planification;
        this.marqueNom = marqueNom;
        this.prix = prix;
    }
    
    public RelevePrix(Merchendiseur merchandiser, Planification planification, String marqueNom, BigDecimal prix, String categorie, String remarque) {
        this.merchandiser = merchandiser;
        this.planification = planification;
        this.marqueNom = marqueNom;
        this.prix = prix;
        this.categorie = categorie;
        this.remarque = remarque;
    }
    
    // Getters et Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public Merchendiseur getMerchandiser() {
        return merchandiser;
    }
    
    public void setMerchandiser(Merchendiseur merchandiser) {
        this.merchandiser = merchandiser;
    }
    
    public Planification getPlanification() {
        return planification;
    }
    
    public void setPlanification(Planification planification) {
        this.planification = planification;
    }
    
    public String getMarqueNom() {
        return marqueNom;
    }
    
    public void setMarqueNom(String marqueNom) {
        this.marqueNom = marqueNom;
    }
    
    public BigDecimal getPrix() {
        return prix;
    }
    
    public void setPrix(BigDecimal prix) {
        this.prix = prix;
    }
    
    public String getCategorie() {
        return categorie;
    }
    
    public void setCategorie(String categorie) {
        this.categorie = categorie;
    }
    
    public String getRemarque() {
        return remarque;
    }
    
    public void setRemarque(String remarque) {
        this.remarque = remarque;
    }
    
    public LocalDateTime getDateCreation() {
        return dateCreation;
    }
    
    public void setDateCreation(LocalDateTime dateCreation) {
        this.dateCreation = dateCreation;
    }
    
    public List<RelevePrixImageFile> getImageFiles() {
        return imageFiles;
    }
    
    public void setImageFiles(List<RelevePrixImageFile> imageFiles) {
        this.imageFiles = imageFiles;
    }
    
    // Méthodes utilitaires
    public void addImageFile(RelevePrixImageFile imageFile) {
        if (imageFiles == null) {
            imageFiles = new ArrayList<>();
        }
        imageFiles.add(imageFile);
        imageFile.setRelevePrix(this);
    }
    
    public void removeImageFile(RelevePrixImageFile imageFile) {
        if (imageFiles != null) {
            imageFiles.remove(imageFile);
            imageFile.setRelevePrix(null);
        }
    }
}

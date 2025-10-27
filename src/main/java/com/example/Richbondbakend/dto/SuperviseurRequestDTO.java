package com.example.Richbondbakend.dto;

import com.example.Richbondbakend.entity.Region;
import com.example.Richbondbakend.entity.superviseur;
import com.example.Richbondbakend.entity.Merchendiseur;
import com.example.Richbondbakend.entity.Role;
import com.example.Richbondbakend.entity.UserImage;

import java.time.LocalDate;
import java.util.List;
import java.util.ArrayList;

public class SuperviseurRequestDTO {
    private Long id;
    private String status;
    private String email;
    private String username;
    private String password;
    private Role role;
    private String imagePath;
    private UserImage image;
    private LocalDate dateDebutIntegration;
    private LocalDate dateSortie;
    private String nom;
    private String prenom;
    private String ville;
    private String telephone;
    private Region region;
    private List<Merchendiseur> merchendiseurs = new ArrayList<>();
    private List<Long> merchendiseurIds = new ArrayList<>();
    private String imageUrl;
    private String thumbnailUrl;

    public SuperviseurRequestDTO(String nom, String prenom, String status, LocalDate dateDebutIntegration, LocalDate dateSortie, String imagePath, Long id, String email, String telephone, List<Long> merchendiseurIds) {
        this.nom = nom;
        this.prenom = prenom;
        this.status = status;
        this.dateDebutIntegration = dateDebutIntegration;
        this.dateSortie = dateSortie;
        this.imagePath = imagePath;
        this.id = id;
        this.email = email;
        this.telephone = telephone;
        this.merchendiseurIds = merchendiseurIds;
    }

    public String getImagePath() {
        return imagePath;
    }

    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDate getDateDebutIntegration() {
        return dateDebutIntegration;
    }
    public SuperviseurRequestDTO(superviseur superviseur) {
        this.id = superviseur.getId();
        this.status = superviseur.getStatus();
        this.email = superviseur.getEmail();
        this.username = superviseur.getUsername();
        this.password = superviseur.getPassword();
        this.role = superviseur.getRole();
        this.nom = superviseur.getNom();
        this.prenom = superviseur.getPrenom();
        this.ville = superviseur.getVille();
        this.telephone = superviseur.getTelephone();
        this.region = superviseur.getRegion();
        this.dateDebutIntegration = superviseur.getDateDebutIntegration();
        this.dateSortie = superviseur.getDateSortie();
        this.merchendiseurs = superviseur.getMerchendiseurs();
        this.merchendiseurIds = superviseur.getMerchendiseurIds();
        this.image = superviseur.getImage();
        
        // Gestion des images - Ancien système (imagePath) pour compatibilité
        this.imagePath = superviseur.getImagePath();
        
        // Si pas d'imagePath mais qu'il y a une image par URL, utiliser l'URL
        if (this.imagePath == null && superviseur.getImage() != null) {
            this.imagePath = superviseur.getImageUrl();
        }
        
        // URLs d'images
        this.imageUrl = superviseur.getImageUrl();
        this.thumbnailUrl = superviseur.getThumbnailUrl();
    }

    public SuperviseurRequestDTO(String nom, String prenom, String status, LocalDate dateDebutIntegration, LocalDate dateSortie, String email, String telephone, List<Long> merchendiseurIds) {
        this.nom = nom;
        this.prenom = prenom;
        this.status = status;
        this.dateDebutIntegration = dateDebutIntegration;
        this.dateSortie = dateSortie;
        this.email = email;
        this.telephone = telephone;
        this.merchendiseurIds = merchendiseurIds;
    }

    public void setDateDebutIntegration(LocalDate dateDebutIntegration) {
        this.dateDebutIntegration = dateDebutIntegration;
    }

    public LocalDate getDateSortie() {
        return dateSortie;
    }

    public void setDateSortie(LocalDate dateSortie) {
        this.dateSortie = dateSortie;
    }

//    public SuperviseurRequestDTO(superviseur superviseur) {
//    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getTelephone() {
        return telephone;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }

    // Getters et setters pour les nouveaux champs
    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public UserImage getImage() {
        return image;
    }

    public void setImage(UserImage image) {
        this.image = image;
    }

    public String getVille() {
        return ville;
    }

    public void setVille(String ville) {
        this.ville = ville;
    }

    public Region getRegion() {
        return region;
    }

    public void setRegion(Region region) {
        this.region = region;
    }

    public List<Merchendiseur> getMerchendiseurs() {
        return merchendiseurs;
    }

    public void setMerchendiseurs(List<Merchendiseur> merchendiseurs) {
        this.merchendiseurs = merchendiseurs;
    }

    public List<Long> getMerchendiseurIds() {
        return merchendiseurIds;
    }

    public void setMerchendiseurIds(List<Long> merchendiseurIds) {
        this.merchendiseurIds = merchendiseurIds;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public String getThumbnailUrl() {
        return thumbnailUrl;
    }

    public void setThumbnailUrl(String thumbnailUrl) {
        this.thumbnailUrl = thumbnailUrl;
    }
}

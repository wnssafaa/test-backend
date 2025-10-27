package com.example.Richbondbakend.dto;

import com.example.Richbondbakend.entity.InviteStatus;
import com.example.Richbondbakend.entity.Merchendiseur;
import com.example.Richbondbakend.entity.Role;

import java.time.LocalDate;
import java.util.List;

public class MerchendiseurDTO {
    private Long id;
    private String nom;
    private String prenom;
    private String region;
    private String ville;
    private String marqueCouverte;
    private String localisation;
    private String status;
    private String type;
    private String email;
    private String telephone;
    private List<String> marques;
    private List<String> enseignes;
    private Long superviseurId;
    private String superviseurNom;
    private String superviseurPrenom;
    private List<Long> magasinIds;
    private LocalDate dateDebutIntegration;
    private String imagePath;
    
    // Nouveaux champs pour la gestion des invitations
    private InviteStatus inviteStatus;
    private LocalDate dateInvitation;

    private Role role;
    private LocalDate dateSortie;

    // Constructeur par défaut (nécessaire pour la désérialisation)
    public MerchendiseurDTO() {}
    
    // Getters et Setters standards
    
    public String getImagePath() {
        return imagePath;
    }

    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }
    
    public LocalDate getDateDebutIntegration() {
        return dateDebutIntegration;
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
    
    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    // Getters et Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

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

    public String getRegion() {
        return region;
    }

    public void setRegion(String region) {
        this.region = region;
    }

    public String getVille() {
        return ville;
    }

    public void setVille(String ville) {
        this.ville = ville;
    }

    public String getMarqueCouverte() {
        return marqueCouverte;
    }

    public void setMarqueCouverte(String marqueCouverte) {
        this.marqueCouverte = marqueCouverte;
    }

    public String getLocalisation() {
        return localisation;
    }

    public void setLocalisation(String localisation) {
        this.localisation = localisation;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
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

    public List<String> getMarques() {
        return marques;
    }

    public void setMarques(List<String> marques) {
        this.marques = marques;
    }

    public List<String> getEnseignes() {
        return enseignes;
    }

    public void setEnseignes(List<String> enseignes) {
        this.enseignes = enseignes;
    }

    public Long getSuperviseurId() {
        return superviseurId;
    }

    public void setSuperviseurId(Long superviseurId) {
        this.superviseurId = superviseurId;
    }

    public String getSuperviseurNom() {
        return superviseurNom;
    }

    public void setSuperviseurNom(String superviseurNom) {
        this.superviseurNom = superviseurNom;
    }

    public String getSuperviseurPrenom() {
        return superviseurPrenom;
    }

    public void setSuperviseurPrenom(String superviseurPrenom) {
        this.superviseurPrenom = superviseurPrenom;
    }

    public List<Long> getMagasinIds() {
        return magasinIds;
    }

    public void setMagasinIds(List<Long> magasinIds) {
        this.magasinIds = magasinIds;
    }
    
    // Constructeur principal qui prend l'entité Merchendiseur
    public MerchendiseurDTO(Merchendiseur m) {
        this.id = m.getId();
        this.nom = m.getNom();
        this.prenom = m.getPrenom();
        this.region = m.getRegion();
        this.ville = m.getVille();
        this.marqueCouverte = m.getMarqueCouverte();
        this.localisation = m.getLocalisation();
        this.status = m.getStatus();
        this.type = m.getType();
        this.role = m.getRole(); // ⚡ Ajouté ici
        this.email = m.getEmail();
        this.telephone = m.getTelephone();
        this.marques = m.getMarques();
        this.enseignes = m.getEnseignes();
        
        // Gestion des images - Ancien système (imagePath) pour compatibilité
        this.imagePath = m.getImagePath();
        
        // Si pas d'imagePath mais qu'il y a une image par URL, utiliser l'URL
        if (this.imagePath == null && m.getImage() != null) {
            this.imagePath = m.getImageUrl();
        }
        
        this.superviseurId = m.getSuperviseur() != null ? m.getSuperviseur().getId() : null;
        if (m.getSuperviseur() != null) {
            this.superviseurNom = m.getSuperviseur().getNom();
            this.superviseurPrenom = m.getSuperviseur().getPrenom();
//            this.superviseurRole = m.getSuperviseur().getRole(); // pour le rôle du superviseur si besoin
        }
        this.magasinIds = m.getMagasinIds();
        this.dateDebutIntegration = m.getDateDebutIntegration();
        this.dateSortie = m.getDateSortie();
        
        // Nouveaux champs invitation
        this.inviteStatus = m.getInviteStatus();
        this.dateInvitation = m.getDateInvitation();
    }

    // Getters et Setters pour les nouveaux champs
    
    public InviteStatus getInviteStatus() {
        return inviteStatus;
    }

    public void setInviteStatus(InviteStatus inviteStatus) {
        this.inviteStatus = inviteStatus;
    }

    public LocalDate getDateInvitation() {
        return dateInvitation;
    }

    public void setDateInvitation(LocalDate dateInvitation) {
        this.dateInvitation = dateInvitation;
    }

}
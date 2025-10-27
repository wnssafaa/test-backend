package com.example.Richbondbakend.service;

import com.example.Richbondbakend.dto.MerchendiseurDTO;
import com.example.Richbondbakend.dto.PlanificationDTO;
import com.example.Richbondbakend.entity.Merchendiseur;
import com.example.Richbondbakend.entity.Planification;
import com.example.Richbondbakend.entity.Region;
import com.example.Richbondbakend.entity.superviseur;

import java.util.List;
import java.util.Optional;

public interface SuperviseurService {
    // Création avec gestion des IDs de merchandisers
    superviseur saveSuperviseur(superviseur superviseur);
    List<MerchendiseurDTO> getMerchandiseursDTO(Long superviseurId);
    // Lecture
    Optional<superviseur> getSuperviseurById(Long id);
    List<superviseur> getAllSuperviseurs();

    // Suppression
    void deleteSuperviseurById(Long id);

    // Mise à jour
    superviseur updateSuperviseur(Long id, superviseur superviseurDetails);

    // Recherche
    List<superviseur> findByNom(String nom);
    List<superviseur> findByRegion(Region region);
    Optional<superviseur> findByEmail(String email);

    // Gestion des merchandisers
    List<Merchendiseur> getMerchandiseurs(Long superviseurId);
    superviseur updateStatus(Long id, String status);
    List<Long> getMagasinsBySuperviseurId(Long superviseurId);
    // Méthodes améliorées pour la gestion des relations
    superviseur assignMerchandiseurs(Long superviseurId, List<Long> merchandiseurIds);
    superviseur addMerchendiseurToSuperviseur(Long superviseurId, Merchendiseur merchendiseur);
    superviseur removeMerchendiseurFromSuperviseur(Long superviseurId, Long merchendiseurId);
    List<Planification> getPlanificationsBySuperviseurId(Long superviseurId);
    
    // Mot de passe oublié pour superviseur
    void forgotPassword(String email);
}
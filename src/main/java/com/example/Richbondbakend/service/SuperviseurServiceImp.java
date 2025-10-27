package com.example.Richbondbakend.service;

import com.example.Richbondbakend.dto.MerchendiseurDTO;
import com.example.Richbondbakend.dto.PlanificationDTO;
import com.example.Richbondbakend.entity.*;
import com.example.Richbondbakend.repository.SuperviseurRepository;
import com.example.Richbondbakend.repository.MerchendiseurRepository;
import com.example.Richbondbakend.repository.PasswordResetTokenRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
public class SuperviseurServiceImp implements SuperviseurService {

    private final SuperviseurRepository superviseurRepository;
    private final MerchendiseurRepository merchendiseurRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private PasswordResetTokenRepository tokenRepository;
    @Autowired
    private EmailService emailService;
    
    @Autowired
    public SuperviseurServiceImp(SuperviseurRepository superviseurRepository,
                                 MerchendiseurRepository merchendiseurRepository) {
        this.superviseurRepository = superviseurRepository;
        this.merchendiseurRepository = merchendiseurRepository;
    }
    @Override
    public List<MerchendiseurDTO> getMerchandiseursDTO(Long superviseurId) {
        return superviseurRepository.findById(superviseurId)
                .map(superviseur -> superviseur.getMerchendiseurs()
                        .stream()
                        .map(MerchendiseurDTO::new)
                        .collect(Collectors.toList()))
                .orElse(List.of());
    }
    @Override
    public superviseur saveSuperviseur(superviseur superviseur) {
        // 1. Corriger les typos et uniformiser les noms
        superviseur.setRole(Role.SUPERVISEUR);

        // 2. Gestion plus robuste du mot de passe
        if (superviseur.getPassword() == null || superviseur.getPassword().isEmpty()) {
            throw new IllegalArgumentException("Le mot de passe ne peut pas être vide");
        }
        superviseur.setPassword(passwordEncoder.encode(superviseur.getPassword()));

        // 3. Gestion des merchandisers avec vérification
        if (superviseur.getMerchendiseurs() != null && !superviseur.getMerchendiseurs().isEmpty()) {
            List<Merchendiseur> managedMerchandisers = superviseur.getMerchendiseurs().stream()
                    .map(m -> {
                        Merchendiseur existing = merchendiseurRepository.findById(m.getId())
                                .orElseThrow(() -> new RuntimeException("Merchendiseur non trouvé avec id " + m.getId()));
                        // Vérifier que le merchandiser n'est pas déjà assigné à un autre superviseur
                        if (existing.getSuperviseur() != null && !existing.getSuperviseur().getId().equals(superviseur.getId())) {
                            throw new IllegalStateException("Le merchandiser est déjà assigné à un autre superviseur");
                        }
                        return existing;
                    })
                    .peek(m -> m.setSuperviseur(superviseur))
                    .toList();
            superviseur.setMerchendiseurs(managedMerchandisers);
        }

        return superviseurRepository.save(superviseur);
    }
    @Override
    public Optional<superviseur> getSuperviseurById(Long id) {
        return superviseurRepository.findById(id);
    }

    @Override
    public List<superviseur> getAllSuperviseurs() {
        return superviseurRepository.findAllWithImages();
    }

    @Override
    public void deleteSuperviseurById(Long id) {
        superviseurRepository.findById(id).ifPresent(superviseur -> {
            superviseur.getMerchendiseurs().forEach(m -> m.setSuperviseur(null));
            superviseurRepository.delete(superviseur);
        });
    }


    @Override
    @Transactional
    public superviseur updateSuperviseur(Long id, superviseur superviseurDetails) {
        return superviseurRepository.findById(id).map(superviseur -> {
            // 1. Mettre à jour les champs simples
            superviseur.setNom(superviseurDetails.getNom());
            superviseur.setPrenom(superviseurDetails.getPrenom());
            superviseur.setVille(superviseurDetails.getVille());
            superviseur.setStatus(superviseurDetails.getStatus());
            superviseur.setEmail(superviseurDetails.getEmail());
            superviseur.setRegion(superviseurDetails.getRegion());
            superviseur.setTelephone(superviseurDetails.getTelephone());
            superviseur.setDateDebutIntegration(superviseurDetails.getDateDebutIntegration());
            superviseur.setDateSortie(superviseurDetails.getDateSortie());

            if (superviseurDetails.getImagePath() != null && !superviseurDetails.getImagePath().trim().isEmpty()) {
                superviseur.setImagePath(superviseurDetails.getImagePath());
            }

            // 2. Gestion des merchandisers - MODIFICATION IMPORTANTE
            if (superviseurDetails.getMerchendiseurIds() != null && !superviseurDetails.getMerchendiseurIds().isEmpty()) {
                // Si des IDs sont explicitement fournis, les utiliser
                gérerMerchandisers(superviseur, superviseurDetails.getMerchendiseurIds());
            } else {
                // Si aucun ID n'est fourni, PRÉSERVER les marchandiseurs existants
                // Ne rien faire - les marchandiseurs actuels restent attachés
                System.out.println("Aucun merchandiseurIds fourni - préservation des relations existantes");
            }

            return superviseurRepository.save(superviseur);
        }).orElse(null);
    }
    private void gérerMerchandisers(superviseur superviseur, List<Long> nouveauxIds) {
        // Liste actuelle des IDs
        List<Long> idsActuels = superviseur.getMerchendiseurs().stream()
                .map(Merchendiseur::getId)
                .collect(Collectors.toList());

        // Merchandisers à AJOUTER
        List<Long> idsÀAjouter = nouveauxIds.stream()
                .filter(id -> !idsActuels.contains(id))
                .collect(Collectors.toList());

        // Merchandisers à SUPPRIMER
        List<Long> idsÀSupprimer = idsActuels.stream()
                .filter(id -> !nouveauxIds.contains(id))
                .collect(Collectors.toList());

        // SUPPRIMER les merchandisers
        Iterator<Merchendiseur> iterator = superviseur.getMerchendiseurs().iterator();
        while (iterator.hasNext()) {
            Merchendiseur merch = iterator.next();
            if (idsÀSupprimer.contains(merch.getId())) {
                merch.setSuperviseur(null); // Détacher le merchandiser
                iterator.remove(); // Supprimer de la collection
            }
        }

        // AJOUTER les nouveaux merchandisers
        for (Long id : idsÀAjouter) {
            Merchendiseur merch = merchendiseurRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Merchandiser non trouvé: " + id));

            // Si le merchandiser est déjà assigné à un autre superviseur, le détacher d'abord
            if (merch.getSuperviseur() != null && !merch.getSuperviseur().getId().equals(superviseur.getId())) {
                // Détacher de l'ancien superviseur
                superviseur ancienSuperviseur = merch.getSuperviseur();
                ancienSuperviseur.getMerchendiseurs().remove(merch);
                superviseurRepository.save(ancienSuperviseur); // Sauvegarder l'ancien superviseur
            }

            merch.setSuperviseur(superviseur);
            superviseur.getMerchendiseurs().add(merch);
        }
    }
    @Override
    public List<superviseur> findByNom(String nom) {
        return superviseurRepository.findByNom(nom);
    }

    @Override
    public List<superviseur> findByRegion(Region region) {
        return superviseurRepository.findByRegion(region);
    }

    @Override
    public Optional<superviseur> findByEmail(String email) {
        return superviseurRepository.findByEmail(email);
    }

    @Override
    public List<Merchendiseur> getMerchandiseurs(Long superviseurId) {
        return superviseurRepository.findById(superviseurId)
                .map(superviseur::getMerchendiseurs)
                .orElse(List.of());
    }

    @Override
    public superviseur updateStatus(Long id, String status) {
        return superviseurRepository.findById(id)
                .map(superviseur -> {
                    superviseur.setStatus(status);
                    return superviseurRepository.save(superviseur);
                })
                .orElse(null);
    }

    @Override
    public superviseur assignMerchandiseurs(Long superviseurId, List<Long> merchandiseurIds) {
        return superviseurRepository.findById(superviseurId)
                .map(superviseur -> {
                    // Détacher tous les merchandisers précédents
                    superviseur.getMerchendiseurs().forEach(m -> m.setSuperviseur(null));

                    // Assigner les nouveaux
                    List<Merchendiseur> newMerchList = merchandiseurIds.stream()
                            .map(id -> merchendiseurRepository.findById(id)
                                    .orElseThrow(() -> new RuntimeException("Merchendiseur non trouvé avec id " + id)))
                            .peek(m -> m.setSuperviseur(superviseur))
                            .collect(Collectors.toList());

                    superviseur.setMerchendiseurs(newMerchList);

                    return superviseurRepository.save(superviseur);
                })
                .orElse(null);
    }

    @Override
    public superviseur addMerchendiseurToSuperviseur(Long superviseurId, Merchendiseur merchendiseur) {
        return superviseurRepository.findById(superviseurId)
                .map(superviseur -> {
                    merchendiseur.setSuperviseur(superviseur);
                    Merchendiseur savedMerch = merchendiseurRepository.save(merchendiseur);
                    superviseur.getMerchendiseurs().add(savedMerch);
                    return superviseurRepository.save(superviseur);
                })
                .orElse(null);
    }

    @Override
    public superviseur removeMerchendiseurFromSuperviseur(Long superviseurId, Long merchendiseurId) {
        return superviseurRepository.findById(superviseurId)
                .map(superviseur -> {
                    merchendiseurRepository.findById(merchendiseurId).ifPresent(merchendiseur -> {
                        superviseur.getMerchendiseurs().remove(merchendiseur);
                        merchendiseur.setSuperviseur(null);
                        merchendiseurRepository.save(merchendiseur);
                    });
                    return superviseurRepository.save(superviseur);
                })
                .orElse(null);
    }
    @Override
    public List<Long> getMagasinsBySuperviseurId(Long superviseurId) {
        return superviseurRepository.findById(superviseurId)
                .map(superviseur -> superviseur.getMerchendiseurs().stream()
                        .flatMap(m -> m.getMagasinIds().stream())
                        .distinct()
                        .collect(Collectors.toList()))
                .orElse(List.of());
    }
    @Override
    public List<Planification> getPlanificationsBySuperviseurId(Long superviseurId) {
        return superviseurRepository.findById(superviseurId)
                .map(superviseur -> superviseur.getMerchendiseurs().stream()
                        .flatMap(m -> m.getPlanifications().stream())
                        .collect(Collectors.toList()))
                .orElse(List.of());
    }

    @Override
    @Transactional
    public void forgotPassword(String email) {
        String normalizedEmail = email.toLowerCase().trim();

        superviseurRepository.findByEmail(normalizedEmail).ifPresent(superviseur -> {
            try {
                // 1. Supprimer les anciens tokens avec SQL natif pour éviter les problèmes de cache
                tokenRepository.deleteByUserIdNative(superviseur.getId());
                System.out.println("Anciens tokens supprimés pour l'utilisateur: " + superviseur.getEmail());

                // 2. Créer un nouveau token
                String token = UUID.randomUUID().toString();
                PasswordResetToken resetToken = new PasswordResetToken(
                        token, superviseur, LocalDateTime.now().plusHours(24));
                tokenRepository.save(resetToken);

                // 3. Envoyer l'email avec logging détaillé
                System.out.println("=== DÉBUT ENVOI EMAIL SUPERVISEUR ===");
                System.out.println("Destinataire: " + superviseur.getEmail());
                System.out.println("Nom: " + superviseur.getNom() + " " + superviseur.getPrenom());
                System.out.println("Token généré: " + token);

                emailService.sendSuperviseurPasswordResetEmail(
                    superviseur.getEmail(), 
                    token, 
                    superviseur.getNom(), 
                    superviseur.getPrenom()
                );
                System.out.println("=== EMAIL SUPERVISEUR ENVOYÉ AVEC SUCCÈS ===");
            } catch (Exception e) {
                System.err.println("ÉCHEC ENVOI EMAIL SUPERVISEUR: " + e.getMessage());
                e.printStackTrace();
                throw new RuntimeException("Erreur d'envoi d'email pour superviseur: " + e.getMessage());
            }
        });
    }
}

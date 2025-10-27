package com.example.Richbondbakend.service;

import com.example.Richbondbakend.entity.*;
import com.example.Richbondbakend.repository.MagasinRepository;
import com.example.Richbondbakend.repository.MerchendiseurRepository;
import com.example.Richbondbakend.repository.SuperviseurRepository;
import com.example.Richbondbakend.repository.planifRepository;
import com.example.Richbondbakend.repository.PasswordResetTokenRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class MerchendiseurServiceImp implements MerchendiseurService {

    @Autowired
    private MerchendiseurRepository merchendiseurRepository;

    @Autowired
    private SuperviseurRepository superviseurRepository;
    @Autowired
    private planifRepository planifRepository;
    @Autowired
    private PasswordResetTokenRepository tokenRepository;
    @Autowired
    private EmailService emailService;

    @Autowired
    private PasswordEncoder passwordEncoder; // Injection de l'encodeur

    @Override
    public Merchendiseur saveMerchendiseur(Merchendiseur merchendiseur) {
        // Hasher le mot de passe avant de sauvegarder
        if (merchendiseur.getRole() == null) {
            // Déterminer le rôle en fonction du type de merchendiseur
            if (merchendiseur.getType() != null) {
                if (merchendiseur.getType().equalsIgnoreCase("mono")) {
                    merchendiseur.setRole(Role.MERCHANDISEUR_MONO);
                } else if (merchendiseur.getType().equalsIgnoreCase("multi")) {
                    merchendiseur.setRole(Role.MERCHANDISEUR_MULTI);
                }
            }
        }
        if (merchendiseur.getPassword() != null) {
            merchendiseur.setPassword(passwordEncoder.encode(merchendiseur.getPassword()));
        }

        // Lier le superviseur par ID si besoin
        if (merchendiseur.getSuperviseur() != null && merchendiseur.getSuperviseur().getId() != null) {
            superviseur sup = superviseurRepository.findById(merchendiseur.getSuperviseur().getId()).orElse(null);
            merchendiseur.setSuperviseur(sup);
        }
        return merchendiseurRepository.save(merchendiseur);
    }
    @Override
    public List<Merchendiseur> getAllMerchendiseurs() {
        return merchendiseurRepository.findAllWithImages();
    }

    @Override
    public Optional<Merchendiseur> getMerchendiseurById(Long id) {
        return merchendiseurRepository.findById(id);
    }

    @Override
    public Optional<Merchendiseur> getMerchendiseurByEmail(String email) {
        return merchendiseurRepository.findByEmailIgnoreCase(email.toLowerCase().trim());
    }

    @Override
    public void deleteMerchendiseurById(Long id) {
        Optional<Merchendiseur> optionalMerch = merchendiseurRepository.findById(id);
        if (optionalMerch.isPresent()) {
            Merchendiseur merch = optionalMerch.get();
            // Détacher du superviseur si besoin
            if (merch.getSuperviseur() != null) {
                superviseur sup = merch.getSuperviseur();
                sup.getMerchendiseurs().remove(merch);
                merch.setSuperviseur(null);
                superviseurRepository.save(sup);
            }
            merchendiseurRepository.delete(merch);
        } else {
            throw new RuntimeException("Merchendiseur non trouvé avec l'id : " + id);
        }
    }

    @Override
    public List<Merchendiseur> findByNom(String nom) {
        return merchendiseurRepository.findByNom(nom);
    }

    @Override
    public List<Merchendiseur> findByRegion(String region) {
        return merchendiseurRepository.findByRegion(region);
    }

    @Override
    public List<Merchendiseur> findBySuperviseurId(Long superviseurId) {
        return merchendiseurRepository.findBySuperviseur_Id(superviseurId);
    }

    @Override
    public Merchendiseur updateStatus(Long id, String status) {
        Optional<Merchendiseur> optionalMerch = merchendiseurRepository.findById(id);
        if (optionalMerch.isPresent()) {
            Merchendiseur merch = optionalMerch.get();
            merch.setStatus(status);
            return merchendiseurRepository.save(merch);
        }
        return null;
    }

    @Override
    public List<Merchendiseur> findByType(String type) {
        return merchendiseurRepository.findByType(type);
    }
    @Override
    public Merchendiseur updateMerchendiseur(Long id, Merchendiseur updatedMerchendiseur) {
        Optional<Merchendiseur> existingOpt = merchendiseurRepository.findById(id);

        if (existingOpt.isPresent()) {
            Merchendiseur existing = existingOpt.get();

            // Mettre à jour le rôle si le type change
            if (updatedMerchendiseur.getType() != null &&
                    !updatedMerchendiseur.getType().equals(existing.getType())) {

                if (updatedMerchendiseur.getType().equalsIgnoreCase("mono")) {
                    existing.setRole(Role.MERCHANDISEUR_MONO);
                } else if (updatedMerchendiseur.getType().equalsIgnoreCase("multi")) {
                    existing.setRole(Role.MERCHANDISEUR_MULTI);
                }
            }

            // Mettre à jour les champs de base
            existing.setNom(updatedMerchendiseur.getNom());
            existing.setPrenom(updatedMerchendiseur.getPrenom());
            existing.setRegion(updatedMerchendiseur.getRegion());
            existing.setVille(updatedMerchendiseur.getVille());
            existing.setMarqueCouverte(updatedMerchendiseur.getMarqueCouverte());
            existing.setLocalisation(updatedMerchendiseur.getLocalisation());
            existing.setStatus(updatedMerchendiseur.getStatus());
            existing.setType(updatedMerchendiseur.getType());
            existing.setEmail(updatedMerchendiseur.getEmail());
            existing.setSuperviseur(updatedMerchendiseur.getSuperviseur());
            existing.setMagasinIds(updatedMerchendiseur.getMagasinIds());
            existing.setMarques(updatedMerchendiseur.getMarques());
            existing.setDateDebutIntegration(updatedMerchendiseur.getDateDebutIntegration());
            existing.setDateSortie(updatedMerchendiseur.getDateSortie());
            existing.setEnseignes(updatedMerchendiseur.getEnseignes());
            existing.setTelephone(updatedMerchendiseur.getTelephone());

            // CORRECTION IMPORTANTE : Gestion de l'image
            // Si une nouvelle image est fournie (non null et non vide), la mettre à jour
            if (updatedMerchendiseur.getImagePath() != null && !updatedMerchendiseur.getImagePath().trim().isEmpty()) {
                // Nouvelle image fournie → mettre à jour
                existing.setImagePath(updatedMerchendiseur.getImagePath());
            }
            // Sinon, l'image existante est conservée automatiquement

            return merchendiseurRepository.save(existing);
        } else {
            throw new RuntimeException("Merchendiseur non trouvé avec l'id : " + id);
        }
    }

    @Override
    public List<Planification> getPlanificationsOfMerchendiseur(Long merchendiseurId) {
        if (!merchendiseurRepository.existsById(merchendiseurId)) {
            throw new RuntimeException("Merchendiseur non trouvé avec l'id : " + merchendiseurId);
        }
        return planifRepository.findByMerchandiserId(merchendiseurId);
    }

    @Override
    public List<Planification> getPlanificationsAujourdhuiOfMerchendiseur(Long merchendiseurId) {
        if (!merchendiseurRepository.existsById(merchendiseurId)) {
            throw new RuntimeException("Merchendiseur non trouvé avec l'id : " + merchendiseurId);
        }
        
        LocalDateTime aujourdhui = LocalDateTime.now();
        LocalDateTime startOfDay = aujourdhui.withHour(0).withMinute(0).withSecond(0).withNano(0);
        LocalDateTime endOfDay = aujourdhui.withHour(23).withMinute(59).withSecond(59).withNano(999999999);
        
        return planifRepository.findByMerchandiserIdAndDateVisiteBetween(merchendiseurId, startOfDay, endOfDay);
    }
    @Autowired
    private JavaMailSender emailSender;

//    @Autowired
//    private PasswordEncoder passwordEncoder;

    @Override
    public Merchendiseur updatePassword(Long id, String newPassword) {
        Optional<Merchendiseur> optionalMerch = merchendiseurRepository.findById(id);

        if (optionalMerch.isPresent()) {
            Merchendiseur merch = optionalMerch.get();

            // 🔹 Générer un lien avec token (ici juste un exemple simple)
            String token = java.util.UUID.randomUUID().toString();
            String resetLink = "http://localhost:4200/reset-password?token=" + token;

            // 🔹 Envoi d'email AVANT la mise à jour du mot de passe
            try {
                SimpleMailMessage message = new SimpleMailMessage();
                message.setFrom("richbondsup@gmail.com"); // email de l'admin configuré dans application.properties
                message.setTo(merch.getEmail()); // Email du merchendiseur
                message.setSubject("Richbond - Réinitialisation de mot de passe");
                message.setText("Bonjour " + merch.getNom() + ",\n\n" +
                        "Cliquez sur ce lien pour réinitialiser votre mot de passe : \n" + resetLink +
                        "\n\nSi vous n'avez pas demandé cette modification, ignorez cet email.");

                emailSender.send(message);
            } catch (Exception e) {
                throw new RuntimeException("Erreur lors de l'envoi de l'email : " + e.getMessage());
            }

            // 🔹 Mise à jour du mot de passe
            merch.setPassword(passwordEncoder.encode(newPassword));

            return merchendiseurRepository.save(merch);

        } else {
            throw new RuntimeException("Merchendiseur non trouvé avec l'id : " + id);
        }
    }
    @Override
    public List<Long> getMagasinsAffectesIds(Long merchendiseurId) {
        Merchendiseur merch = merchendiseurRepository.findById(merchendiseurId)
                .orElseThrow(() -> new RuntimeException("Merchendiseur non trouvé avec l'id : " + merchendiseurId));
        return merch.getMagasinIds();
    }
    @Autowired
    private MagasinRepository magasinRepository;

    @Override
    public List<Magasin> getMagasinsAffectes(Long merchendiseurId) {
        Merchendiseur merch = merchendiseurRepository.findById(merchendiseurId)
                .orElseThrow(() -> new RuntimeException("Merchendiseur non trouvé avec l'id : " + merchendiseurId));

        return magasinRepository.findAllById(merch.getMagasinIds());
    }

    @Override
    @Transactional
    public void forgotPassword(String email) {
        String normalizedEmail = email.toLowerCase().trim();

        merchendiseurRepository.findByEmailIgnoreCase(normalizedEmail).ifPresent(merchendiseur -> {
            try {
                // 1. Supprimer les anciens tokens avec SQL natif pour éviter les problèmes de cache
                tokenRepository.deleteByUserIdNative(merchendiseur.getId());
                System.out.println("Anciens tokens supprimés pour le merchandiseur: " + merchendiseur.getEmail());

                // 2. Créer un nouveau token
                String token = UUID.randomUUID().toString();
                PasswordResetToken resetToken = new PasswordResetToken(
                        token, merchendiseur, LocalDateTime.now().plusHours(24));
                tokenRepository.save(resetToken);

                // 3. Envoyer l'email avec logging détaillé
                System.out.println("=== DÉBUT ENVOI EMAIL MERCHANDISEUR ===");
                System.out.println("Destinataire: " + merchendiseur.getEmail());
                System.out.println("Nom: " + merchendiseur.getNom() + " " + merchendiseur.getPrenom());
                System.out.println("Token généré: " + token);

                emailService.sendMerchandiseurPasswordResetEmail(
                    merchendiseur.getEmail(), 
                    token, 
                    merchendiseur.getNom(), 
                    merchendiseur.getPrenom()
                );
                System.out.println("=== EMAIL MERCHANDISEUR ENVOYÉ AVEC SUCCÈS ===");
            } catch (Exception e) {
                System.err.println("ÉCHEC ENVOI EMAIL MERCHANDISEUR: " + e.getMessage());
                e.printStackTrace();
                throw new RuntimeException("Erreur d'envoi d'email pour merchandiseur: " + e.getMessage());
            }
        });
    }
}

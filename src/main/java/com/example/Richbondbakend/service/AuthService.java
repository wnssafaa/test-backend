package com.example.Richbondbakend.service;

import com.example.Richbondbakend.entity.PasswordResetToken;
import com.example.Richbondbakend.entity.user;
import com.example.Richbondbakend.repository.PasswordResetTokenRepository;
import com.example.Richbondbakend.repository.userRepository;
import com.example.Richbondbakend.security.JwtUtil;
import com.example.Richbondbakend.dto.LoginRequest;
import com.example.Richbondbakend.dto.LoginResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class AuthService {

    @Autowired
    private userRepository userRepo;

    @Autowired
    private PasswordResetTokenRepository tokenRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private EmailService emailService;

    @Autowired
    private PasswordValidationService passwordValidationService;
    @Autowired
    private LoginHistoryService loginHistoryService;
    public LoginResponse login(LoginRequest request) {
        System.out.println("Tentative de connexion avec username: " + request.getUsername());

        user user = userRepo.findByUsername(request.getUsername())
                .orElseThrow(() -> {
                    System.out.println("Utilisateur non trouvé: " + request.getUsername());
                    return new RuntimeException("Identifiant incorrect");
                });

        System.out.println("Utilisateur trouvé: " + user.getUsername());
        System.out.println("Rôle: " + user.getRole());
        System.out.println("Mot de passe stocké (hash): " + user.getPassword());
        System.out.println("Mot de passe fourni: " + request.getPassword());
        try {
            String deviceType = loginHistoryService.detectDeviceType(request.getUserAgent());
            String ipAddress = loginHistoryService.extractIpAddress(request.getXForwardedFor(), request.getRemoteAddr());
            loginHistoryService.recordLogin(user, ipAddress, request.getUserAgent(), deviceType);
            System.out.println("✅ Connexion enregistrée dans l'historique pour: " + user.getUsername());
        } catch (Exception e) {
            System.err.println("❌ Erreur lors de l'enregistrement de la connexion: " + e.getMessage());
            // Ne pas faire échouer la connexion si l'historique ne peut pas être enregistré
        }
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            System.out.println("Mot de passe fourni ne correspond pas");
            throw new RuntimeException("Mot de passe incorrect");
        }

        String token = jwtUtil.generateToken(user.getUsername(), user.getRole().name());
        System.out.println("Token généré: " + token);
        return new LoginResponse(token, user.getRole().name());
    }
    public void logout(String username) {
        try {
            user user = userRepo.findByUsername(username).orElse(null);
            if (user != null) {
                loginHistoryService.recordLogout(user);
                System.out.println("✅ Déconnexion enregistrée dans l'historique pour: " + username);
            }
        } catch (Exception e) {
            System.err.println("❌ Erreur lors de l'enregistrement de la déconnexion: " + e.getMessage());
            // Ne pas faire échouer la déconnexion si l'historique ne peut pas être enregistré
        }
    }
    @Transactional
    public void forgotPassword(String email) {
        String normalizedEmail = email.toLowerCase().trim();

        userRepo.findByEmail(normalizedEmail).ifPresent(user -> {
            try {
                // 1. Supprimer les anciens tokens
                tokenRepository.deleteByUser(user);
                System.out.println("✅ Anciens tokens supprimés pour: " + user.getEmail());

                // 2. Créer un nouveau token
                String token = UUID.randomUUID().toString();
                PasswordResetToken resetToken = new PasswordResetToken(
                        token, user, LocalDateTime.now().plusHours(24));
                tokenRepository.save(resetToken);
                System.out.println("✅ Nouveau token créé: " + token);

                // 3. Envoyer l'email avec logging détaillé
                System.out.println("=== DÉBUT ENVOI EMAIL ===");
                System.out.println("Destinataire: " + user.getEmail());
                System.out.println("Nom: " + user.getUsername());
                System.out.println("Token généré: " + token);
                System.out.println("Expiration: " + resetToken.getExpiryDate());

                emailService.sendPasswordResetEmail(user.getEmail(), token);
                System.out.println("=== EMAIL ENVOYÉ AVEC SUCCÈS ===");

            } catch (Exception e) {
                System.err.println("❌ ÉCHEC ENVOI EMAIL: " + e.getMessage());
                e.printStackTrace();
                throw new RuntimeException("Erreur lors de l'envoi de l'email de réinitialisation: " + e.getMessage());
            }
        });

        // Toujours logger la tentative (pour la sécurité)
        System.out.println("📧 Demande de reset de mot de passe pour: " + normalizedEmail);
    }

    @Transactional
    public void resetPassword(String token, String newPassword) {
        System.out.println("🔄 Tentative de réinitialisation avec token: " + token);

        // 1. Validation du token
        PasswordResetToken resetToken = tokenRepository.findByToken(token)
                .orElseThrow(() -> {
                    System.err.println("❌ Token invalide: " + token);
                    return new RuntimeException("Token de réinitialisation invalide ou expiré");
                });

        System.out.println("✅ Token trouvé pour l'utilisateur: " + resetToken.getUser().getEmail());

        // 2. Vérification de l'expiration
        if (resetToken.getExpiryDate().isBefore(LocalDateTime.now())) {
            System.err.println("❌ Token expiré le: " + resetToken.getExpiryDate());
            // Supprimer le token expiré
            tokenRepository.delete(resetToken);
            throw new RuntimeException("Le lien de réinitialisation a expiré. Veuillez faire une nouvelle demande.");
        }

        // 3. Validation du nouveau mot de passe
        PasswordValidationService.ValidationResult validation = passwordValidationService.validatePassword(newPassword);
        if (!validation.isValid()) {
            System.err.println("❌ Mot de passe invalide: " + validation.getErrorMessage());
            throw new RuntimeException("Le nouveau mot de passe ne respecte pas les critères de sécurité: " + validation.getErrorMessage());
        }

        // 4. Vérifier que le nouveau mot de passe est différent de l'ancien
        user user = resetToken.getUser();
        if (passwordEncoder.matches(newPassword, user.getPassword())) {
            System.err.println("❌ Le nouveau mot de passe est identique à l'ancien");
            throw new RuntimeException("Le nouveau mot de passe doit être différent de l'ancien");
        }

        // 5. Mise à jour du mot de passe
        try {
            user.setPassword(passwordEncoder.encode(newPassword));
            userRepo.save(user);
            System.out.println("✅ Mot de passe mis à jour pour: " + user.getEmail());

            // 6. Supprimer le token utilisé
            tokenRepository.delete(resetToken);
            System.out.println("✅ Token supprimé après utilisation");

            // 7. Logs de sécurité
            System.out.println("🔄 Mot de passe réinitialisé avec succès pour: " + user.getEmail());
            System.out.println("🕐 Heure de réinitialisation: " + LocalDateTime.now());

            // 8. Afficher les avertissements si nécessaire
            if (!validation.getWarnings().isEmpty()) {
                System.out.println("⚠️ Avertissements: " + validation.getWarningMessage());
            }

        } catch (Exception e) {
            System.err.println("❌ Erreur lors de la mise à jour du mot de passe: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Erreur lors de la réinitialisation du mot de passe: " + e.getMessage());
        }
    }

    /**
     * Vérifie la validité d'un token sans le consommer
     */
    public boolean isTokenValid(String token) {
        try {
            PasswordResetToken resetToken = tokenRepository.findByToken(token)
                    .orElse(null);

            if (resetToken == null) {
                return false;
            }

            boolean isValid = !resetToken.getExpiryDate().isBefore(LocalDateTime.now());
            System.out.println("🔍 Vérification token " + token + ": " + (isValid ? "valide" : "expiré"));

            return isValid;
        } catch (Exception e) {
            System.err.println("❌ Erreur lors de la vérification du token: " + e.getMessage());
            return false;
        }
    }

    /**
     * Obtient les informations de l'utilisateur associé à un token
     */
    public user getUserFromToken(String token) {
        PasswordResetToken resetToken = tokenRepository.findByToken(token)
                .orElseThrow(() -> new RuntimeException("Token invalide"));

        if (resetToken.getExpiryDate().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("Token expiré");
        }

        return resetToken.getUser();
    }
}
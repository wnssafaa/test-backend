package com.example.Richbondbakend.controlleur;
import com.example.Richbondbakend.dto.UserInfoDTO;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import com.example.Richbondbakend.entity.user;
import com.example.Richbondbakend.entity.LoginHistory;
import com.example.Richbondbakend.repository.userRepository;


import com.example.Richbondbakend.dto.LoginRequest;
import com.example.Richbondbakend.entity.user;
import com.example.Richbondbakend.security.TokenBlacklist;
import com.example.Richbondbakend.service.AuthService;
import com.example.Richbondbakend.service.EmailService;
import com.example.Richbondbakend.service.LoginHistoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import jakarta.servlet.http.HttpServletRequest;
import com.example.Richbondbakend.dto.ResetPasswordRequest;

@RestController
@RequestMapping("/api/auth")

public class AuthController {

    @Autowired
    private AuthService authService;
    private final TokenBlacklist tokenBlacklist;
    @Autowired
    private userRepository userRepository;
    @Autowired
    private LoginHistoryService loginHistoryService;

    public AuthController(TokenBlacklist tokenBlacklist) {
        this.tokenBlacklist = tokenBlacklist;
    }

    @PostMapping("/login")
    public ResponseEntity<com.example.Richbondbakend.dto.LoginResponse> login(
            @RequestBody LoginRequest request,
            @RequestHeader(value = "User-Agent", required = false) String userAgent,
            @RequestHeader(value = "X-Forwarded-For", required = false) String xForwardedFor,
            HttpServletRequest httpRequest) {

        // Ajouter les informations de la requête HTTP au DTO
        request.setUserAgent(userAgent);
        request.setXForwardedFor(xForwardedFor);
        request.setRemoteAddr(httpRequest.getRemoteAddr());

        return ResponseEntity.ok(authService.login(request));
    }
//    @PostMapping("/forgot-password")
//    public ResponseEntity<String> forgotPassword(@RequestParam String email) {
//        authService.forgotPassword(email);
//        return ResponseEntity.ok("Un email a été envoyé avec le lien de réinitialisation.");
//    }
//
//    @PostMapping("/reset-password")
//    public ResponseEntity<String> resetPassword(@RequestParam String token, @RequestParam String newPassword) {
//        authService.resetPassword(token, newPassword);
//        return ResponseEntity.ok("Mot de passe réinitialisé.");
//    }

    @PostMapping("/logout")
    public ResponseEntity<String> logout(@RequestHeader("Authorization") String authHeader) {
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            tokenBlacklist.add(token);

            // Enregistrer la déconnexion dans l'historique
            try {
                String username = SecurityContextHolder.getContext().getAuthentication().getName();
                authService.logout(username);
            } catch (Exception e) {
                System.err.println("❌ Erreur lors de l'enregistrement de la déconnexion: " + e.getMessage());
            }
        }
        return ResponseEntity.ok("Déconnecté avec succès.");
    }

    @GetMapping("/user-status/{username}")
    public ResponseEntity<Map<String, String>> getUserStatus(@PathVariable String username) {
        try {
            user user = userRepository.findByUsername(username).orElse(null);
            if (user == null) {
                return ResponseEntity.notFound().build();
            }

            String status = "UNKNOWN";
            if (user instanceof com.example.Richbondbakend.entity.Merchendiseur) {
                status = ((com.example.Richbondbakend.entity.Merchendiseur) user).getStatus();
            } else if (user instanceof com.example.Richbondbakend.entity.superviseur) {
                status = ((com.example.Richbondbakend.entity.superviseur) user).getStatus();
            } else {
                // Pour l'admin et autres utilisateurs de base
                status = user.getStatus();
            }

            return ResponseEntity.ok(Map.of(
                "username", username,
                "status", status != null ? status : "UNKNOWN",
                "role", user.getRole().name()
            ));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @PutMapping("/admin-status/{id}")
    public ResponseEntity<Map<String, String>> updateAdminStatus(@PathVariable Long id, @RequestParam String status) {
        try {
            user admin = userRepository.findById(id).orElse(null);
            if (admin == null) {
                return ResponseEntity.notFound().build();
            }

            // Vérifier que c'est bien un admin
            if (admin.getRole() != com.example.Richbondbakend.entity.Role.ADMIN) {
                return ResponseEntity.badRequest().body(Map.of("error", "Cet utilisateur n'est pas un admin"));
            }

            admin.setStatus(status);
            userRepository.save(admin);

            return ResponseEntity.ok(Map.of(
                "id", admin.getId().toString(),
                "username", admin.getUsername(),
                "status", status,
                "role", admin.getRole().name(),
                "message", "Status de l'admin mis à jour avec succès"
            ));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of("error", "Erreur lors de la mise à jour: " + e.getMessage()));
        }
    }
    @Autowired
    private EmailService emailService;

    @PostMapping("/forgot-password")
    public ResponseEntity<?> forgotPassword(@RequestBody Map<String, String> request) {
        try {
            String email = request.get("email");
            if (email == null || email.isBlank()) {
                return ResponseEntity.badRequest().body("Email est requis");
            }

            authService.forgotPassword(email);
            // Toujours retourner 200 OK même si l'email n'existe pas
            return ResponseEntity.ok().body("Si cet email est enregistré, vous recevrez un lien de réinitialisation");
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Une erreur est survenue");
        }
    }

    @PostMapping("/reset-password")
    public ResponseEntity<?> resetPassword(@RequestBody ResetPasswordRequest request) {
        try {
            if (request.getToken() == null || request.getNewPassword() == null) {
                return ResponseEntity.badRequest().body("Token et nouveau mot de passe sont requis");
            }

            authService.resetPassword(request.getToken(), request.getNewPassword());
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    @GetMapping("/me")
    public ResponseEntity<?> getCurrentUserInfo() {
        String currentUsername = SecurityContextHolder.getContext().getAuthentication().getName();

        user currentUser = (user) userRepository.findByUsername(currentUsername)
                .orElse(null);

        if (currentUser == null) {
            return ResponseEntity.status(404).body("Utilisateur non trouvé");
        }

        UserInfoDTO userInfo = new UserInfoDTO(
                currentUser.getId(),
                currentUser.getUsername(),
                currentUser.getEmail(),
                currentUser.getImagePath(),
                currentUser.getRole().toString()
        );

        return ResponseEntity.ok(userInfo);
    }
    @PutMapping("/me")
    public ResponseEntity<?> updateCurrentUser(@RequestBody Map<String, Object> updates) {
        String currentUsername = SecurityContextHolder.getContext().getAuthentication().getName();
        user currentUser = userRepository.findByUsername(currentUsername).orElse(null);

        if (currentUser == null) {
            return ResponseEntity.status(404).body("Utilisateur non trouvé");
        }

        if (updates.containsKey("username")) {
            currentUser.setUsername((String) updates.get("username"));
        }
        if (updates.containsKey("email")) {
            currentUser.setEmail((String) updates.get("email"));
        }
        if (updates.containsKey("imagePath")) {
            currentUser.setImagePath((String) updates.get("imagePath"));
        }
        // Ajoute d'autres champs si besoin

        userRepository.save(currentUser);

        // Retourne le DTO mis à jour
        UserInfoDTO userInfo = new UserInfoDTO(
                currentUser.getId(),
                currentUser.getUsername(),
                currentUser.getEmail(),
                currentUser.getImagePath(),
                currentUser.getRole().toString()
        );

        return ResponseEntity.ok(userInfo);
    }

    // ========== ENDPOINTS POUR L'HISTORIQUE DE CONNEXION ==========

    /**
     * Récupère l'historique de connexion de l'utilisateur connecté
     */
    @GetMapping("/login-history")
    public ResponseEntity<?> getMyLoginHistory(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            String currentUsername = SecurityContextHolder.getContext().getAuthentication().getName();
            user currentUser = userRepository.findByUsername(currentUsername).orElse(null);

            if (currentUser == null) {
                return ResponseEntity.status(404).body("Utilisateur non trouvé");
            }

            Pageable pageable = PageRequest.of(page, size);
            Page<LoginHistory> history = loginHistoryService.getUserLoginHistory(currentUser, pageable);

            return ResponseEntity.ok(history);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Erreur lors de la récupération de l'historique: " + e.getMessage());
        }
    }

    /**
     * Récupère l'historique complet de connexion de l'utilisateur connecté
     */
    @GetMapping("/login-history/all")
    public ResponseEntity<?> getAllMyLoginHistory() {
        try {
            String currentUsername = SecurityContextHolder.getContext().getAuthentication().getName();
            user currentUser = userRepository.findByUsername(currentUsername).orElse(null);

            if (currentUser == null) {
                return ResponseEntity.status(404).body("Utilisateur non trouvé");
            }

            List<LoginHistory> history = loginHistoryService.getUserLoginHistory(currentUser);
            return ResponseEntity.ok(history);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Erreur lors de la récupération de l'historique: " + e.getMessage());
        }
    }

    /**
     * Récupère les connexions récentes (dernières 24h) de l'utilisateur connecté
     */
    @GetMapping("/login-history/recent")
    public ResponseEntity<?> getRecentLogins() {
        try {
            String currentUsername = SecurityContextHolder.getContext().getAuthentication().getName();
            user currentUser = userRepository.findByUsername(currentUsername).orElse(null);

            if (currentUser == null) {
                return ResponseEntity.status(404).body("Utilisateur non trouvé");
            }

            List<LoginHistory> recentLogins = loginHistoryService.getRecentLogins(currentUser);
            return ResponseEntity.ok(recentLogins);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Erreur lors de la récupération des connexions récentes: " + e.getMessage());
        }
    }

    /**
     * Récupère l'historique de connexion par type de device
     */
    @GetMapping("/login-history/device/{deviceType}")
    public ResponseEntity<?> getLoginHistoryByDevice(@PathVariable String deviceType) {
        try {
            String currentUsername = SecurityContextHolder.getContext().getAuthentication().getName();
            user currentUser = userRepository.findByUsername(currentUsername).orElse(null);

            if (currentUser == null) {
                return ResponseEntity.status(404).body("Utilisateur non trouvé");
            }

            List<LoginHistory> history = loginHistoryService.getUserLoginHistoryByDevice(currentUser, deviceType.toUpperCase());
            return ResponseEntity.ok(history);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Erreur lors de la récupération de l'historique: " + e.getMessage());
        }
    }

    /**
     * Récupère les statistiques de connexion de l'utilisateur connecté
     */
    @GetMapping("/login-history/stats")
    public ResponseEntity<?> getLoginStats() {
        try {
            String currentUsername = SecurityContextHolder.getContext().getAuthentication().getName();
            user currentUser = userRepository.findByUsername(currentUsername).orElse(null);

            if (currentUser == null) {
                return ResponseEntity.status(404).body("Utilisateur non trouvé");
            }

            long totalLogins = loginHistoryService.getUserLoginCount(currentUser);
            long webLogins = loginHistoryService.getUserLoginCountByDevice(currentUser, "WEB");
            long mobileLogins = loginHistoryService.getUserLoginCountByDevice(currentUser, "MOBILE");

            Map<String, Object> stats = Map.of(
                "totalLogins", totalLogins,
                "webLogins", webLogins,
                "mobileLogins", mobileLogins,
                "currentSession", loginHistoryService.getCurrentSession(currentUser).orElse(null)
            );

            return ResponseEntity.ok(stats);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Erreur lors de la récupération des statistiques: " + e.getMessage());
        }
    }

    /**
     * Récupère l'historique de connexion entre deux dates
     */
    @GetMapping("/login-history/date-range")
    public ResponseEntity<?> getLoginHistoryByDateRange(
            @RequestParam String startDate,
            @RequestParam String endDate) {
        try {
            String currentUsername = SecurityContextHolder.getContext().getAuthentication().getName();
            user currentUser = userRepository.findByUsername(currentUsername).orElse(null);

            if (currentUser == null) {
                return ResponseEntity.status(404).body("Utilisateur non trouvé");
            }

            LocalDateTime start = LocalDateTime.parse(startDate);
            LocalDateTime end = LocalDateTime.parse(endDate);

            List<LoginHistory> history = loginHistoryService.getUserLoginHistoryBetween(currentUser, start, end);
            return ResponseEntity.ok(history);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Erreur lors de la récupération de l'historique: " + e.getMessage());
        }
    }

    // ========== ENDPOINTS ADMIN POUR VOIR TOUS LES HISTORIQUES ==========

    /**
     * Récupère l'historique de connexion de TOUS les utilisateurs (ADMIN seulement)
     */
    @GetMapping("/admin/login-history/all")
    public ResponseEntity<?> getAllUsersLoginHistory(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        try {
            String currentUsername = SecurityContextHolder.getContext().getAuthentication().getName();
            user currentUser = userRepository.findByUsername(currentUsername).orElse(null);

            if (currentUser == null) {
                return ResponseEntity.status(404).body("Utilisateur non trouvé");
            }

            // Vérifier que l'utilisateur est admin
            if (currentUser.getRole() != com.example.Richbondbakend.entity.Role.ADMIN) {
                return ResponseEntity.status(403).body("Accès refusé. Seuls les administrateurs peuvent accéder à cette fonctionnalité.");
            }

            Pageable pageable = PageRequest.of(page, size);
            Page<LoginHistory> allHistory = loginHistoryService.getAllUsersLoginHistory(pageable);

            return ResponseEntity.ok(allHistory);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Erreur lors de la récupération de l'historique: " + e.getMessage());
        }
    }

    /**
     * Récupère l'historique de connexion d'un utilisateur spécifique (ADMIN seulement)
     */
    @GetMapping("/admin/login-history/user/{username}")
    public ResponseEntity<?> getUserLoginHistoryByAdmin(@PathVariable String username) {
        try {
            String currentUsername = SecurityContextHolder.getContext().getAuthentication().getName();
            user currentUser = userRepository.findByUsername(currentUsername).orElse(null);

            if (currentUser == null) {
                return ResponseEntity.status(404).body("Utilisateur non trouvé");
            }

            // Vérifier que l'utilisateur est admin
            if (currentUser.getRole() != com.example.Richbondbakend.entity.Role.ADMIN) {
                return ResponseEntity.status(403).body("Accès refusé. Seuls les administrateurs peuvent accéder à cette fonctionnalité.");
            }

            user targetUser = userRepository.findByUsername(username).orElse(null);
            if (targetUser == null) {
                return ResponseEntity.status(404).body("Utilisateur cible non trouvé: " + username);
            }

            List<LoginHistory> history = loginHistoryService.getUserLoginHistory(targetUser);
            return ResponseEntity.ok(history);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Erreur lors de la récupération de l'historique: " + e.getMessage());
        }
    }

    /**
     * Récupère les statistiques de connexion de TOUS les utilisateurs (ADMIN seulement)
     */
    @GetMapping("/admin/login-history/stats")
    public ResponseEntity<?> getAllUsersLoginStats() {
        try {
            String currentUsername = SecurityContextHolder.getContext().getAuthentication().getName();
            user currentUser = userRepository.findByUsername(currentUsername).orElse(null);

            if (currentUser == null) {
                return ResponseEntity.status(404).body("Utilisateur non trouvé");
            }

            // Vérifier que l'utilisateur est admin
            if (currentUser.getRole() != com.example.Richbondbakend.entity.Role.ADMIN) {
                return ResponseEntity.status(403).body("Accès refusé. Seuls les administrateurs peuvent accéder à cette fonctionnalité.");
            }

            Map<String, Object> stats = loginHistoryService.getAllUsersLoginStats();
            return ResponseEntity.ok(stats);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Erreur lors de la récupération des statistiques: " + e.getMessage());
        }
    }
}

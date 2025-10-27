package com.example.Richbondbakend.service;

import com.example.Richbondbakend.entity.LoginHistory;
import com.example.Richbondbakend.entity.user;
import com.example.Richbondbakend.repository.LoginHistoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@Transactional
public class LoginHistoryService {

    @Autowired
    private LoginHistoryRepository loginHistoryRepository;

    /**
     * Enregistre une nouvelle connexion avec HttpServletRequest
     */
    public LoginHistory recordLogin(user user, HttpServletRequest request) {
        String ipAddress = extractIpAddress(
                request.getHeader("X-Forwarded-For"),
                request.getRemoteAddr()
        );
        String userAgent = request.getHeader("User-Agent");
        String deviceType = detectDeviceType(userAgent, request);

        // Fermer toutes les sessions actives précédentes de cet utilisateur
        closeActiveSessions(user);

        // Créer une nouvelle entrée de connexion
        LoginHistory loginHistory = new LoginHistory(user, LocalDateTime.now(), ipAddress, userAgent, deviceType);
        return loginHistoryRepository.save(loginHistory);
    }

    /**
     * Enregistre une nouvelle connexion (version pour rétrocompatibilité)
     */
    public LoginHistory recordLogin(user user, String ipAddress, String userAgent, String deviceType) {
        // Fermer toutes les sessions actives précédentes de cet utilisateur
        closeActiveSessions(user);

        // Créer une nouvelle entrée de connexion
        LoginHistory loginHistory = new LoginHistory(user, LocalDateTime.now(), ipAddress, userAgent, deviceType);
        return loginHistoryRepository.save(loginHistory);
    }

    /**
     * Enregistre une déconnexion
     */
    public LoginHistory recordLogout(user user) {
        Optional<LoginHistory> activeSession = loginHistoryRepository
                .findFirstByUserAndIsActiveTrueOrderByLoginTimeDesc(user);

        if (activeSession.isPresent()) {
            LoginHistory session = activeSession.get();
            session.setLogoutTime(LocalDateTime.now());
            session.setIsActive(false);
            session.calculateSessionDuration();
            return loginHistoryRepository.save(session);
        }

        return null;
    }

    /**
     * Ferme toutes les sessions actives d'un utilisateur
     */
    public void closeActiveSessions(user user) {
        List<LoginHistory> activeSessions = loginHistoryRepository.findByUserAndIsActiveTrue(user);
        LocalDateTime now = LocalDateTime.now();

        for (LoginHistory session : activeSessions) {
            session.setLogoutTime(now);
            session.setIsActive(false);
            session.calculateSessionDuration();
        }

        if (!activeSessions.isEmpty()) {
            loginHistoryRepository.saveAll(activeSessions);
        }
    }

    /**
     * Détecte le type de device basé sur le User-Agent et les headers personnalisés
     */
    public String detectDeviceType(String userAgent, HttpServletRequest request) {
        // Vérifier d'abord le header personnalisé
        String customDeviceType = request.getHeader("X-Device-Type");
        if (customDeviceType != null && !customDeviceType.isEmpty()) {
            return customDeviceType.toUpperCase();
        }

        // Fallback sur la détection par user-agent
        return detectDeviceType(userAgent);
    }

    /**
     * Détecte le type de device basé sur le User-Agent
     */
    public String detectDeviceType(String userAgent) {
        System.out.println("🔍 User-Agent reçu: " + userAgent);

        if (userAgent == null || userAgent.isEmpty()) {
            return "UNKNOWN";
        }

        String ua = userAgent.toLowerCase();
        String deviceType;

        // Détection spécifique pour les apps mobiles
        if (ua.contains("expo") || ua.contains("reactnative") || ua.contains("okhttp") ||
                ua.contains("android") || ua.contains("iphone") || ua.contains("ipad")) {
            deviceType = "MOBILE";
        }
        // Détection des navigateurs web
        else if (ua.contains("mozilla") || ua.contains("chrome") || ua.contains("safari") ||
                ua.contains("firefox") || ua.contains("edge") || ua.contains("opera")) {
            deviceType = "WEB";
        }
        // Détection des outils de test/API
        else if (ua.contains("postman") || ua.contains("curl") || ua.contains("wget")) {
            deviceType = "WEB";
        }
        else {
            deviceType = "UNKNOWN";
        }

        System.out.println("📱 Device détecté: " + deviceType);
        return deviceType;
    }
    /**
     * Extrait l'adresse IP depuis la requête
     */
    public String extractIpAddress(String xForwardedFor, String remoteAddr) {
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            // Prendre la première IP dans la chaîne X-Forwarded-For
            return xForwardedFor.split(",")[0].trim();
        }
        return remoteAddr != null ? remoteAddr : "UNKNOWN";
    }

    /**
     * Récupère l'historique complet d'un utilisateur
     */
    @Transactional(readOnly = true)
    public List<LoginHistory> getUserLoginHistory(user user) {
        return loginHistoryRepository.findByUserOrderByLoginTimeDesc(user);
    }

    /**
     * Récupère l'historique d'un utilisateur avec pagination
     */
    @Transactional(readOnly = true)
    public Page<LoginHistory> getUserLoginHistory(user user, Pageable pageable) {
        return loginHistoryRepository.findByUserOrderByLoginTimeDesc(user, pageable);
    }

    /**
     * Récupère les connexions récentes d'un utilisateur (dernières 24h)
     */
    @Transactional(readOnly = true)
    public List<LoginHistory> getRecentLogins(user user) {
        LocalDateTime since = LocalDateTime.now().minusHours(24);
        return loginHistoryRepository.findRecentLogins(user, since);
    }

    /**
     * Récupère l'historique d'un utilisateur entre deux dates
     */
    @Transactional(readOnly = true)
    public List<LoginHistory> getUserLoginHistoryBetween(user user, LocalDateTime startDate, LocalDateTime endDate) {
        return loginHistoryRepository.findByUserAndLoginTimeBetweenOrderByLoginTimeDesc(user, startDate, endDate);
    }

    /**
     * Récupère l'historique par type de device
     */
    @Transactional(readOnly = true)
    public List<LoginHistory> getUserLoginHistoryByDevice(user user, String deviceType) {
        return loginHistoryRepository.findByUserAndDeviceTypeOrderByLoginTimeDesc(user, deviceType);
    }

    /**
     * Compte le nombre total de connexions d'un utilisateur
     */
    @Transactional(readOnly = true)
    public long getUserLoginCount(user user) {
        return loginHistoryRepository.countByUser(user);
    }

    /**
     * Compte les connexions par type de device
     */
    @Transactional(readOnly = true)
    public long getUserLoginCountByDevice(user user, String deviceType) {
        return loginHistoryRepository.countByUserAndDeviceType(user, deviceType);
    }

    /**
     * Récupère la session actuelle d'un utilisateur
     */
    @Transactional(readOnly = true)
    public Optional<LoginHistory> getCurrentSession(user user) {
        return loginHistoryRepository.findFirstByUserAndIsActiveTrueOrderByLoginTimeDesc(user);
    }

    /**
     * Nettoie les sessions expirées (plus de 24h sans logout)
     */
    public void cleanupExpiredSessions() {
        LocalDateTime expiryTime = LocalDateTime.now().minusHours(24);
        List<LoginHistory> expiredSessions = loginHistoryRepository.findExpiredActiveSessions(expiryTime);

        for (LoginHistory session : expiredSessions) {
            session.setLogoutTime(expiryTime);
            session.setIsActive(false);
            session.calculateSessionDuration();
        }

        if (!expiredSessions.isEmpty()) {
            loginHistoryRepository.saveAll(expiredSessions);
            System.out.println("🧹 Nettoyage de " + expiredSessions.size() + " sessions expirées");
        }
    }

    // ========== MÉTHODES ADMIN POUR VOIR TOUS LES HISTORIQUES ==========

    /**
     * Récupère l'historique de connexion de TOUS les utilisateurs (ADMIN seulement)
     */
    @Transactional(readOnly = true)
    public Page<LoginHistory> getAllUsersLoginHistory(Pageable pageable) {
        return loginHistoryRepository.findAllByOrderByLoginTimeDesc(pageable);
    }

    /**
     * Récupère les statistiques de connexion de TOUS les utilisateurs (ADMIN seulement)
     */
    @Transactional(readOnly = true)
    public Map<String, Object> getAllUsersLoginStats() {
        long totalLogins = loginHistoryRepository.count();
        long activeSessions = loginHistoryRepository.countByIsActiveTrue();
        long webLogins = loginHistoryRepository.countByDeviceType("WEB");
        long mobileLogins = loginHistoryRepository.countByDeviceType("MOBILE");

        return Map.of(
                "totalLogins", totalLogins,
                "activeSessions", activeSessions,
                "webLogins", webLogins,
                "mobileLogins", mobileLogins,
                "totalUsers", loginHistoryRepository.countDistinctUsers()
        );
    }
}
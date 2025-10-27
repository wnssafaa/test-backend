package com.example.Richbondbakend.repository;

import com.example.Richbondbakend.entity.LoginHistory;
import com.example.Richbondbakend.entity.user;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface LoginHistoryRepository extends JpaRepository<LoginHistory, Long> {
    
    // Trouver l'historique d'un utilisateur spécifique
    List<LoginHistory> findByUserOrderByLoginTimeDesc(user user);
    
    // Trouver l'historique d'un utilisateur avec pagination
    Page<LoginHistory> findByUserOrderByLoginTimeDesc(user user, Pageable pageable);
    
    // Trouver les sessions actives d'un utilisateur
    List<LoginHistory> findByUserAndIsActiveTrue(user user);
    
    // Trouver la dernière session active d'un utilisateur
    Optional<LoginHistory> findFirstByUserAndIsActiveTrueOrderByLoginTimeDesc(user user);
    
    // Trouver l'historique entre deux dates
    List<LoginHistory> findByUserAndLoginTimeBetweenOrderByLoginTimeDesc(
        user user, LocalDateTime startDate, LocalDateTime endDate);
    
    // Trouver l'historique par type de device
    List<LoginHistory> findByUserAndDeviceTypeOrderByLoginTimeDesc(user user, String deviceType);
    
    // Compter le nombre de connexions d'un utilisateur
    long countByUser(user user);
    
    // Compter les connexions par type de device
    long countByUserAndDeviceType(user user, String deviceType);
    
    // Trouver les sessions actives (pour nettoyage)
    List<LoginHistory> findByIsActiveTrue();
    
    // Trouver les sessions expirées (plus de X heures sans logout)
    @Query("SELECT lh FROM LoginHistory lh WHERE lh.isActive = true AND lh.loginTime < :expiryTime")
    List<LoginHistory> findExpiredActiveSessions(@Param("expiryTime") LocalDateTime expiryTime);
    
    // Statistiques d'utilisation par utilisateur
    @Query("SELECT lh.user, COUNT(lh), MAX(lh.loginTime) FROM LoginHistory lh WHERE lh.user = :user GROUP BY lh.user")
    Object[] getUserLoginStats(@Param("user") user user);
    
    // Trouver les connexions récentes (dernières 24h)
    @Query("SELECT lh FROM LoginHistory lh WHERE lh.user = :user AND lh.loginTime >= :since ORDER BY lh.loginTime DESC")
    List<LoginHistory> findRecentLogins(@Param("user") user user, @Param("since") LocalDateTime since);
    
    // ========== MÉTHODES ADMIN POUR TOUS LES UTILISATEURS ==========
    
    // Récupérer tous les historiques triés par date de connexion
    Page<LoginHistory> findAllByOrderByLoginTimeDesc(Pageable pageable);
    
    // Compter les sessions actives
    long countByIsActiveTrue();
    
    // Compter par type de device (tous utilisateurs)
    long countByDeviceType(String deviceType);
    
    // Compter le nombre d'utilisateurs distincts
    @Query("SELECT COUNT(DISTINCT lh.user) FROM LoginHistory lh")
    long countDistinctUsers();
}

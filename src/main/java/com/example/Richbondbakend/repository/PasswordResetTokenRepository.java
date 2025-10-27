package com.example.Richbondbakend.repository;

import com.example.Richbondbakend.entity.PasswordResetToken;
import com.example.Richbondbakend.entity.user;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

public interface PasswordResetTokenRepository extends JpaRepository<PasswordResetToken, Long> {
    Optional<PasswordResetToken> findByToken(String token);
    
    @Query("SELECT prt FROM PasswordResetToken prt WHERE prt.user.id = :userId")
    List<PasswordResetToken> findByUserId(@Param("userId") Long userId);
    
    @Modifying
    @Transactional
    void deleteByUser(user user);
    
    // Méthode pour supprimer directement par user_id avec SQL natif
    @Modifying
    @Transactional
    @Query(value = "DELETE FROM password_reset_token WHERE user_id = :userId", nativeQuery = true)
    void deleteByUserIdNative(@Param("userId") Long userId);
}

package com.example.Richbondbakend.controlleur;

import com.example.Richbondbakend.dto.MerchendiseurDTO;
import com.example.Richbondbakend.dto.PlanificationDTO;
import com.example.Richbondbakend.dto.SuperviseurRequestDTO;
import com.example.Richbondbakend.entity.Merchendiseur;
import com.example.Richbondbakend.entity.Planification;
import com.example.Richbondbakend.entity.Region;
import com.example.Richbondbakend.entity.superviseur;
import com.example.Richbondbakend.service.MerchendiseurServiceImp;
import com.example.Richbondbakend.service.SuperviseurService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import com.example.Richbondbakend.entity.PasswordResetToken;
import com.example.Richbondbakend.repository.PasswordResetTokenRepository;
import java.time.LocalDateTime;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/superviseur")

public class SuperviseurControlleur {

    @Autowired
    private SuperviseurService superviseurService;
    private MerchendiseurServiceImp merch;
    @Autowired
    private PasswordResetTokenRepository tokenRepository;

    private SuperviseurRequestDTO convertToDTO(superviseur superviseur) {
        return new SuperviseurRequestDTO(superviseur);
    }

    @PostMapping("/create")
    public superviseur createSuperviseur(@RequestBody superviseur newSuperviseur) {
      return superviseurService.saveSuperviseur(newSuperviseur);
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<?> forgotPassword(@RequestBody Map<String, String> request) {
        try {
            String email = request.get("email");
            if (email == null || email.isBlank()) {
                return ResponseEntity.badRequest().body("Email est requis");
            }

            superviseurService.forgotPassword(email);
            // Toujours retourner 200 OK même si l'email n'existe pas
            return ResponseEntity.ok().body("Si cet email de superviseur est enregistré, vous recevrez un lien de réinitialisation");
        } catch (Exception e) {
            System.err.println("Erreur dans forgotPassword: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.internalServerError().body("Une erreur est survenue lors de la réinitialisation du mot de passe: " + e.getMessage());
        }
    }

    // Méthode de nettoyage des tokens (pour résoudre les problèmes de contrainte unique)
    @PostMapping("/cleanup-tokens")
    public ResponseEntity<?> cleanupTokens(@RequestBody Map<String, String> request) {
        try {
            String email = request.get("email");
            if (email == null || email.isBlank()) {
                return ResponseEntity.badRequest().body("Email est requis");
            }

            // Trouver l'utilisateur
            superviseur superviseur = superviseurService.findByEmail(email).orElse(null);
            if (superviseur == null) {
                return ResponseEntity.badRequest().body("Utilisateur non trouvé");
            }

            // Nettoyer les tokens avec SQL natif
            try {
                // Utiliser la méthode native pour forcer la suppression
                tokenRepository.deleteByUserIdNative(superviseur.getId());
                return ResponseEntity.ok().body("Nettoyage des tokens effectué pour: " + email);
            } catch (Exception e) {
                return ResponseEntity.internalServerError().body("Erreur lors du nettoyage: " + e.getMessage());
            }
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Erreur lors du nettoyage: " + e.getMessage());
        }
    }

    // Méthode d'urgence pour nettoyer tous les tokens
    @PostMapping("/emergency-cleanup")
    public ResponseEntity<?> emergencyCleanup() {
        try {
            // Supprimer tous les tokens expirés
            List<PasswordResetToken> expiredTokens = tokenRepository.findAll().stream()
                    .filter(token -> token.getExpiryDate().isBefore(LocalDateTime.now()))
                    .collect(Collectors.toList());

            if (!expiredTokens.isEmpty()) {
                tokenRepository.deleteAll(expiredTokens);
            }

            return ResponseEntity.ok().body("Nettoyage d'urgence effectué. Tokens expirés supprimés: " + expiredTokens.size());
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Erreur lors du nettoyage d'urgence: " + e.getMessage());
        }
    }

    @GetMapping("/{id}")
    public superviseur getSuperviseurById(@PathVariable Long id) {
        return superviseurService.getSuperviseurById(id).orElse(null);
    }

    @GetMapping("/all")
    public List<SuperviseurRequestDTO> getAllSuperviseurs() {
        List<superviseur> superviseurs = superviseurService.getAllSuperviseurs();
        return superviseurs.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @PutMapping("/{id}")
    public superviseur updateSuperviseur(@PathVariable Long id, @RequestBody superviseur superviseurDetails) {
        return superviseurService.updateSuperviseur(id, superviseurDetails);
    }

    @DeleteMapping("/{id}")
    public void deleteSuperviseur(@PathVariable Long id) {
        superviseurService.deleteSuperviseurById(id);
    }

    @GetMapping("/searchByName/{nom}")
    public List<superviseur> findByNom(@PathVariable String nom) {
        return superviseurService.findByNom(nom);
    }

    @GetMapping("/searchByRegion/{region}")
    public List<superviseur> findByRegion(@PathVariable Region region) {
        return superviseurService.findByRegion(region);
    }

    @GetMapping("/searchByEmail/{email}")
    public superviseur findByEmail(@PathVariable String email) {
        return superviseurService.findByEmail(email).orElse(null);
    }

    @GetMapping("/{superviseurId}/merchandiseurs")
    public List<Merchendiseur> getMerchandiseurs(@PathVariable Long superviseurId) {
        return superviseurService.getMerchandiseurs(superviseurId);
    }

//    @PutMapping("/{id}/status")
//    public superviseur updateStatus(@PathVariable Long id, @RequestBody String status) {
//        return superviseurService.updateStatus(id, status);
//    }
@PutMapping("/status/{id}")
public SuperviseurRequestDTO updateStatus(@PathVariable Long id, @RequestParam String status) {
    superviseur updated = superviseurService.updateStatus(id, status);
    return convertToDTO(updated);
}

    @PostMapping("/{superviseurId}/addMerchendiseur")
    public superviseur addMerchendiseur(@PathVariable Long superviseurId, @RequestBody Merchendiseur merchendiseur) {
        return superviseurService.addMerchendiseurToSuperviseur(superviseurId, merchendiseur);
    }

    @DeleteMapping("/{superviseurId}/removeMerchendiseur/{merchendiseurId}")
    public superviseur removeMerchendiseur(@PathVariable Long superviseurId, @PathVariable Long merchendiseurId) {
        return superviseurService.removeMerchendiseurFromSuperviseur(superviseurId, merchendiseurId);
    }
    @GetMapping("/{superviseurId}/merchandiseurs-dto")
    public ResponseEntity<List<MerchendiseurDTO>> getMerchandiseursDTO(@PathVariable Long superviseurId) {
        List<MerchendiseurDTO> merchandiseurs = superviseurService.getMerchandiseursDTO(superviseurId);
        return ResponseEntity.ok(merchandiseurs);
    }
    @GetMapping("/{superviseurId}/magasins")
    public ResponseEntity<List<Long>> getMagasinsBySuperviseur(@PathVariable Long superviseurId) {
        List<Long> magasinIds = superviseurService.getMagasinsBySuperviseurId(superviseurId);
        return ResponseEntity.ok(magasinIds);
    }
    @GetMapping("/{superviseurId}/planifications")
    public ResponseEntity<List<Planification>> getPlanificationsBySuperviseur(
            @PathVariable Long superviseurId) {
        List<Planification> planifications = superviseurService.getPlanificationsBySuperviseurId(superviseurId);
        return ResponseEntity.ok(planifications);
    }
}

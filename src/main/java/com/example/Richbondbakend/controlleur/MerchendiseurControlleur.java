package com.example.Richbondbakend.controlleur;

import com.example.Richbondbakend.dto.MerchendiseurDTO;
import com.example.Richbondbakend.entity.Magasin;
import com.example.Richbondbakend.entity.Merchendiseur;
import com.example.Richbondbakend.entity.Planification;
import com.example.Richbondbakend.service.MerchendiseurService;
import com.example.Richbondbakend.repository.PasswordResetTokenRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/merchendiseurs")

public class MerchendiseurControlleur {

    @Autowired
    private MerchendiseurService merchendiseurService;
    @Autowired
    private PasswordResetTokenRepository tokenRepository;

    // Convertit une entité en DTO
    private MerchendiseurDTO convertToDTO(Merchendiseur merchendiseur) {
        return new MerchendiseurDTO(merchendiseur);
    }

    @PostMapping("/add")
    public MerchendiseurDTO save(@RequestBody Merchendiseur merchendiseur) {
        Merchendiseur saved = merchendiseurService.saveMerchendiseur(merchendiseur);
        return convertToDTO(saved);
    }

    @GetMapping("/all")
    public List<MerchendiseurDTO> getAll() {
        return merchendiseurService.getAllMerchendiseurs().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @GetMapping("/{id}")
    public MerchendiseurDTO getById(@PathVariable Long id) {
        Optional<Merchendiseur> merchendiseur = merchendiseurService.getMerchendiseurById(id);
        return merchendiseur.map(this::convertToDTO).orElse(null);
    }

    @DeleteMapping("/{id}")
    public void deleteById(@PathVariable Long id) {
        merchendiseurService.deleteMerchendiseurById(id);
    }

    @GetMapping("/nom/{nom}")
    public List<MerchendiseurDTO> getByNom(@PathVariable String nom) {
        return merchendiseurService.findByNom(nom).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @GetMapping("/region/{region}")
    public List<MerchendiseurDTO> getByRegion(@PathVariable String region) {
        return merchendiseurService.findByRegion(region).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @GetMapping("/type/{type}")
    public List<MerchendiseurDTO> getByType(@PathVariable String type) {
        return merchendiseurService.findByType(type).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @GetMapping("/superviseur/{superviseurId}")
    public List<MerchendiseurDTO> getBySuperviseur(@PathVariable Long superviseurId) {
        return merchendiseurService.findBySuperviseurId(superviseurId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @PutMapping("/status/{id}")
    public MerchendiseurDTO updateStatus(@PathVariable Long id, @RequestParam String status) {
        Merchendiseur updated = merchendiseurService.updateStatus(id, status);
        return convertToDTO(updated);
    }

    @PutMapping("/update/{id}")
    public MerchendiseurDTO updateMerchendiseur(@PathVariable Long id, @RequestBody Merchendiseur updatedMerchendiseur) {
        Merchendiseur updated = merchendiseurService.updateMerchendiseur(id, updatedMerchendiseur);
        return convertToDTO(updated);
    }


@GetMapping("/{id}/planifications")
public List<Planification> getPlanificationsByMerch(@PathVariable Long id) {
    return merchendiseurService.getPlanificationsOfMerchendiseur(id);
}

@GetMapping("/{id}/planifications/aujourdhui")
public List<Planification> getPlanificationsAujourdhuiByMerch(@PathVariable Long id) {
    return merchendiseurService.getPlanificationsAujourdhuiOfMerchendiseur(id);
}
    @Autowired
    private JavaMailSender emailSender;

    @Autowired
    private PasswordEncoder passwordEncoder; // si tu veux encoder ici

    @PutMapping("/{id}/password")
    public ResponseEntity<?> sendPasswordResetLink(@PathVariable Long id) {
        try {
            Optional<Merchendiseur> optionalMerch = merchendiseurService.getMerchendiseurById(id);
            if (optionalMerch.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("Aucun merchendiseur trouvé avec l'id : " + id);
            }

            Merchendiseur merch = optionalMerch.get();

            if (merch.getEmail() == null || merch.getEmail().isEmpty()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("Ce merchendiseur n'a pas d'email renseigné");
            }

            // 🔹 Générer un token unique
            String token = java.util.UUID.randomUUID().toString();

            // 🔹 Ici tu peux stocker le token en base lié à ce merchendiseur
            // merch.setResetToken(token);
            // merch.setTokenExpiry(LocalDateTime.now().plusHours(1));
            // merchendiseurService.saveMerchendiseur(merch);

            // 🔹 Créer le lien vers le frontend
            String resetLink = "http://localhost:8081/reset-password?token=" + token;

            // 🔹 Envoyer l'email
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom("richbondsup@gmail.com");
            message.setTo(merch.getEmail());
            message.setSubject("Richbond - Réinitialisation de mot de passe");
            message.setText("Bonjour " + merch.getNom() + ",\n\n" +
                    "Cliquez sur ce lien pour réinitialiser votre mot de passe :\n" +
                    resetLink + "\n\n" +
                    "Le lien est valide pendant 1 heure.");

            emailSender.send(message);

            return ResponseEntity.ok("Email de réinitialisation envoyé à " + merch.getEmail());

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Erreur lors de l'envoi de l'email : " + e.getMessage());
        }
    }


    @PostMapping("/forgot-password")
    public ResponseEntity<?> forgotPassword(@RequestBody Map<String, String> request) {
        try {
            String email = request.get("email");
            if (email == null || email.isBlank()) {
                return ResponseEntity.badRequest().body("Email est requis");
            }

            merchendiseurService.forgotPassword(email);
            // Toujours retourner 200 OK même si l'email n'existe pas
            return ResponseEntity.ok().body("Si cet email de merchandiseur est enregistré, vous recevrez un lien de réinitialisation");
        } catch (Exception e) {
            System.err.println("Erreur dans forgotPassword merchandiseur: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.internalServerError().body("Une erreur est survenue lors de la réinitialisation du mot de passe: " + e.getMessage());
        }
    }

    // Méthode de nettoyage des tokens pour merchandiseur
    @PostMapping("/cleanup-tokens")
    public ResponseEntity<?> cleanupTokens(@RequestBody Map<String, String> request) {
        try {
            String email = request.get("email");
            if (email == null || email.isBlank()) {
                return ResponseEntity.badRequest().body("Email est requis");
            }

            // Trouver le merchandiseur avec la nouvelle méthode
            Optional<Merchendiseur> merchOpt = merchendiseurService.getMerchendiseurByEmail(email);
            if (merchOpt.isEmpty()) {
                return ResponseEntity.badRequest().body("Merchandiseur non trouvé");
            }

            Merchendiseur merch = merchOpt.get();

            // Nettoyer les tokens avec SQL natif
            try {
                // Utiliser la méthode native pour forcer la suppression
                tokenRepository.deleteByUserIdNative(merch.getId());
                return ResponseEntity.ok().body("Nettoyage des tokens effectué pour: " + email);
            } catch (Exception e) {
                return ResponseEntity.internalServerError().body("Erreur lors du nettoyage: " + e.getMessage());
            }
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Erreur lors du nettoyage: " + e.getMessage());
        }
    }
    @GetMapping("/{id}/magasins")
    public ResponseEntity<List<Magasin>> getMagasinsAffectes(@PathVariable Long id) {
        List<Magasin> magasins = merchendiseurService.getMagasinsAffectes(id);
        return ResponseEntity.ok(magasins);
    }
}

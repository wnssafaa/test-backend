package com.example.Richbondbakend.service;

import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

@Service
public class PasswordValidationService {

    private static final int MIN_LENGTH = 8;
    private static final int MAX_LENGTH = 128;
    
    // Patterns pour la validation
    private static final Pattern UPPERCASE_PATTERN = Pattern.compile("[A-Z]");
    private static final Pattern LOWERCASE_PATTERN = Pattern.compile("[a-z]");
    private static final Pattern DIGIT_PATTERN = Pattern.compile("\\d");
    private static final Pattern SPECIAL_CHAR_PATTERN = Pattern.compile("[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>\\/?]");
    
    // Mots de passe communs à éviter
    private static final List<String> COMMON_PASSWORDS = List.of(
        "password", "123456", "123456789", "qwerty", "abc123", "password123",
        "admin", "user", "test", "guest", "welcome", "login", "pass",
        "motdepasse", "azerty", "qwertyuiop", "12345678", "111111", "sunshine",
        "princess", "admin123", "welcome123", "monkey", "dragon", "master"
    );

    /**
     * Valide un nouveau mot de passe selon les critères de sécurité
     * @param password Le mot de passe à valider
     * @return ValidationResult contenant le statut et les messages d'erreur
     */
    public ValidationResult validatePassword(String password) {
        List<String> errors = new ArrayList<>();
        List<String> warnings = new ArrayList<>();
        
        // Vérification de la longueur
        if (password == null || password.length() < MIN_LENGTH) {
            errors.add("Le mot de passe doit contenir au moins " + MIN_LENGTH + " caractères");
        } else if (password.length() > MAX_LENGTH) {
            errors.add("Le mot de passe ne peut pas dépasser " + MAX_LENGTH + " caractères");
        }
        
        if (password != null) {
            // Vérification des caractères requis
            if (!UPPERCASE_PATTERN.matcher(password).find()) {
                errors.add("Le mot de passe doit contenir au moins une lettre majuscule");
            }
            
            if (!LOWERCASE_PATTERN.matcher(password).find()) {
                errors.add("Le mot de passe doit contenir au moins une lettre minuscule");
            }
            
            if (!DIGIT_PATTERN.matcher(password).find()) {
                errors.add("Le mot de passe doit contenir au moins un chiffre");
            }
            
            if (!SPECIAL_CHAR_PATTERN.matcher(password).find()) {
                warnings.add("Pour plus de sécurité, ajoutez au moins un caractère spécial (!@#$%^&*)");
            }
            
            // Vérification des mots de passe communs
            if (COMMON_PASSWORDS.contains(password.toLowerCase())) {
                errors.add("Ce mot de passe est trop commun, choisissez quelque chose de plus unique");
            }
            
            // Vérification des séquences répétitives
            if (hasRepeatingPatterns(password)) {
                warnings.add("Évitez les séquences répétitives (ex: 123123, aaa)");
            }
            
            // Vérification de la complexité
            int complexityScore = calculateComplexityScore(password);
            if (complexityScore < 3) {
                warnings.add("Votre mot de passe pourrait être plus complexe");
            }
        }
        
        boolean isValid = errors.isEmpty();
        return new ValidationResult(isValid, errors, warnings);
    }
    
    /**
     * Vérifie si le mot de passe contient des séquences répétitives
     */
    private boolean hasRepeatingPatterns(String password) {
        if (password == null || password.length() < 4) return false;
        
        // Vérifier les séquences de 2-3 caractères répétées
        for (int len = 2; len <= 3; len++) {
            for (int i = 0; i <= password.length() - len * 2; i++) {
                String pattern = password.substring(i, i + len);
                String next = password.substring(i + len, i + len * 2);
                if (pattern.equals(next)) {
                    return true;
                }
            }
        }
        
        // Vérifier les caractères répétés consécutivement
        for (int i = 0; i < password.length() - 2; i++) {
            if (password.charAt(i) == password.charAt(i + 1) && 
                password.charAt(i + 1) == password.charAt(i + 2)) {
                return true;
            }
        }
        
        return false;
    }
    
    /**
     * Calcule un score de complexité du mot de passe
     */
    private int calculateComplexityScore(String password) {
        if (password == null) return 0;
        
        int score = 0;
        
        // Longueur
        if (password.length() >= 8) score++;
        if (password.length() >= 12) score++;
        
        // Types de caractères
        if (UPPERCASE_PATTERN.matcher(password).find()) score++;
        if (LOWERCASE_PATTERN.matcher(password).find()) score++;
        if (DIGIT_PATTERN.matcher(password).find()) score++;
        if (SPECIAL_CHAR_PATTERN.matcher(password).find()) score++;
        
        // Variété des caractères
        long uniqueChars = password.chars().distinct().count();
        if (uniqueChars >= password.length() * 0.7) score++;
        
        return score;
    }
    
    /**
     * Génère des suggestions d'amélioration du mot de passe
     */
    public List<String> generatePasswordSuggestions() {
        return List.of(
            "Utilisez une phrase mémorable (ex: 'MonChatMangeDuPoisson2024!')",
            "Remplacez des lettres par des chiffres (ex: 'P@ssw0rd')",
            "Ajoutez des caractères spéciaux entre les mots",
            "Utilisez des acronymes de phrases que vous connaissez",
            "Combinez plusieurs mots avec des chiffres et symboles"
        );
    }
    
    /**
     * Classe pour encapsuler le résultat de validation
     */
    public static class ValidationResult {
        private final boolean isValid;
        private final List<String> errors;
        private final List<String> warnings;
        
        public ValidationResult(boolean isValid, List<String> errors, List<String> warnings) {
            this.isValid = isValid;
            this.errors = errors;
            this.warnings = warnings;
        }
        
        public boolean isValid() { return isValid; }
        public List<String> getErrors() { return errors; }
        public List<String> getWarnings() { return warnings; }
        
        public String getErrorMessage() {
            return String.join("; ", errors);
        }
        
        public String getWarningMessage() {
            return String.join("; ", warnings);
        }
    }
}

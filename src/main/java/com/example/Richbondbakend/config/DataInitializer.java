package com.example.Richbondbakend.config;

import com.example.Richbondbakend.entity.user;
import com.example.Richbondbakend.entity.Consultant;
import com.example.Richbondbakend.repository.userRepository;
import com.example.Richbondbakend.repository.ConsultantRepository;
import com.example.Richbondbakend.entity.Role;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initDatabase(userRepository userRepository, 
                                 ConsultantRepository consultantRepository,
                                 PasswordEncoder passwordEncoder) {
        return args -> {
            // Vérifie s'il existe déjà un ADMIN (peu importe le username)
            boolean adminExists = userRepository.findAll().stream()
                    .anyMatch(u -> u.getRole() == Role.ADMIN);

            if (!adminExists) {
                // Créer l'admin
                user admin = new user();
                admin.setUsername("admin");
                admin.setEmail("admin@richbond.com");
                admin.setPassword(passwordEncoder.encode("admin123"));
                admin.setRole(Role.ADMIN);
                admin.setStatus("ACTIVE");
                userRepository.save(admin);

                // Créer automatiquement le consultant associé
                Consultant consultant = new Consultant();
                consultant.setUsername("consultant_admin");
                consultant.setEmail("consultant@richbond.com");
                consultant.setPassword(passwordEncoder.encode("consultant123"));
                consultant.setRole(Role.CONSULTANT);
                consultant.setStatus("ACTIVE");
                consultant.setNom("Consultant");
                consultant.setPrenom("Admin");
                consultant.setRegion("National");
                consultant.setVille("Casablanca");
                consultant.setSpecialite("Administration");
                consultant.setNiveauAcces("FULL_READ");
                consultant.setStatutConsultation("ACTIVE");
                consultantRepository.save(consultant);

                System.out.println("✅ Admin user created: admin / admin123");
                System.out.println("✅ Consultant user created automatically: consultant_admin / consultant123");
            } else {
                System.out.println("ℹ️ Admin user already exists.");
                
                // Vérifier si le consultant existe, sinon le créer
                boolean consultantExists = consultantRepository.findAll().stream()
                        .anyMatch(c -> c.getUsername().equals("consultant_admin"));
                
                if (!consultantExists) {
                    Consultant consultant = new Consultant();
                    consultant.setUsername("consultant_admin");
                    consultant.setEmail("consultant@richbond.com");
                    consultant.setPassword(passwordEncoder.encode("consultant123"));
                    consultant.setRole(Role.CONSULTANT);
                    consultant.setStatus("ACTIVE");
                    consultant.setNom("Consultant");
                    consultant.setPrenom("Admin");
                    consultant.setRegion("National");
                    consultant.setVille("Casablanca");
                    consultant.setSpecialite("Administration");
                    consultant.setNiveauAcces("FULL_READ");
                    consultant.setStatutConsultation("ACTIVE");
                    consultantRepository.save(consultant);
                    
                    System.out.println("✅ Consultant user created automatically: consultant_admin / consultant123");
                }
            }
        };
    }
}

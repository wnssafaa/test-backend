package com.example.Richbondbakend.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.client.RestTemplate;

import java.util.Arrays;
import java.util.List;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth
                        // Endpoints publics (sans token requis)
                        .requestMatchers(
                                "/api/auth/**",
                                "/swagger-ui/**",
                                "/swagger-ui.html",
                                "/v3/api-docs/**",
                                "/api/produits/{produitId}/images/**",
                                "/api/users/{userId}/images/**"
                        ).permitAll()

                        .requestMatchers("/api/merchendiseurs/**")
                        .hasAnyRole("MERCHANDISEUR_MULTI", "MERCHANDISEUR_MONO", "SUPERVISEUR", "ADMIN", "CONSULTANT", "RESPONSABLE_ANIMATEUR")

                        .requestMatchers("/api/admin/**").hasRole("ADMIN")
                        .requestMatchers("/api/superviseur/**").hasAnyRole("MERCHANDISEUR_MONO", "MERCHANDISEUR_MULTI", "SUPERVISEUR", "ADMIN", "CONSULTANT", "RESPONSABLE_ANIMATEUR")
                        .requestMatchers("/api/magasins/**").hasAnyRole("MERCHANDISEUR_MONO", "MERCHANDISEUR_MULTI", "SUPERVISEUR", "ADMIN", "CONSULTANT", "RESPONSABLE_ANIMATEUR")
                        .requestMatchers("/api/produits/**").hasAnyRole("MERCHANDISEUR_MULTI", "MERCHANDISEUR_MONO", "SUPERVISEUR", "ADMIN", "CONSULTANT", "RESPONSABLE_ANIMATEUR")
                        .requestMatchers("/api/visits/**").hasAnyRole("SUPERVISEUR", "ADMIN", "MERCHANDISEUR_MONO", "MERCHANDISEUR_MULTI", "CONSULTANT", "RESPONSABLE_ANIMATEUR")
                        .requestMatchers("/api/planifications/**").hasAnyRole("MERCHANDISEUR_MONO", "MERCHANDISEUR_MULTI", "SUPERVISEUR", "ADMIN", "CONSULTANT", "RESPONSABLE_ANIMATEUR")
                        .requestMatchers("/api/consultant/**").hasAnyRole("CONSULTANT", "ADMIN", "RESPONSABLE_ANIMATEUR")
                        .requestMatchers("/api/responsable-animateur/**").hasAnyRole("RESPONSABLE_ANIMATEUR", "ADMIN", "SUPERVISEUR")
                        .requestMatchers("/api/stocks/**").hasAnyRole("MERCHANDISEUR_MULTI", "MERCHANDISEUR_MONO", "SUPERVISEUR", "ADMIN", "RESPONSABLE_ANIMATEUR", "CONSULTANT")
                        .requestMatchers("/api/releve-prix/**").hasAnyRole("MERCHANDISEUR_MULTI", "MERCHANDISEUR_MONO", "SUPERVISEUR", "ADMIN", "RESPONSABLE_ANIMATEUR", "CONSULTANT")
                        .requestMatchers("/api/notifications/**").hasAnyRole("MERCHANDISEUR_MULTI", "MERCHANDISEUR_MONO", "SUPERVISEUR", "ADMIN", "RESPONSABLE_ANIMATEUR", "CONSULTANT")
                        .requestMatchers("/api/rapports-stock/**").hasAnyRole("MERCHANDISEUR_MONO", "MERCHANDISEUR_MULTI", "SUPERVISEUR", "ADMIN", "CONSULTANT", "RESPONSABLE_ANIMATEUR")
                        .requestMatchers("/api/users/**").hasAnyRole("MERCHANDISEUR_MONO", "MERCHANDISEUR_MULTI", "SUPERVISEUR", "ADMIN", "CONSULTANT", "RESPONSABLE_ANIMATEUR")

                        // Tout le reste nécessite un token valide
                        .anyRequest().authenticated()
                )
                .sessionManagement(sess -> sess.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();

        // IMPORTANT: Utiliser allowedOriginPatterns au lieu de allowedOrigins avec credentials
        configuration.setAllowedOriginPatterns(Arrays.asList(
                // Mobile APK - HTTPS/HTTP
                "https://*",
                "http://*",
                
                // Expo Dev Server
                "exp://*",
                
                // Réseaux locaux
                "http://192.168.*",
                "http://10.0.*",
                "http://172.*",
                
                // Localhost
                "http://localhost:*",
                "https://localhost:*",
                
                // Production
                "http://68.183.71.119",
                "https://68.183.71.119",
                "http://68.183.71.119:*",
                "https://68.183.71.119:*",
                
                // Domaine de production (si vous en avez un)
                "https://*.com",
                "http://*.com"
        ));

        // Credentials
        configuration.setAllowCredentials(true);

        // Méthodes HTTP (IMPORTANT: Ajouter HEAD et OPTIONS explicitement)
        configuration.setAllowedMethods(Arrays.asList(
                "GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS", "HEAD"
        ));

        // En-têtes autorisés
        configuration.setAllowedHeaders(Arrays.asList(
                "Authorization",
                "Content-Type",
                "Accept",
                "Origin",
                "X-Requested-With",
                "Access-Control-Request-Method",
                "Access-Control-Request-Headers"
        ));

        // En-têtes exposés
        configuration.setExposedHeaders(Arrays.asList(
                "Authorization",
                "Content-Type"
        ));

        // Durée du cache preflight
        configuration.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);

        return source;
    }
}
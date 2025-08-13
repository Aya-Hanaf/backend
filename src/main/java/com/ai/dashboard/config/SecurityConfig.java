package com.ai.dashboard.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .cors(Customizer.withDefaults())
                .authorizeHttpRequests(auth -> auth

                        // CORS preflight
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()

                        // ===== Endpoints accessibles à tout utilisateur AUTHENTIFIÉ =====
                        .requestMatchers("/api/utilisateurs/me").authenticated()
                        .requestMatchers("/api/assignations/mes-assignations").authenticated()
                        .requestMatchers("/api/taches/mes-taches").authenticated()

                        // ===== Gestion projets / tâches / assignations =====
                        // CHEF_DE_PROJET ou ADMIN pour créer/modifier/supprimer
                        .requestMatchers("/api/projets/**").hasAnyRole("CHEF_DE_PROJET", "ADMIN")
                        .requestMatchers("/api/taches/**").hasAnyRole("CHEF_DE_PROJET", "ADMIN")
                        .requestMatchers("/api/assignations/**").hasAnyRole("CHEF_DE_PROJET", "ADMIN")

                        // Lecture GET de toute l'API pour tout utilisateur connecté
                        .requestMatchers(HttpMethod.GET, "/api/**").authenticated()

                        // En dernier ressort : ADMIN a tous les droits sur /api/**
                        .requestMatchers("/api/**").hasRole("ADMIN")

                        // Toute autre requête doit être authentifiée
                        .anyRequest().authenticated()
                )
                .httpBasic(Customizer.withDefaults());

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        // Origine exacte (pas de pattern)
        config.setAllowedOrigins(List.of("http://localhost:4200"));
        // Méthodes autorisées
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        // IMPORTANT: autoriser explicitement Authorization
        config.setAllowedHeaders(List.of("Authorization", "Content-Type", "Accept"));
        // Facultatif: exposer des headers si besoin
        config.setExposedHeaders(List.of("Authorization"));
        // Pour envoyer/recevoir des credentials (cookies/authorization)
        config.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }
}

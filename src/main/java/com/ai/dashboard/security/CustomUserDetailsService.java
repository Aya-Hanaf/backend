package com.ai.dashboard.security;

import com.ai.dashboard.model.Utilisateur;
import com.ai.dashboard.repository.UtilisateurRepository;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Service;

import java.util.Collections;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UtilisateurRepository utilisateurRepository;

    public CustomUserDetailsService(UtilisateurRepository utilisateurRepository) {
        this.utilisateurRepository = utilisateurRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        Utilisateur utilisateur = utilisateurRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Utilisateur non trouvé"));

        return new User(
                utilisateur.getEmail(),
                utilisateur.getMotDePasse(),
                Collections.singleton(new SimpleGrantedAuthority("ROLE_" + utilisateur.getRole().name()))
        );
    }
}

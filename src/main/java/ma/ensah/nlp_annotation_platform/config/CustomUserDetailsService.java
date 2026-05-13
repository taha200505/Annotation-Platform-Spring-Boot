package ma.ensah.nlp_annotation_platform.config;

import jakarta.transaction.Transactional;
import ma.ensah.nlp_annotation_platform.entity.Utilisateur;
import ma.ensah.nlp_annotation_platform.repository.UtilisateurRepository;
import org.jspecify.annotations.NonNull;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.stream.Collectors;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UtilisateurRepository utilisateurRepository;

    public CustomUserDetailsService(UtilisateurRepository utilisateurRepository) {
        this.utilisateurRepository = utilisateurRepository;
    }

    @Override
    @Transactional
    public UserDetails loadUserByUsername(@NonNull String login) throws UsernameNotFoundException {
        // Chercher l'utilisateur par son login
        Utilisateur utilisateur = utilisateurRepository.findByLogin(login)
                .orElseThrow(() -> new UsernameNotFoundException("Utilisateur introuvable avec le login : " + login));

        // Convertir les rôles de notre base de données en rôles Spring Security
        Collection<GrantedAuthority> authorities = utilisateur.getRoles().stream()
                .map(role -> new SimpleGrantedAuthority(role.getNomRole()))
                .collect(Collectors.toList());

        // Retourner l'objet User de Spring Security
        return new User(
                utilisateur.getLogin(),
                utilisateur.getPassword(),
                authorities
        );
    }
}
package ma.ensah.nlp_annotation_platform.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final CustomUserDetailsService customUserDetailsService;
    private final CustomAuthenticationSuccessHandler successHandler;

    public SecurityConfig(CustomUserDetailsService customUserDetailsService, CustomAuthenticationSuccessHandler successHandler) {
        this.customUserDetailsService = customUserDetailsService;
        this.successHandler = successHandler;
    }

    // 1. Définir le crypteur de mot de passe (Utilisé aussi dans UtilisateurServiceImpl)
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // 2. Configuration des filtres de sécurité
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) {
        http
                .authorizeHttpRequests(auth -> auth
                        // Les fichiers statiques (CSS, JS, Images) sont accessibles à tout le monde
                        .requestMatchers("/css/**", "/js/**", "/images/**", "/webjars/**").permitAll()

                        // Les URLs de l'Admin sont protégées par ADMIN_ROLE
                        .requestMatchers("/admin/**").hasAuthority("ADMIN_ROLE")

                        // Les URLs de l'Annotateur sont protégées par ANNOTATOR_ROLE
                        .requestMatchers("/annotateur/**").hasAuthority("ANNOTATOR_ROLE")

                        // Toute autre requête nécessite d'être connecté
                        .anyRequest().authenticated()
                )
                .formLogin(form -> form
                        // Définir la page de login personnalisée
                        .loginPage("/login")

                        // Utiliser notre RedirectHandler intelligent après le login
                        .successHandler(successHandler)

                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login?logout") // Rediriger vers login après logout
                        .permitAll()
                );

        return http.build();
    }

    // 3. Lier notre CustomUserDetailsService et le PasswordEncoder
    @Bean
    public AuthenticationManager authenticationManager(HttpSecurity http) {
        AuthenticationManagerBuilder builder = http.getSharedObject(AuthenticationManagerBuilder.class);
        builder
                .userDetailsService(customUserDetailsService)
                .passwordEncoder(passwordEncoder());
        return builder.build();
    }
}
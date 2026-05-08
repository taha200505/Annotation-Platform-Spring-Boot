package ma.ensah.nlp_annotation_platform.config;

import ma.ensah.nlp_annotation_platform.entity.Utilisateur;
import ma.ensah.nlp_annotation_platform.repository.UtilisateurRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

@Configuration
public class DataSeeder {

    @Bean
    CommandLineRunner fixAdminPassword(UtilisateurRepository utilisateurRepository,
                                       PasswordEncoder passwordEncoder) {
        return args -> {
            // N9elbou 3la l'admin li dkhlti b SQL
            Optional<Utilisateur> adminOpt = utilisateurRepository.findByLogin("admin");

            if (adminOpt.isPresent()) {
                Utilisateur admin = adminOpt.get();
                // N-forciw l'password jdid crypté b Java machi b SQL
                admin.setPassword(passwordEncoder.encode("admin123"));
                utilisateurRepository.save(admin);

                System.out.println("=========================================");
                System.out.println("MOT DE PASSE ADMIN RÉPARÉ AVEC SUCCÈS !");
                System.out.println("Utilisateur : admin");
                System.out.println("Mot de passe : admin123");
                System.out.println("=========================================");
            } else {
                System.out.println("L'utilisateur 'admin' makaynch f DB.");
            }
        };
    }
}
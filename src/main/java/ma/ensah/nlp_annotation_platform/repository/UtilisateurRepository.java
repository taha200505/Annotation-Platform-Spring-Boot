package ma.ensah.nlp_annotation_platform.repository;

import ma.ensah.nlp_annotation_platform.entity.Utilisateur;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository interface for Utilisateur entity.
 * Provides basic CRUD operations automatically.
 */
@Repository
public interface UtilisateurRepository extends JpaRepository<Utilisateur, Long> {

    // Custom method to find a user by their username (login) for authentication
    Optional<Utilisateur> findByLogin(String login);

    // Check if a login already exists before creating a new user
    boolean existsByLogin(String login);
}
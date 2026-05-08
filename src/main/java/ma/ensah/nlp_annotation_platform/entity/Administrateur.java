package ma.ensah.nlp_annotation_platform.entity;

import jakarta.persistence.Entity;

/**
 * Entity representing an Administrator.
 * Inherits common properties from Utilisateur.
 */
@Entity
public class Administrateur extends Utilisateur {
    // Inherits id, nom, prenom, login, password, and roles[cite: 2]
    // Specific administrator attributes can be added here if needed in the future
}
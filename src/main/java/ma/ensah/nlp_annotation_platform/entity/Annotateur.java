package ma.ensah.nlp_annotation_platform.entity;

import jakarta.persistence.Entity;

/**
 * Entity representing an Annotator.
 * Inherits common properties from Utilisateur.
 */
@Entity
public class Annotateur extends Utilisateur {
    // Inherits id, nom, prenom, login, password, and roles

    // NOTE: We will add relationships (e.g., to Tasks/Annotations)
    // in the next steps according to the class diagram.
}
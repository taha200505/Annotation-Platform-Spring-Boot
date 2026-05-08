package ma.ensah.nlp_annotation_platform.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for transferring user data safely (without exposing passwords).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UtilisateurDTO {
    private Long id;
    private String nom;
    private String prenom;
    private String login;
    private String password;
    private String role; // Just the role name (e.g., "ANNOTATOR_ROLE")
}
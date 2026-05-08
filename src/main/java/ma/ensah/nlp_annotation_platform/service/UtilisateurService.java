package ma.ensah.nlp_annotation_platform.service;

import ma.ensah.nlp_annotation_platform.dto.UtilisateurDTO;
import java.util.List;

public interface UtilisateurService {

    // Créer un nouvel annotateur (le mot de passe sera généré automatiquement)
    UtilisateurDTO creerAnnotateur(UtilisateurDTO utilisateurDTO);

    // Récupérer la liste de tous les annotateurs
    List<UtilisateurDTO> getAllAnnotateurs();

    // Supprimer un annotateur (Suppression logique ou physique selon le besoin)
    void supprimerAnnotateur(Long id);
}
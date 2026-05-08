package ma.ensah.nlp_annotation_platform.service;

import ma.ensah.nlp_annotation_platform.dto.AnnotationSubmitDTO;
import ma.ensah.nlp_annotation_platform.dto.SpammeurDTO;
import ma.ensah.nlp_annotation_platform.entity.CoupleTexte;

import java.util.List;

public interface AnnotationService {
    // Enregistrer une nouvelle annotation
    void sauvegarderAnnotation(Long annotateurId, AnnotationSubmitDTO dto);

    // Calculer le score Fleiss Kappa pour un Dataset spécifique
    double calculerFleissKappa(Long datasetId);

    // Détecter les spammeurs dans un dataset
    List<SpammeurDTO> detecterSpammeurs(Long datasetId);
    CoupleTexte getProchainTextePourUser(Long userId);
    void sauvegarderAnnotationSimplifiee(Long annotateurId, Long coupleId, String label);
}
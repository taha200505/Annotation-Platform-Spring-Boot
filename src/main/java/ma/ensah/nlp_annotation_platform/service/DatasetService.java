package ma.ensah.nlp_annotation_platform.service;

import ma.ensah.nlp_annotation_platform.dto.DatasetDTO;
import org.springframework.web.multipart.MultipartFile;
import java.time.LocalDate;
import java.util.List;

public interface DatasetService {

    // Créer un dataset à partir d'un fichier CSV et des classes possibles
    DatasetDTO creerDataset(String nom, String description, List<String> classesPossibles, MultipartFile file);

    // Récupérer la liste des datasets pour l'Admin
    List<DatasetDTO> getAllDatasets();

    // L'algorithme magique: Affecter les textes aux annotateurs (Chaque texte à 3 annotateurs)
    void affecterAnnotateurs(Long datasetId, List<Long> annotateurIds, LocalDate dateLimite);

    void supprimerDataset(Long id);
}
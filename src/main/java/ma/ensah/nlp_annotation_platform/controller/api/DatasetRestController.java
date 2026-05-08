package ma.ensah.nlp_annotation_platform.controller.api;

import ma.ensah.nlp_annotation_platform.dto.DatasetDTO;
import ma.ensah.nlp_annotation_platform.dto.SpammeurDTO;
import ma.ensah.nlp_annotation_platform.payload.GlobalResponse;
import ma.ensah.nlp_annotation_platform.service.AnnotationService;
import ma.ensah.nlp_annotation_platform.service.DatasetService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

@RestController
@RequestMapping("/api/admin/datasets")
public class DatasetRestController {

    private final DatasetService datasetService;
    private final AnnotationService annotationService;

    public DatasetRestController(DatasetService datasetService, AnnotationService annotationService) {
        this.datasetService = datasetService;
        this.annotationService = annotationService;
    }

    // Récupérer tous les datasets
    @GetMapping
    public ResponseEntity<GlobalResponse<List<DatasetDTO>>> getDatasets() {
        return ResponseEntity.ok(GlobalResponse.success("Datasets récupérés", datasetService.getAllDatasets()));
    }

    // Uploader un nouveau dataset
    @PostMapping("/upload")
    public ResponseEntity<GlobalResponse<DatasetDTO>> uploadDataset(
            @RequestParam("nom") String nom,
            @RequestParam("description") String description,
            @RequestParam("classes") String classesStr, // Ex: "Positif;Négatif"
            @RequestParam("file") MultipartFile file) {

        List<String> classesPossibles = Arrays.asList(classesStr.split(";"));
        DatasetDTO created = datasetService.creerDataset(nom, description, classesPossibles, file);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(GlobalResponse.success("Dataset uploadé et traité avec succès", created));
    }

    // Lancer la distribution aléatoire des textes aux annotateurs
    @PostMapping("/{datasetId}/affecter")
    public ResponseEntity<GlobalResponse<Void>> affecterTaches(
            @PathVariable Long datasetId,
            @RequestParam("annotateurs") List<Long> annotateurIds,
            @RequestParam("dateLimite") LocalDate dateLimite) {

        datasetService.affecterAnnotateurs(datasetId, annotateurIds, dateLimite);
        return ResponseEntity.ok(GlobalResponse.success("Tâches distribuées avec succès (3 annotateurs par texte)", null));
    }

    // Calculer l'agrément (Fleiss Kappa) pour un dataset
    @GetMapping("/{datasetId}/kappa")
    public ResponseEntity<GlobalResponse<Double>> getKappaScore(@PathVariable Long datasetId) {
        double score = annotationService.calculerFleissKappa(datasetId);
        return ResponseEntity.ok(GlobalResponse.success("Score Fleiss Kappa calculé", score));
    }

    @GetMapping("/{datasetId}/spammeurs")
    public ResponseEntity<GlobalResponse<List<SpammeurDTO>>> detecterSpammeurs(@PathVariable Long datasetId) {
        List<SpammeurDTO> spammeurs = annotationService.detecterSpammeurs(datasetId);

        if (spammeurs.isEmpty()) {
            return ResponseEntity.ok(GlobalResponse.success("Aucun spammeur détecté. Le dataset semble sain.", spammeurs));
        } else {
            return ResponseEntity.ok(GlobalResponse.success(spammeurs.size() + " spammeur(s) potentiel(s) détecté(s) !", spammeurs));
        }
    }
}
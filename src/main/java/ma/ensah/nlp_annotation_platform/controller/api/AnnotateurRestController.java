package ma.ensah.nlp_annotation_platform.controller.api;

import ma.ensah.nlp_annotation_platform.dto.AnnotationSubmitDTO;
import ma.ensah.nlp_annotation_platform.payload.GlobalResponse;
import ma.ensah.nlp_annotation_platform.service.AnnotationService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/annotateur")
public class AnnotateurRestController {

    private final AnnotationService annotationService;

    public AnnotateurRestController(AnnotationService annotationService) {
        this.annotationService = annotationService;
    }

    // Soumettre une annotation (Le choix de la classe pour un texte)
    @PostMapping("/annotations/submit")
    public ResponseEntity<GlobalResponse<Void>> submitAnnotation(@RequestBody AnnotationSubmitDTO dto) {

        // TODO: Récupérer l'ID de l'annotateur connecté via Spring Security
        // (Pour les tests Postman, on le met en dur pour l'instant, par exemple ID = 2)
        Long currentUserId = 2L;

        annotationService.sauvegarderAnnotation(currentUserId, dto);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(GlobalResponse.success("Annotation enregistrée avec succès", null));
    }

    // (Tu peux ajouter ici un endpoint GET /taches pour récupérer la liste des couples à annoter)
}
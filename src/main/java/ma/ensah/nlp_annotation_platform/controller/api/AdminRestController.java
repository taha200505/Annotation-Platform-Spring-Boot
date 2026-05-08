package ma.ensah.nlp_annotation_platform.controller.api;

import ma.ensah.nlp_annotation_platform.dto.UtilisateurDTO;
import ma.ensah.nlp_annotation_platform.payload.GlobalResponse;
import ma.ensah.nlp_annotation_platform.service.UtilisateurService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/annotateurs")
public class AdminRestController {

    private final UtilisateurService utilisateurService;

    public AdminRestController(UtilisateurService utilisateurService) {
        this.utilisateurService = utilisateurService;
    }

    // Récupérer la liste des annotateurs
    @GetMapping
    public ResponseEntity<GlobalResponse<List<UtilisateurDTO>>> getAnnotateurs() {
        List<UtilisateurDTO> liste = utilisateurService.getAllAnnotateurs();
        return ResponseEntity.ok(GlobalResponse.success("Liste des annotateurs récupérée avec succès", liste));
    }

    // Ajouter un nouvel annotateur
    @PostMapping
    public ResponseEntity<GlobalResponse<UtilisateurDTO>> addAnnotateur(@RequestBody UtilisateurDTO dto) {
        UtilisateurDTO created = utilisateurService.creerAnnotateur(dto);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(GlobalResponse.success("Annotateur créé avec succès. Mot de passe généré.", created));
    }

    // Supprimer un annotateur
    @DeleteMapping("/{id}")
    public ResponseEntity<GlobalResponse<Void>> deleteAnnotateur(@PathVariable Long id) {
        utilisateurService.supprimerAnnotateur(id);
        return ResponseEntity.ok(GlobalResponse.success("Annotateur supprimé avec succès", null));
    }
}
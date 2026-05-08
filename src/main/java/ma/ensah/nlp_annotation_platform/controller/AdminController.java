package ma.ensah.nlp_annotation_platform.controller;

import ma.ensah.nlp_annotation_platform.dto.DatasetDTO;
import ma.ensah.nlp_annotation_platform.dto.ModelMetricsDTO;
import ma.ensah.nlp_annotation_platform.dto.UtilisateurDTO;
import ma.ensah.nlp_annotation_platform.service.AnnotationService;
import ma.ensah.nlp_annotation_platform.service.DatasetService;
import ma.ensah.nlp_annotation_platform.service.MachineLearningService;
import ma.ensah.nlp_annotation_platform.service.UtilisateurService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Arrays;
import java.util.List;

@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private UtilisateurService utilisateurService;

    @Autowired
    private DatasetService datasetService;

    @Autowired
    private AnnotationService annotationService;

    @Autowired
    private MachineLearningService machineLearningService;

    // ==========================================
    // GESTION DES ANNOTATEURS
    // ==========================================

    // Afficher la page de gestion des annotateurs
    @GetMapping("/annotateurs")
    public String listeAnnotateurs(Model model) {
        List<UtilisateurDTO> annotateurs = utilisateurService.getAllAnnotateurs();
        model.addAttribute("annotateurs", annotateurs);
        model.addAttribute("nouvelAnnotateur", new UtilisateurDTO()); // Pour le formulaire d'ajout
        return "admin/annotateurs"; // Va chercher le fichier src/main/resources/templates/admin/annotateurs.html
    }

    // Traiter le formulaire d'ajout d'un annotateur
    @PostMapping("/annotateurs/add")
    public String ajouterAnnotateur(@ModelAttribute UtilisateurDTO utilisateurDTO) {
        utilisateurService.creerAnnotateur(utilisateurDTO);
        return "redirect:/admin/annotateurs"; // Recharger la page après l'ajout
    }

    // ==========================================
    // GESTION DES DATASETS & TACHES
    // ==========================================
//    @GetMapping("/datasets")
//    public String listeDatasets(Model model) {
//        List<DatasetDTO> datasets = datasetService.getAllDatasets();
//        List<UtilisateurDTO> annotateurs = utilisateurService.getAllAnnotateurs();
//
//        // Njibo l'count (Ila kan null n3tiwhom 0)
//        int dCount = (datasets != null) ? datasets.size() : 0;
//        int aCount = (annotateurs != null) ? annotateurs.size() : 0;
//
//        model.addAttribute("datasets", datasets);
//        model.addAttribute("datasetsCount", dCount);
//        model.addAttribute("annotateursCount", aCount);
//
//        return "admin/dashboard";
//    }

//    Afficher la liste des datasets
    @GetMapping("/datasets")
    public String listeDatasets(Model model) {
        List<DatasetDTO> datasets = datasetService.getAllDatasets();
        List<UtilisateurDTO> annotateurs = utilisateurService.getAllAnnotateurs();

        model.addAttribute("datasets", datasets);
        model.addAttribute("datasetsCount", datasets.size());
        model.addAttribute("annotateursCount", annotateurs.size());

        return "admin/dashboard";
    }

    // Traiter l'upload d'un nouveau dataset (CSV)
    @PostMapping("/datasets/upload")
    public String uploadDataset(@RequestParam("nom") String nom,
                                @RequestParam("classes") String classesStr,
                                @RequestParam("file") MultipartFile file) {

        // Convertir la chaîne "Positif;Négatif;Neutre" en une liste
        List<String> classesPossibles = Arrays.asList(classesStr.split(";"));

        datasetService.creerDataset(nom, "Description auto", classesPossibles, file);
        return "redirect:/admin/datasets";
    }

    // Afficher les détails d'un dataset (avec le score Fleiss Kappa !)
    @GetMapping("/datasets/{id}")
    public String detailsDataset(@PathVariable Long id, Model model) {
        double kappaScore = annotationService.calculerFleissKappa(id);
        model.addAttribute("kappaScore", kappaScore);
        // ... (Tu peux ajouter d'autres infos au modèle ici)
        return "admin/dataset-details";
    }

    @PostMapping("/datasets/{id}/train")
    public String lancerEntrainement(@PathVariable Long id, Model model) {
        // 1. Lancer Python
        ModelMetricsDTO resultat = machineLearningService.entrainerModele(id, "epochs=10,lr=0.01");

        // 2. Envoyer les résultats à la vue Thymeleaf
        model.addAttribute("metrics", resultat);

        return "admin/resultats-ml"; // Une page pour afficher les scores
    }

    // Traiter la suppression d'un annotateur
    @PostMapping("/annotateurs/delete/{id}")
    public String supprimerAnnotateur(@PathVariable Long id) {
        utilisateurService.supprimerAnnotateur(id);
        return "redirect:/admin/annotateurs"; // Recharger la page après suppression
    }
}
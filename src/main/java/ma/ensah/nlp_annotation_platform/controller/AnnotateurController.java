package ma.ensah.nlp_annotation_platform.controller;

import ma.ensah.nlp_annotation_platform.dto.AnnotationSubmitDTO;
import ma.ensah.nlp_annotation_platform.entity.ClassePossible;
import ma.ensah.nlp_annotation_platform.entity.CoupleTexte;
import ma.ensah.nlp_annotation_platform.entity.Dataset;
import ma.ensah.nlp_annotation_platform.entity.Utilisateur;
import ma.ensah.nlp_annotation_platform.repository.DatasetRepository;
import ma.ensah.nlp_annotation_platform.repository.UtilisateurRepository;
import ma.ensah.nlp_annotation_platform.service.AnnotationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/annotateur")
public class AnnotateurController {

    @Autowired
    private AnnotationService annotationService;

    @Autowired
    private UtilisateurRepository utilisateurRepository;

    @Autowired
    private DatasetRepository datasetRepository;

    @GetMapping("/taches")
    public String listeTaches(Model model, Principal principal) {
        String login = principal.getName();
        model.addAttribute("username", login);

        Utilisateur user = utilisateurRepository.findByLogin(login).orElse(null);
        if (user == null) return "redirect:/login";

        // 1. Njbdou l'prochain texte
        CoupleTexte prochain = annotationService.getProchainTextePourUser(user.getId());

        if (prochain != null) {
            model.addAttribute("idTache", prochain.getId());
            model.addAttribute("texte1", prochain.getText1());
            model.addAttribute("texte2", prochain.getText2());

            // 2. T2ked hna : l'labels khasshoum y-jiw mn l'Dataset li fih had l'texte
            List<String> labels = prochain.getDataset().getClassesPossibles().stream()
                    .map(ClassePossible::getIntituleClasse)
                    .collect(Collectors.toList());

            // Ila kant l'liste khawya f DB, n-dirou chi 7aja par défaut bach y-banou
            if (labels.isEmpty()) {
                labels = List.of("Similaire", "Pas Similaire");
            }

            model.addAttribute("labels", labels);
        } else {
            // Hada howa l'cas li khrej lik f t-sswira
            model.addAttribute("texte1", "Bravo ! Vous avez terminé toutes les tâches.");
            model.addAttribute("texte2", "Plus rien à annoter pour le moment.");
            // Zid had l'liste khawya bach Thymeleaf may-drbx error
            model.addAttribute("labels", new java.util.ArrayList<String>());
        }
        return "annotateur/taches";
    }

    @PostMapping("/annoter")
    public String submitAnnotation(@RequestParam("idTache") Long idTache,
                                   @RequestParam("label") String label,
                                   Principal principal) {
        String login = principal.getName();
        Utilisateur user = utilisateurRepository.findByLogin(login).orElse(null);

        if (user != null) {
            // 2. Sauvegarder f DB
            annotationService.sauvegarderAnnotationSimplifiee(user.getId(), idTache, label);
        }

        // 3. Redirection : Spring ghadi y-3awed y-lancer GetMapping("/taches")
        // w ghadi y-l9a l'ID t-zad f DB, donc ghadi y-jbed l'texte li morah otomatik !
        return "redirect:/annotateur/taches";
    }
}
package ma.ensah.nlp_annotation_platform.service.impl;

import ma.ensah.nlp_annotation_platform.dto.AnnotationSubmitDTO;
import ma.ensah.nlp_annotation_platform.dto.SpammeurDTO;
import ma.ensah.nlp_annotation_platform.entity.*;
import ma.ensah.nlp_annotation_platform.exception.CustomResponseException; // L'import dyal l'exception
import ma.ensah.nlp_annotation_platform.repository.*;
import ma.ensah.nlp_annotation_platform.service.AnnotationService;
import org.springframework.http.HttpStatus; // L'import dyal HttpStatus
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Transactional
public class AnnotationServiceImpl implements AnnotationService {

    private final AnnotationRepository annotationRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final CoupleTexteRepository coupleTexteRepository;
    private final ClassePossibleRepository classePossibleRepository;

    // Injection des dépendances via le constructeur (Best Practice)
    public AnnotationServiceImpl(AnnotationRepository annotationRepository,
                                 UtilisateurRepository utilisateurRepository,
                                 CoupleTexteRepository coupleTexteRepository,
                                 ClassePossibleRepository classePossibleRepository) {
        this.annotationRepository = annotationRepository;
        this.utilisateurRepository = utilisateurRepository;
        this.coupleTexteRepository = coupleTexteRepository;
        this.classePossibleRepository = classePossibleRepository;
    }

    @Override
    public void sauvegarderAnnotation(Long annotateurId, AnnotationSubmitDTO dto) {
        // 1. Récupérer l'annotateur et le texte
        Utilisateur user = utilisateurRepository.findById(annotateurId)
                // Modification: Utilisation de notre exception avec NOT_FOUND
                .orElseThrow(() -> new CustomResponseException("Annotateur non trouvé", HttpStatus.NOT_FOUND));

        CoupleTexte texte = coupleTexteRepository.findById(dto.getCoupleTexteId())
                // Modification: Utilisation de notre exception avec NOT_FOUND
                .orElseThrow(() -> new CustomResponseException("Texte non trouvé", HttpStatus.NOT_FOUND));

        // (Optionnel) Vérifier si l'annotateur a déjà annoté ce texte pour éviter les doublons

        // 2. Créer l'entité Annotation
        Annotation annotation = new Annotation();
        annotation.setAnnotateur((Annotateur) user);
        annotation.setCoupleTexte(texte);
        annotation.setClassChoisie(dto.getClassChoisie()); // ex: "Positif"

        // 3. Sauvegarder dans la DB
        annotationRepository.save(annotation);
    }
    @Override
    public CoupleTexte getProchainTextePourUser(Long userId) {
        // Kat-jib ga3 les couples li ma-3ndhomch annotation mn had l'user
        List<CoupleTexte> tousLesCouples = coupleTexteRepository.findAll();
        List<Long> idsAnnoter = annotationRepository.findAll().stream()
                .filter(a -> a.getAnnotateur().getId().equals(userId))
                .map(a -> a.getCoupleTexte().getId())
                .collect(Collectors.toList());

        return tousLesCouples.stream()
                .filter(c -> !idsAnnoter.contains(c.getId()))
                .findFirst()
                .orElse(null);
    }

    @Override
    public void sauvegarderAnnotationSimplifiee(Long annotateurId, Long coupleId, String label) {
        AnnotationSubmitDTO dto = new AnnotationSubmitDTO();
        dto.setCoupleTexteId(coupleId);
        dto.setClassChoisie(label);
        this.sauvegarderAnnotation(annotateurId, dto); // Kat-st3mel l'fonction li deja 3ndk
    }
    @Override
    public double calculerFleissKappa(Long datasetId) {
        // =========================================================
        // PRÉPARATION DES DONNÉES POUR L'ALGORITHME DE FLEISS KAPPA
        // =========================================================

        // 1. Récupérer toutes les annotations du dataset
        List<Annotation> toutesLesAnnotations = annotationRepository.findByCoupleTexteDatasetId(datasetId);

        // 2. Récupérer toutes les classes possibles pour ce dataset
        List<ClassePossible> classes = classePossibleRepository.findByDatasetId(datasetId);
        int nombreDeClasses = classes.size();

        // S'il n'y a pas assez d'annotations, on retourne 0
        if (toutesLesAnnotations.isEmpty() || nombreDeClasses == 0) return 0.0;

        // 3. Construire la matrice [Textes] x [Classes]
        // Chaque case contient le nombre d'annotateurs qui ont choisi cette classe pour ce texte
        // Map<CoupleTexteId, Map<NomClasse, Compteur>>
        Map<Long, Map<String, Integer>> matrice = new HashMap<>();

        for (Annotation ann : toutesLesAnnotations) {
            Long texteId = ann.getCoupleTexte().getId();
            String classeChoisie = ann.getClassChoisie();

            matrice.putIfAbsent(texteId, new HashMap<>());
            Map<String, Integer> ligneTexte = matrice.get(texteId);

            ligneTexte.put(classeChoisie, ligneTexte.getOrDefault(classeChoisie, 0) + 1);
        }

        // Le nombre de sujets (N) = nombre de textes annotés
        int N = matrice.size();
        // Le nombre de juges (n) = nombre d'annotateurs par texte (3 dans notre cas)
        int n = 3;

        // =========================================================
        // APPLICATION DES FORMULES MATHEMATIQUES
        // =========================================================

        // a) Calcul des proportions des catégories (P_j)
        Map<String, Double> P_j = new HashMap<>();
        for (ClassePossible c : classes) {
            int sommeColonnes = 0;
            for (Map<String, Integer> ligne : matrice.values()) {
                sommeColonnes += ligne.getOrDefault(c.getIntituleClasse(), 0);
            }
            P_j.put(c.getIntituleClasse(), (double) sommeColonnes / (N * n));
        }

        // b) Calcul de P_e (Accord par chance)
        double P_e = 0.0;
        for (double p : P_j.values()) {
            P_e += (p * p);
        }

        // c) Calcul de P_i (Accord observé pour chaque sujet/texte)
        double sommeP_i = 0.0;
        for (Map<String, Integer> ligne : matrice.values()) {
            double sommeCarres = 0.0;
            for (int count : ligne.values()) {
                sommeCarres += (count * count);
            }
            double P_i = (sommeCarres - n) / (n * (n - 1));
            sommeP_i += P_i;
        }

        // d) Calcul de P_o (Moyenne des accords observés)
        double P_o = sommeP_i / N;

        // e) Calcul final de Kappa !
        if (P_e == 1.0) return 1.0; // Eviter la division par zéro

        double kappa = (P_o - P_e) / (1.0 - P_e);

        return kappa; // Tu pourras afficher cette valeur dans le Dashboard Admin
    }

    // Ajouter cette méthode dans AnnotationServiceImpl.java

    @Override
    public List<SpammeurDTO> detecterSpammeurs(Long datasetId) {
        List<Annotation> annotations = annotationRepository.findByCoupleTexteDatasetId(datasetId);
        List<SpammeurDTO> spammeurs = new ArrayList<>();

        if (annotations.isEmpty()) return spammeurs;

        // 1. Grouper les annotations par Annotateur
        Map<Annotateur, List<Annotation>> annotationsParUser = annotations.stream()
                .collect(Collectors.groupingBy(Annotation::getAnnotateur));

        // 2. Déterminer la "Classe Majoritaire" (le consensus) pour chaque texte
        Map<Long, String> consensusParTexte = new HashMap<>();
        Map<Long, List<Annotation>> annotationsParTexte = annotations.stream()
                .collect(Collectors.groupingBy(a -> a.getCoupleTexte().getId()));

        for (Map.Entry<Long, List<Annotation>> entry : annotationsParTexte.entrySet()) {
            // Trouver la classe la plus fréquente pour ce texte
            String classeMajoritaire = entry.getValue().stream()
                    .collect(Collectors.groupingBy(Annotation::getClassChoisie, Collectors.counting()))
                    .entrySet().stream()
                    .max(Map.Entry.comparingByValue())
                    .map(Map.Entry::getKey)
                    .orElse("Inconnu");

            consensusParTexte.put(entry.getKey(), classeMajoritaire);
        }

        // 3. Analyser le comportement de chaque annotateur
        for (Map.Entry<Annotateur, List<Annotation>> entry : annotationsParUser.entrySet()) {
            Annotateur annotateur = entry.getKey();
            List<Annotation> userAnns = entry.getValue();
            int totalAnns = userAnns.size();

            if (totalAnns < 5) continue; // Ignorer ceux qui ont fait très peu d'annotations

            // Règle A : Vérifier la Monotonie (S'il choisit toujours la même classe)
            long maxMemeClasse = userAnns.stream()
                    .collect(Collectors.groupingBy(Annotation::getClassChoisie, Collectors.counting()))
                    .values().stream()
                    .max(Long::compareTo).orElse(0L);

            double pourcentageMemeClasse = (double) maxMemeClasse / totalAnns;

            // Règle B : Vérifier le Désaccord avec le Consensus
            long desaccords = 0;
            for (Annotation ann : userAnns) {
                String consensus = consensusParTexte.get(ann.getCoupleTexte().getId());
                if (!ann.getClassChoisie().equals(consensus)) {
                    desaccords++;
                }
            }
            double tauxDesaccord = (double) desaccords / totalAnns;

            // ==========================================
            // LES CONDITIONS DU SPAMMEUR (Le Jugement)
            // ==========================================
            boolean isSpammer = false;
            String motif = "";

            if (pourcentageMemeClasse > 0.95) { // S'il a choisi >95% la même classe
                isSpammer = true;
                motif = "Monotonie extrême (" + Math.round(pourcentageMemeClasse * 100) + "% même classe). ";
            }

            if (tauxDesaccord > 0.60) { // S'il est en désaccord avec la majorité plus de 60% du temps
                isSpammer = true;
                motif += "Désaccord constant avec la majorité (" + Math.round(tauxDesaccord * 100) + "%).";
            }

            if (isSpammer) {
                spammeurs.add(new SpammeurDTO(
                        annotateur.getId(),
                        annotateur.getNom() + " " + annotateur.getPrenom(),
                        motif,
                        tauxDesaccord
                ));
            }
        }

        return spammeurs;
    }
}
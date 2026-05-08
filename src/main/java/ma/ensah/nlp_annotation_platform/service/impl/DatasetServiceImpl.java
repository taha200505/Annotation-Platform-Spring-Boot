package ma.ensah.nlp_annotation_platform.service.impl;

import ma.ensah.nlp_annotation_platform.dto.DatasetDTO;
import ma.ensah.nlp_annotation_platform.entity.*;
import ma.ensah.nlp_annotation_platform.exception.CustomResponseException; // L'import dyal l'exception
import ma.ensah.nlp_annotation_platform.repository.*;
import ma.ensah.nlp_annotation_platform.service.DatasetService;
import org.springframework.http.HttpStatus; // L'import dyal HttpStatus
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.*;

@Service
@Transactional
public class DatasetServiceImpl implements DatasetService {

    private final DatasetRepository datasetRepository;
    private final ClassePossibleRepository classePossibleRepository;
    private final CoupleTexteRepository coupleTexteRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final TacheRepository tacheRepository;

    public DatasetServiceImpl(DatasetRepository datasetRepository, ClassePossibleRepository classePossibleRepository, CoupleTexteRepository coupleTexteRepository, UtilisateurRepository utilisateurRepository, TacheRepository tacheRepository) {
        this.datasetRepository = datasetRepository;
        this.classePossibleRepository = classePossibleRepository;
        this.coupleTexteRepository = coupleTexteRepository;
        this.utilisateurRepository = utilisateurRepository;
        this.tacheRepository = tacheRepository;
    }

    @Override
    public DatasetDTO creerDataset(String nom, String description, List<String> classesPossibles, MultipartFile file) {
        // 1. Save the Dataset entity
        Dataset dataset = new Dataset();
        dataset.setNomDataset(nom);
        dataset.setDescription(description);
        dataset = datasetRepository.save(dataset);

        // 2. Save the Possible Classes (Tags)
        for (String className : classesPossibles) {
            ClassePossible cp = new ClassePossible();
            cp.setIntituleClasse(className.trim());
            cp.setDataset(dataset);
            classePossibleRepository.save(cp);
        }

        // 3. Parse the CSV File and save Text Couples
        // Assuming CSV format: "text1,text2" OR just "text1" for simple tasks
        try (BufferedReader br = new BufferedReader(new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            // Skip header if your CSV has one (optional)
            // br.readLine();

            while ((line = br.readLine()) != null) {
                String[] values = line.split(","); // Simplified CSV parsing
                if (values.length > 0) {
                    CoupleTexte couple = new CoupleTexte();
                    couple.setText1(values[0].trim());
                    // If it's a task with 2 texts (like Similarity or NLI)
                    if (values.length > 1) {
                        couple.setText2(values[1].trim());
                    }
                    couple.setDataset(dataset);
                    coupleTexteRepository.save(couple);
                }
            }
        } catch (Exception e) {
            // Modification: Utilisation de notre exception avec BAD_REQUEST
            throw new CustomResponseException("Erreur lors du traitement du fichier CSV: " + e.getMessage(), HttpStatus.BAD_REQUEST);
        }

        DatasetDTO dto = new DatasetDTO();
        dto.setId(dataset.getId());
        dto.setNomDataset(dataset.getNomDataset());
        return dto;
    }

    @Override
    public List<DatasetDTO> getAllDatasets() {
        // Here we map entities to DTOs. You can add logic to calculate % of advancement later.
        return datasetRepository.findAll().stream().map(d -> {
            DatasetDTO dto = new DatasetDTO();
            dto.setId(d.getId());
            dto.setNomDataset(d.getNomDataset());
            dto.setDescription(d.getDescription());
            return dto;
        }).toList();
    }

    @Override
    public void affecterAnnotateurs(Long datasetId, List<Long> annotateurIds, LocalDate dateLimite) {
        Dataset dataset = datasetRepository.findById(datasetId)
                // Modification: Utilisation de l'exception avec NOT_FOUND
                .orElseThrow(() -> new CustomResponseException("Dataset introuvable", HttpStatus.NOT_FOUND));

        // 1. Fetch all texts belonging to this dataset
        List<CoupleTexte> allTextes = coupleTexteRepository.findByDatasetId(datasetId);

        // 2. Fetch the selected annotators
        List<Annotateur> selectedAnnotateurs = new ArrayList<>();
        for (Long id : annotateurIds) {
            // Modification: Ajout d'un message clair si l'annotateur n'existe pas
            Utilisateur user = utilisateurRepository.findById(id)
                    .orElseThrow(() -> new CustomResponseException("Annotateur introuvable avec l'ID: " + id, HttpStatus.NOT_FOUND));

            if (user instanceof Annotateur) {
                selectedAnnotateurs.add((Annotateur) user);
            }
        }

        if (selectedAnnotateurs.size() < 3) {
            // Modification: Correction de l'encodage et utilisation de l'exception avec BAD_REQUEST
            throw new CustomResponseException("Il faut sélectionner au moins 3 annotateurs pour calculer l'agrément !", HttpStatus.BAD_REQUEST);
        }

        // 3. Create a Map to hold the Task (Tache) for each annotator
        Map<Annotateur, Tache> annotateurTacheMap = new HashMap<>();
        for (Annotateur annotateur : selectedAnnotateurs) {
            Tache tache = new Tache();
            tache.setDataset(dataset);
            tache.setAnnotateur(annotateur);
            tache.setDateLimite(dateLimite);
            // Don't save yet, we need to add the texts
            annotateurTacheMap.put(annotateur, tache);
        }

        // 4. Distribution Algorithm: Assign each text to 3 random annotators
        Random random = new Random();
        for (CoupleTexte texte : allTextes) {
            // Shuffle annotators to ensure randomness
            Collections.shuffle(selectedAnnotateurs, random);

            // Pick the first 3 annotators from the shuffled list
            for (int i = 0; i < 3; i++) {
                Annotateur chosenAnnotator = selectedAnnotateurs.get(i);
                Tache tache = annotateurTacheMap.get(chosenAnnotator);
                tache.getCouplesAAnnoter().add(texte);
            }
        }

        // 5. Save all Tasks to the database
        tacheRepository.saveAll(annotateurTacheMap.values());
    }
}
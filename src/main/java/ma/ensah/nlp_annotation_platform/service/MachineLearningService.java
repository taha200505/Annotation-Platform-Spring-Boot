package ma.ensah.nlp_annotation_platform.service;

import ma.ensah.nlp_annotation_platform.dto.ModelMetricsDTO;

public interface MachineLearningService {
    // Lancer l'entraînement (train.py) avec des hyperparamètres
    ModelMetricsDTO entrainerModele(Long datasetId, String hyperparametres);

    // Lancer le test (test.py)
    ModelMetricsDTO testerModele(Long datasetId);
}
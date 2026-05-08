package ma.ensah.nlp_annotation_platform.service.impl;

import ma.ensah.nlp_annotation_platform.dto.ModelMetricsDTO;
import ma.ensah.nlp_annotation_platform.service.MachineLearningService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

@Service
public class MachineLearningServiceImpl implements MachineLearningService {

    // Récupérer les chemins depuis application.properties
    @Value("${python.executable.path}")
    private String pythonExe;

    @Value("${python.scripts.directory}")
    private String scriptsDir;

    @Override
    public ModelMetricsDTO entrainerModele(Long datasetId, String hyperparametres) {
        String scriptName = "train.py";
        return executerScriptPython(scriptName, datasetId.toString(), hyperparametres);
    }

    @Override
    public ModelMetricsDTO testerModele(Long datasetId) {
        String scriptName = "test.py";
        return executerScriptPython(scriptName, datasetId.toString(), "");
    }

    // Fonction générique pour exécuter n'importe quel script Python
    private ModelMetricsDTO executerScriptPython(String scriptName, String arg1, String arg2) {
        ModelMetricsDTO metrics = new ModelMetricsDTO();
        StringBuilder logs = new StringBuilder();

        try {
            // 1. Préparer la commande : python train.py <datasetId> <hyperparams>
            ProcessBuilder pb = new ProcessBuilder(
                    pythonExe,
                    scriptsDir + scriptName,
                    arg1,
                    arg2
            );

            // 2. Définir le dossier de travail
            pb.directory(new File(scriptsDir));
            pb.redirectErrorStream(true); // Fusionner les erreurs avec la sortie standard

            // 3. Lancer le processus
            Process process = pb.start();

            // 4. Lire la sortie du script Python (Les prints que tu fais en Python)
            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8));
            String line;
            while ((line = reader.readLine()) != null) {
                logs.append(line).append("\n");
                System.out.println("[PYTHON LOG] " + line);

                // Petit "Hack" intelligent : Si Python imprime un résultat sous forme clé=valeur
                if(line.startsWith("ACCURACY=")) metrics.setAccuracy(Double.parseDouble(line.split("=")[1]));
                if(line.startsWith("F1_SCORE=")) metrics.setF1Score(Double.parseDouble(line.split("=")[1]));
            }

            // 5. Attendre la fin de l'exécution
            int exitCode = process.waitFor();
            logs.append("Processus terminé avec le code : ").append(exitCode);

            metrics.setLogs(logs.toString());

            if (exitCode != 0) {
                throw new RuntimeException("Le script Python a échoué. Consultez les logs.");
            }

        } catch (Exception e) {
            e.printStackTrace();
            metrics.setLogs("ERREUR JAVA: " + e.getMessage());
        }

        return metrics;
    }
}
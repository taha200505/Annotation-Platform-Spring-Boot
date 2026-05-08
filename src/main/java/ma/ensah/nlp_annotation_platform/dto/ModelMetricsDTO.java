package ma.ensah.nlp_annotation_platform.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ModelMetricsDTO {
    private double accuracy;
    private double f1Score;
    private double precision;
    private double recall;
    private String logs; // Pour stocker les messages d'entraînement
}
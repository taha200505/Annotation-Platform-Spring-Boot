package ma.ensah.nlp_annotation_platform.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

/**
 * DTO for displaying Dataset information in the Admin dashboard.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DatasetDTO {
    private Long id;
    private String nomDataset;
    private String description;
    private List<String> classesPossibles; // E.g., ["Entails", "Contradiction", "Neutral"]
    private double pourcentageAvancement; // Calculated field for the UI
}
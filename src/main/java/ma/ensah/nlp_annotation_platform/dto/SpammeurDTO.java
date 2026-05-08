package ma.ensah.nlp_annotation_platform.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SpammeurDTO {
    private Long annotateurId;
    private String nomComplet;
    private String motif; // Ex: "Comportement répétitif (100% même classe)"
    private double tauxDesaccord; // Pourcentage de désaccord avec la majorité
}
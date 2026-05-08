package ma.ensah.nlp_annotation_platform.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for transferring the texts to be annotated to the user interface.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CoupleTexteDTO {
    private Long id; // We need the ID to save the annotation later
    private String text1;
    private String text2;
}
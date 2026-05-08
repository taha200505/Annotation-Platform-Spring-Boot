package ma.ensah.nlp_annotation_platform.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for receiving the submitted annotation from the user.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AnnotationSubmitDTO {
    private Long coupleTexteId; // Which text pair was annotated
    private String classChoisie; // The tag the annotator selected (e.g., "Similar")
}
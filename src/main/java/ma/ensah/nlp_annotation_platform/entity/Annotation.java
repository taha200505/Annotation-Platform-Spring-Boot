package ma.ensah.nlp_annotation_platform.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

/**
 * Entity representing a final annotation made by an annotator on a specific text.
 */
@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Annotation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id; // Unique identifier[cite: 2]

    @Column(nullable = false)
    private String classChoisie; // The tag selected by the user

    private LocalDateTime dateAnnotation = LocalDateTime.now(); // Date of annotation

    // The annotator who made this annotation
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "annotateur_id", nullable = false)
    private Annotateur annotateur; // Reference to the Annotator

    // The specific text couple that was annotated
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "couple_texte_id", nullable = false)
    private CoupleTexte coupleTexte; // Reference to the Text Couple
}
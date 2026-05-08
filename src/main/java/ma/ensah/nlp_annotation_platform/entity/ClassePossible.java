package ma.ensah.nlp_annotation_platform.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Entity representing a possible class/tag for a dataset.
 */
@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ClassePossible {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id; // Unique identifier[cite: 2]

    @Column(nullable = false)
    private String intituleClasse; // The tag label (e.g., Entails, Contradiction, Neutral)[cite: 2]

    // Many classes belong to one dataset
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "dataset_id", nullable = false)
    private Dataset dataset; // Reference to the parent Dataset[cite: 2]
}
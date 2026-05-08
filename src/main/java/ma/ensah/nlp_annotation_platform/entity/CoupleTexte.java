package ma.ensah.nlp_annotation_platform.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Entity representing a pair of texts to be annotated.
 */
@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CoupleTexte {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id; // Unique identifier[cite: 2]

    @Column(columnDefinition = "TEXT", nullable = false)
    private String text1; // First text of the pair[cite: 2]

    @Column(columnDefinition = "TEXT")
    private String text2; // Second text of the pair (can be null for single-text tasks)[cite: 2]

    // Many text couples belong to one dataset
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "dataset_id", nullable = false)
    private Dataset dataset; // Reference to the parent Dataset[cite: 2]
}
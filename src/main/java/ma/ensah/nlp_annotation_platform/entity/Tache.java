package ma.ensah.nlp_annotation_platform.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Entity representing an annotation task assigned to an annotator.
 */
@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Tache {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id; // Unique identifier

    private LocalDate dateLimite; // Deadline for the task

    // A task belongs to a specific dataset
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "dataset_id", nullable = false)
    private Dataset dataset; // Reference to the Dataset

    // A task is assigned to a specific annotator
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "annotateur_id", nullable = false)
    private Annotateur annotateur; // Reference to the Annotator[cite: 2]

    // Relation Many-to-Many entre Tache et CoupleTexte
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "tache_couples",
            joinColumns = @JoinColumn(name = "tache_id"),
            inverseJoinColumns = @JoinColumn(name = "couple_texte_id")
    )
    private List<CoupleTexte> couplesAAnnoter = new ArrayList<>();
}
package ma.ensah.nlp_annotation_platform.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.ArrayList;
import java.util.List;

/**
 * Entity representing a Dataset to be annotated.
 */
@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Dataset {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id; // Unique identifier[cite: 2]

    @Column(nullable = false)
    private String nomDataset; // Name of the dataset (e.g., NLI-AR)[cite: 2]

    @Column(columnDefinition = "TEXT")
    private String description; // Optional description of the dataset[cite: 2]

    // One Dataset can have multiple possible classes
    @OneToMany(mappedBy = "dataset", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    private List<ClassePossible> classesPossibles = new ArrayList<>();

    // One Dataset contains multiple text couples (pairs of texts)
    @OneToMany(mappedBy = "dataset", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    private List<CoupleTexte> couplesTextes = new ArrayList<>();

    // One Dataset can be divided into multiple tasks for annotators
    @OneToMany(mappedBy = "dataset", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    private List<Tache> taches = new ArrayList<>();
}
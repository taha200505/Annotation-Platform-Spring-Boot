package ma.ensah.nlp_annotation_platform.repository;

import ma.ensah.nlp_annotation_platform.entity.Tache;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TacheRepository extends JpaRepository<Tache, Long> {
    // Find all tasks assigned to a specific annotator
    List<Tache> findByAnnotateurId(Long annotateurId);
    Tache findFirstByAnnotateurId(Long annotateurId);
    List<Tache> findByDatasetId(Long datasetId);
}
package ma.ensah.nlp_annotation_platform.repository;

import ma.ensah.nlp_annotation_platform.entity.Annotation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AnnotationRepository extends JpaRepository<Annotation, Long> {
    // Get all annotations for a specific dataset (useful for Admin export)
    List<Annotation> findByCoupleTexteDatasetId(Long datasetId);

    boolean existsByAnnotateurIdAndCoupleTexteId(Long annotateurId, Long coupleId);
}
package ma.ensah.nlp_annotation_platform.repository;

import ma.ensah.nlp_annotation_platform.entity.CoupleTexte;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CoupleTexteRepository extends JpaRepository<CoupleTexte, Long> {
    // Find all text couples belonging to a specific dataset
    List<CoupleTexte> findByDatasetId(Long datasetId);
}
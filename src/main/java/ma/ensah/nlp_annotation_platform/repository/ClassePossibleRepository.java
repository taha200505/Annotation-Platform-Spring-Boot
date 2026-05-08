package ma.ensah.nlp_annotation_platform.repository;

import ma.ensah.nlp_annotation_platform.entity.ClassePossible;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository interface for ClassePossible entity.
 */
@Repository
public interface ClassePossibleRepository extends JpaRepository<ClassePossible, Long> {

    // Method to find all possible classes (tags) for a specific dataset
    List<ClassePossible> findByDatasetId(Long datasetId);
}
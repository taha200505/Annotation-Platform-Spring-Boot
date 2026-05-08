package ma.ensah.nlp_annotation_platform.repository;

import ma.ensah.nlp_annotation_platform.entity.Dataset;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DatasetRepository extends JpaRepository<Dataset, Long> {
    // Basic CRUD operations are inherited automatically (save, findAll, deleteById, etc.)
}
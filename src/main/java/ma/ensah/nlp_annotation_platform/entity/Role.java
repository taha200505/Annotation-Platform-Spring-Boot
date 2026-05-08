package ma.ensah.nlp_annotation_platform.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Entity representing a User Role (e.g., ADMIN_ROLE, USER_ROLE).
 */

@Entity
@Data // Lombok: auto-generates getters, setters, toString, etc.
@NoArgsConstructor
@AllArgsConstructor
public class Role {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id; // Unique identifier for the role

    @Column(unique = true, nullable = false)
    private String nomRole; // Name of the role (ADMIN_ROLE, ANNOTATOR_ROLE)
}

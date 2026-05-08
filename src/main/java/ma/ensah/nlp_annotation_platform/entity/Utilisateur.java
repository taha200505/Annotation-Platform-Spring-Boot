package ma.ensah.nlp_annotation_platform.entity;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.HashSet;
import java.util.Set;

/**
 * Base Entity representing a generic User.
 * Uses JOINED inheritance strategy to map subclasses to separate tables.
 */

@Entity
@Inheritance(strategy = InheritanceType.JOINED)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Utilisateur {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id; // Unique identifier

    private String nom; // User's last name

    private String prenom; // User's first name

    @Column(unique = true, nullable = false)
    private String login; // Username for authentication

    @Column(nullable = false)
    private String password; // Encrypted password

    // Many-to-Many relationship between User and Role
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "utilisateur_roles",
            joinColumns = @JoinColumn(name = "utilisateur_id"),
            inverseJoinColumns = @JoinColumn(name = "role_id")
    )
    private Set<Role> roles = new HashSet<>();
}

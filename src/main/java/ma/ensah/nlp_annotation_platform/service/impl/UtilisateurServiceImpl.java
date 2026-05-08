package ma.ensah.nlp_annotation_platform.service.impl;

import ma.ensah.nlp_annotation_platform.dto.UtilisateurDTO;
import ma.ensah.nlp_annotation_platform.entity.Annotateur;
import ma.ensah.nlp_annotation_platform.entity.Role;
import ma.ensah.nlp_annotation_platform.entity.Utilisateur;
import ma.ensah.nlp_annotation_platform.exception.CustomResponseException;
import ma.ensah.nlp_annotation_platform.repository.RoleRepository;
import ma.ensah.nlp_annotation_platform.repository.UtilisateurRepository;
import ma.ensah.nlp_annotation_platform.service.UtilisateurService;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class UtilisateurServiceImpl implements UtilisateurService {

    private final UtilisateurRepository utilisateurRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    public UtilisateurServiceImpl(UtilisateurRepository utilisateurRepository, RoleRepository roleRepository, PasswordEncoder passwordEncoder) {
        this.utilisateurRepository = utilisateurRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public UtilisateurDTO creerAnnotateur(UtilisateurDTO dto) {
        // 1. Vérifier si le login existe déjà
        if (utilisateurRepository.existsByLogin(dto.getLogin())) {
            throw new CustomResponseException("Ce login existe déjà !", HttpStatus.CONFLICT);
        }

        // 2. Créer l'entité Annotateur
        Annotateur annotateur = new Annotateur();
        annotateur.setNom(dto.getNom());
        annotateur.setPrenom(dto.getPrenom());
        annotateur.setLogin(dto.getLogin());

        // 3. Récupérer le mot de passe saisi dans le formulaire HTML
        String motDePasseSaisi = dto.getPassword();

        // 4. Crypter et set le mot de passe
        annotateur.setPassword(passwordEncoder.encode(motDePasseSaisi));

        // 5. Assigner le rôle ANNOTATOR_ROLE
        Role annotatorRole = roleRepository.findByNomRole("ANNOTATOR_ROLE")
                .orElseThrow(() -> new CustomResponseException("Rôle ANNOTATOR_ROLE introuvable dans la BD", HttpStatus.NOT_FOUND));
        annotateur.getRoles().add(annotatorRole);

        // 6. Sauvegarder dans la base de données
        Annotateur savedAnnotateur = utilisateurRepository.save(annotateur);

        // 7. Retourner le DTO
        dto.setId(savedAnnotateur.getId());
        dto.setRole("ANNOTATOR_ROLE");
        return dto;
    }

    @Override
    public List<UtilisateurDTO> getAllAnnotateurs() {
        return utilisateurRepository.findAll().stream()
                .filter(u -> u instanceof Annotateur)
                .map(u -> new UtilisateurDTO(
                        u.getId(),
                        u.getNom(),
                        u.getPrenom(),
                        u.getLogin(),
                        u.getPassword(),
                        "ANNOTATOR_ROLE"
                ))
                .collect(Collectors.toList());
    }

    @Override
    public void supprimerAnnotateur(Long id) {
        Utilisateur utilisateur = utilisateurRepository.findById(id)
                .orElseThrow(() -> new CustomResponseException("Annotateur introuvable", HttpStatus.NOT_FOUND));

        utilisateurRepository.delete(utilisateur);
    }
}
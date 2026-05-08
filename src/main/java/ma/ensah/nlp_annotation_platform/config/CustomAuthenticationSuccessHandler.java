package ma.ensah.nlp_annotation_platform.config;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Collection;

@Component
public class CustomAuthenticationSuccessHandler implements AuthenticationSuccessHandler {

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                        Authentication authentication) throws IOException, ServletException {

        // Récupérer les rôles de l'utilisateur connecté
        Collection<? extends GrantedAuthority> authorities = authentication.getAuthorities();

        // Redirection selon le rôle
        for (GrantedAuthority authority : authorities) {
            if (authority.getAuthority().equals("ADMIN_ROLE")) {
                response.sendRedirect("/admin/datasets");
                return;
            } else if (authority.getAuthority().equals("ANNOTATOR_ROLE")) {
                response.sendRedirect("/annotateur/taches");
                return;
            }
        }

        // Par défaut s'il y a un problème
        response.sendRedirect("/login?error");
    }
}
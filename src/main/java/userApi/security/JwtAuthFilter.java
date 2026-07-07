package userApi.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@RequiredArgsConstructor
@Slf4j
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final UserDetailsService userDetailsService;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        final String authHeader = request.getHeader("Authorization");
        final String jwt;
        final String userEmail;

        // 1. Vérifier si le header Authorization existe et commence par "Bearer "
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            log.debug("Header Authorization manquant ou invalide");
            filterChain.doFilter(request, response);
            return;
        }

        // 2. Extraire le token et supprimer les espaces
        jwt = authHeader.substring(7).trim();  // ← AJOUTER .trim() pour supprimer les espaces
        log.info("Token extrait: {}", jwt.substring(0, Math.min(jwt.length(), 30)) + "...");

        try {
            // 3. Extraire l'email du token
            userEmail = jwtUtil.extractEmail(jwt);
            log.info("Email extrait du token: {}", userEmail);

            // 4. Vérifier si l'email est présent et qu'il n'y a pas déjà d'authentification
            if (userEmail != null && SecurityContextHolder.getContext().getAuthentication() == null) {

                // 5. Charger les détails de l'utilisateur
                UserDetails userDetails = userDetailsService.loadUserByUsername(userEmail);

                // 6. Valider le token
                if (jwtUtil.validateToken(jwt, userEmail)) {
                    log.info("Token valide pour: {}", userEmail);

                    // 7. Créer l'authentification
                    UsernamePasswordAuthenticationToken authToken =
                            new UsernamePasswordAuthenticationToken(
                                    userDetails,
                                    null,
                                    userDetails.getAuthorities()
                            );
                    authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                    // 8. Mettre l'authentification dans le contexte Spring Security
                    SecurityContextHolder.getContext().setAuthentication(authToken);
                } else {
                    log.warn("Token invalide pour: {}", userEmail);
                }
            }
        } catch (Exception e) {
            log.error("Erreur lors de la validation du token: {}", e.getMessage());
        }

        // 9. Continuer la chaîne des filtres
        filterChain.doFilter(request, response);
    }
}
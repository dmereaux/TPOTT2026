package org.example.api;

import javax.servlet.*;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Base64;
import java.util.StringTokenizer;

public class AuthenticationFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
        if (request instanceof HttpServletRequest && response instanceof HttpServletResponse) {
            HttpServletRequest req = (HttpServletRequest) request;
            HttpServletResponse res = (HttpServletResponse) response;

            String authorizationHeader = req.getHeader("Authorization");

            if (authorizationHeader != null && authorizationHeader.startsWith("Basic")) {
                // Extraire la partie encodée en base64 de l'en-tête d'autorisation
                String encodedCredentials = authorizationHeader.substring("Basic".length()).trim();

                // Décoder les informations d'identification
                byte[] decodedBytes = Base64.getDecoder().decode(encodedCredentials);

                // Convertir les octets en chaîne de caractères
                String credentialsString = new String(decodedBytes, "UTF-8");

                // Diviser le nom d'utilisateur et le mot de passe
                final StringTokenizer tokenizer = new StringTokenizer(credentialsString, ":");
                final String username = tokenizer.nextToken();
                final String password = tokenizer.nextToken();

                if (!org.example.api.AuthenticationUtil.authenticate(username, password)) {
                    res.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Unauthorized access");
                    return;
                }
            } else {
                res.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Missing or invalid Authorization header");
                return;
            }

            // Si l'authentification est réussie, continuer avec la chaîne de traitement
            chain.doFilter(request, response);
        } else {
            throw new ServletException("Request and Response objects are not HTTP.");
        }
    }

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {}

    @Override
    public void destroy() {}
}

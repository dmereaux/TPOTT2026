package org.example.api;

import javax.ws.rs.container.ContainerRequestContext;
import javax.ws.rs.container.ContainerRequestFilter;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.Provider;
import java.io.IOException;
import java.util.Base64;
import java.util.StringTokenizer;

@Provider
public class BasicAuthFilter implements ContainerRequestFilter {

    private static final String AUTHORIZATION_HEADER = "Authorization";
    private static final String AUTHENTICATION_SCHEME = "Basic";
    private static final String USERNAME = "admin"; // Change this to your username
    private static final String PASSWORD = "password"; // Change this to your password

    @Override
    public void filter(ContainerRequestContext requestContext) throws IOException {
        String authorizationHeaderValue = requestContext.getHeaderString(AUTHORIZATION_HEADER);

        if (authorizationHeaderValue == null || !authorizationHeaderValue.startsWith(AUTHENTICATION_SCHEME)) {
            abortWithUnauthorized(requestContext);
            return;
        }

        // Extract the user and password from the header
        String base64Credentials = authorizationHeaderValue.substring(AUTHENTICATION_SCHEME.length()).trim();
        byte[] credDecoded = Base64.getDecoder().decode(base64Credentials);

        String credentials = new String(credDecoded);
        final StringTokenizer tokenizer = new StringTokenizer(credentials, ":");

        if (tokenizer.hasMoreTokens()) {
            String username = tokenizer.nextToken();
            String password = tokenizer.hasMoreTokens() ? tokenizer.nextToken() : "";

            if (!USERNAME.equals(username) || !PASSWORD.equals(password)) {
                abortWithUnauthorized(requestContext);
            }
        } else {
            abortWithUnauthorized(requestContext);
        }
    }

    private void abortWithUnauthorized(ContainerRequestContext requestContext) {
        Response unauthorized = Response.status(Response.Status.UNAUTHORIZED)
                .entity("User cannot be authenticated.")
                .build();
        requestContext.abortWith(unauthorized);
    }
}

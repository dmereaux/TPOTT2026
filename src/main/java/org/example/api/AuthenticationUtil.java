package org.example.api;

public class AuthenticationUtil {

    private static final String USERNAME = "admin"; // Remplacer par votre nom d'utilisateur
    private static final String PASSWORD = "password"; // Remplacer par votre mot de passe

    public static boolean authenticate(String username, String password) {
        return USERNAME.equals(username) && PASSWORD.equals(password);
    }
}

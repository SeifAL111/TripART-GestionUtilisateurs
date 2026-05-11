package utils;

import entities.Utilisateur;

public class UserSession {

    private static UserSession instance;
    private Utilisateur loggedUser;

    private UserSession(Utilisateur user) {
        this.loggedUser = user;
    }

    public static void setInstance(Utilisateur user) {
        instance = new UserSession(user);
    }

    public static UserSession getInstance() {
        return instance;
    }

    public Utilisateur getLoggedUser() {
        return loggedUser;
    }

    public void cleanUserSession() {
        this.loggedUser = null;
        instance = null;
    }
}
package ma.enset.expedition.securite;

import java.util.Set;

/** Utilisateur de l'application avec ses roles. */
public class Utilisateur {
    private final String login;
    private final Set<Role> roles;

    public Utilisateur(String login, Role... roles) {
        this.login = login;
        this.roles = Set.of(roles);
    }

    public boolean aLeRole(Role role) {
        return roles.contains(role);
    }

    public String getLogin() { return login; }
    public Set<Role> getRoles() { return roles; }

    @Override
    public String toString() { return login + " " + roles; }
}

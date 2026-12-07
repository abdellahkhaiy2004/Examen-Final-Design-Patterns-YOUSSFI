package ma.enset.expedition.securite;

/** Utilisateur actuellement connecte (consulte par l'aspect de controle d'acces). */
public final class SecurityContext {
    private static Utilisateur utilisateurCourant;

    private SecurityContext() {
    }

    public static void connecter(Utilisateur utilisateur) {
        utilisateurCourant = utilisateur;
    }

    public static void deconnecter() {
        utilisateurCourant = null;
    }

    public static Utilisateur getUtilisateur() {
        return utilisateurCourant;
    }
}

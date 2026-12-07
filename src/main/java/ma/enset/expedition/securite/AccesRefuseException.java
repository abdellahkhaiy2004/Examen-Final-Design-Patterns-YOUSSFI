package ma.enset.expedition.securite;

/** Levee par l'aspect de securite quand l'utilisateur n'a pas le role requis. */
public class AccesRefuseException extends RuntimeException {
    public AccesRefuseException(String message) {
        super(message);
    }
}

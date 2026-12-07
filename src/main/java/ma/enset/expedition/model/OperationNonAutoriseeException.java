package ma.enset.expedition.model;

/** Levee quand une operation n'est pas autorisee dans l'etat courant de l'expedition. */
public class OperationNonAutoriseeException extends RuntimeException {
    public OperationNonAutoriseeException(String message) {
        super(message);
    }
}

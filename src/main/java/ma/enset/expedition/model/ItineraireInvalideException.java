package ma.enset.expedition.model;

/** Levee quand l'itineraire est vide ou que les troncons ne s'enchainent pas. */
public class ItineraireInvalideException extends RuntimeException {
    public ItineraireInvalideException(String message) {
        super(message);
    }
}

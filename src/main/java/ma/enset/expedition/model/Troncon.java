package ma.enset.expedition.model;

/**
 * Troncon d'un itineraire : relie deux sites sur une distance donnee.
 * C'est le "composant" du pattern DECORATOR : un troncon simple peut etre enveloppe par des options.
 */
public interface Troncon {

    Site getDepart();

    Site getArrivee();

    double getDistanceKm();

    PolitiqueTarifaire getPolitique();

    /** Remplace la politique tarifaire (Strategy) sans modifier le code du troncon. */
    void setPolitique(PolitiqueTarifaire politique);

    /** Cout du troncon en DH pour un colis de ce poids (options comprises). */
    double calculerCout(double poidsKg);

    String getDescription();
}

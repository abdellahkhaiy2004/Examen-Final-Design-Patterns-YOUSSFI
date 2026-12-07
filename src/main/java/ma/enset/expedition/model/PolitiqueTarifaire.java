package ma.enset.expedition.model;

/**
 * Pattern STRATEGY : politique tarifaire d'un troncon.
 * Chaque implementation encapsule une formule de calcul ; un troncon peut en changer
 * sans que son propre code soit modifie.
 */
public interface PolitiqueTarifaire {

    /** Cout en DH pour un poids (kg) et une distance (km). */
    double calculer(double poidsKg, double distanceKm);

    String getNom();
}

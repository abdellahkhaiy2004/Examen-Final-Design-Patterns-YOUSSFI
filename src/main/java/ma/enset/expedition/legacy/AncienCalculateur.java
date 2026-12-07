package ma.enset.expedition.legacy;

/**
 * Ancien calculateur (code existant, non modifiable).
 * Son interface est incompatible avec PolitiqueTarifaire : poids en grammes (int) et resultat en centimes.
 */
public class AncienCalculateur {

    /** Montant en centimes de dirham. */
    public long prixCentimes(int poidsGrammes, double distanceKm) {
        return Math.round(800 + 9 * distanceKm + 0.17 * poidsGrammes);
    }
}

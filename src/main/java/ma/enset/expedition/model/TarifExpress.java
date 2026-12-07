package ma.enset.expedition.model;

/** Strategie concrete : 10 + 0,12 x d + 2 x p (DH). */
public class TarifExpress implements PolitiqueTarifaire {

    @Override
    public double calculer(double poidsKg, double distanceKm) {
        return 10 + 0.12 * distanceKm + 2 * poidsKg;
    }

    @Override
    public String getNom() { return "Express"; }
}

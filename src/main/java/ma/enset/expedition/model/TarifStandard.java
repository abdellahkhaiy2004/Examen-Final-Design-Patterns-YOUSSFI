package ma.enset.expedition.model;

/** Strategie concrete : 5 + 0,08 x d + 1,50 x p (DH). */
public class TarifStandard implements PolitiqueTarifaire {

    @Override
    public double calculer(double poidsKg, double distanceKm) {
        return 5 + 0.08 * distanceKm + 1.50 * poidsKg;
    }

    @Override
    public String getNom() { return "Standard"; }
}

package ma.enset.expedition.model;

/** Troncon de base : le cout est delegue a sa politique tarifaire (contexte du pattern Strategy). */
public class TronconSimple implements Troncon {
    private final Site depart;
    private final Site arrivee;
    private final double distanceKm;
    private PolitiqueTarifaire politique;

    public TronconSimple(Site depart, Site arrivee, double distanceKm, PolitiqueTarifaire politique) {
        if (depart == null || arrivee == null) throw new IllegalArgumentException("Les sites de départ et d'arrivée sont obligatoires");
        if (depart.equals(arrivee)) throw new IllegalArgumentException("Le site d'arrivée doit être différent du site de départ");
        if (!(distanceKm > 0)) throw new IllegalArgumentException("La distance doit être strictement positive : " + distanceKm);
        this.depart = depart;
        this.arrivee = arrivee;
        this.distanceKm = distanceKm;
        setPolitique(politique);
    }

    @Override public Site getDepart() { return depart; }
    @Override public Site getArrivee() { return arrivee; }
    @Override public double getDistanceKm() { return distanceKm; }
    @Override public PolitiqueTarifaire getPolitique() { return politique; }

    @Override
    public void setPolitique(PolitiqueTarifaire politique) {
        if (politique == null) throw new IllegalArgumentException("La politique tarifaire est obligatoire");
        this.politique = politique;
    }

    @Override
    public double calculerCout(double poidsKg) {
        return politique.calculer(poidsKg, distanceKm);
    }

    @Override
    public String getDescription() {
        return depart.getNom() + " -> " + arrivee.getNom() + " (" + distanceKm + " km, " + politique.getNom() + ")";
    }

    @Override
    public String toString() { return getDescription(); }
}

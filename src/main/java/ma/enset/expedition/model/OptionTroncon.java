package ma.enset.expedition.model;

/**
 * Pattern DECORATOR : option ajoutee dynamiquement a un troncon.
 * L'option enveloppe un troncon (simple ou deja decore) et ajoute son supplement au cout ;
 * les options sont donc cumulables. Tout le reste est delegue au troncon enveloppe.
 */
public abstract class OptionTroncon implements Troncon {
    protected final Troncon troncon;

    protected OptionTroncon(Troncon troncon) {
        if (troncon == null) throw new IllegalArgumentException("Le tronçon décoré est obligatoire");
        this.troncon = troncon;
    }

    /** Supplement en DH ajoute au cout du troncon. */
    public abstract double getSupplement();

    public abstract String getNomOption();

    @Override
    public double calculerCout(double poidsKg) {
        return troncon.calculerCout(poidsKg) + getSupplement();
    }

    @Override
    public String getDescription() {
        return troncon.getDescription() + " + " + getNomOption();
    }

    @Override public Site getDepart() { return troncon.getDepart(); }
    @Override public Site getArrivee() { return troncon.getArrivee(); }
    @Override public double getDistanceKm() { return troncon.getDistanceKm(); }
    @Override public PolitiqueTarifaire getPolitique() { return troncon.getPolitique(); }
    @Override public void setPolitique(PolitiqueTarifaire politique) { troncon.setPolitique(politique); }

    @Override
    public String toString() { return getDescription(); }
}

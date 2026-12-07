package ma.enset.expedition.model;

/** Le colis est en route : seule la confirmation de livraison est possible. */
public class EtatEnTransit extends EtatAbstrait {

    @Override
    public void confirmerLivraison(Expedition expedition) {
        expedition.changerEtat(new EtatLivree());
    }

    @Override
    public String getNom() { return "En transit"; }
}

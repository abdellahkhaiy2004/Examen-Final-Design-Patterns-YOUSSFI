package ma.enset.expedition.model;

/** Comportement par defaut : toute operation est refusee. Chaque etat concret autorise les siennes. */
public abstract class EtatAbstrait implements EtatExpedition {

    @Override
    public void ajouterTroncon(Expedition expedition, Troncon troncon) {
        throw refus("de modifier l'itinéraire");
    }

    @Override
    public void retirerDernierTroncon(Expedition expedition) {
        throw refus("de modifier l'itinéraire");
    }

    @Override
    public void expedier(Expedition expedition) {
        throw refus("d'expédier");
    }

    @Override
    public void confirmerLivraison(Expedition expedition) {
        throw refus("de confirmer la livraison");
    }

    protected OperationNonAutoriseeException refus(String operation) {
        return new OperationNonAutoriseeException("Impossible " + operation + " : l'expédition est à l'état " + getNom());
    }

    @Override
    public String toString() { return getNom(); }
}

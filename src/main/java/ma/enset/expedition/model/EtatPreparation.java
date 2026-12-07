package ma.enset.expedition.model;

/** Etat initial : seul etat qui autorise la modification de l'itineraire. */
public class EtatPreparation extends EtatAbstrait {

    @Override
    public void ajouterTroncon(Expedition expedition, Troncon troncon) {
        expedition.ajouterAuItineraire(troncon);
    }

    @Override
    public void retirerDernierTroncon(Expedition expedition) {
        expedition.retirerDuItineraire();
    }

    /** Passe a "En transit" uniquement si l'itineraire est valide. */
    @Override
    public void expedier(Expedition expedition) {
        if (!expedition.itineraireValide()) {
            throw new ItineraireInvalideException("Impossible d'expédier : itinéraire invalide");
        }
        expedition.changerEtat(new EtatEnTransit());
    }

    @Override
    public String getNom() { return "Préparation"; }
}

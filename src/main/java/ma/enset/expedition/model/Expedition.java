package ma.enset.expedition.model;

import ma.enset.expedition.securite.Role;
import ma.enset.expedition.securite.RoleRequis;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Expedition d'un colis le long d'un itineraire ordonne de troncons.
 * Contexte du pattern STATE : les operations sont deleguees a l'etat courant.
 * Sujet du pattern OBSERVER : les abonnes sont notifies a chaque changement d'etat reussi.
 */
public class Expedition {
    private final Colis colis;
    private final List<Troncon> itineraire = new ArrayList<>();
    private EtatExpedition etat = new EtatPreparation();
    private final List<ExpeditionObserver> observateurs = new ArrayList<>();

    public Expedition(Colis colis) {
        if (colis == null) throw new IllegalArgumentException("Le colis est obligatoire");
        this.colis = colis;
    }

    // ------------------------------------------------------------ operations (deleguees a l'etat)

    public void ajouterTroncon(Troncon troncon) {
        etat.ajouterTroncon(this, troncon);
    }

    public void retirerDernierTroncon() {
        etat.retirerDernierTroncon(this);
    }

    @RoleRequis(Role.AGENT)
    public void expedier() {
        etat.expedier(this);
    }

    @RoleRequis(Role.AGENT)
    public void confirmerLivraison() {
        etat.confirmerLivraison(this);
    }

    // ------------------------------------------------------------ abonnements (Observer)

    public void abonner(ExpeditionObserver observateur) {
        if (observateur == null) throw new IllegalArgumentException("L'observateur est obligatoire");
        if (!observateurs.contains(observateur)) observateurs.add(observateur);
    }

    public void desabonner(ExpeditionObserver observateur) {
        observateurs.remove(observateur);
    }

    // ------------------------------------------------------------ itineraire et cout

    /** Valide si non vide et si chaque arrivee est le depart du troncon suivant. */
    public boolean itineraireValide() {
        if (itineraire.isEmpty()) return false;
        for (int i = 1; i < itineraire.size(); i++) {
            if (!itineraire.get(i - 1).getArrivee().equals(itineraire.get(i).getDepart())) return false;
        }
        return true;
    }

    /** Somme des couts de tous les troncons, options comprises (disponible des que l'itineraire est valide). */
    public double estimerCout() {
        if (!itineraireValide()) throw new ItineraireInvalideException("Estimation impossible : itinéraire invalide");
        double total = 0;
        for (Troncon troncon : itineraire) {
            total += troncon.calculerCout(colis.getPoidsKg());
        }
        return total;
    }

    // ------------------------------------------------------------ utilise par les etats

    /** Ajoute un troncon en fin d'itineraire : il doit partir du site d'arrivee du dernier troncon. */
    void ajouterAuItineraire(Troncon troncon) {
        if (troncon == null) throw new IllegalArgumentException("Le tronçon est obligatoire");
        if (!itineraire.isEmpty()) {
            Site arriveePrecedente = itineraire.get(itineraire.size() - 1).getArrivee();
            if (!arriveePrecedente.equals(troncon.getDepart())) {
                throw new ItineraireInvalideException("Le tronçon doit partir de " + arriveePrecedente.getNom()
                        + " et non de " + troncon.getDepart().getNom());
            }
        }
        itineraire.add(troncon);
    }

    void retirerDuItineraire() {
        if (itineraire.isEmpty()) throw new ItineraireInvalideException("L'itinéraire est vide");
        itineraire.remove(itineraire.size() - 1);
    }

    /** Appele par un etat apres une transition reussie : change l'etat puis notifie les abonnes. */
    void changerEtat(EtatExpedition nouvelEtat) {
        EtatExpedition ancienEtat = this.etat;
        this.etat = nouvelEtat;
        for (ExpeditionObserver observateur : List.copyOf(observateurs)) {
            observateur.etatChange(this, ancienEtat, nouvelEtat);
        }
    }

    // ------------------------------------------------------------ accesseurs

    public Colis getColis() { return colis; }

    public List<Troncon> getItineraire() { return Collections.unmodifiableList(itineraire); }

    public EtatExpedition getEtat() { return etat; }
}

package ma.enset.expedition.model;

/** Pattern OBSERVER : composant notifie a chaque changement d'etat reussi d'une expedition. */
public interface ExpeditionObserver {

    void etatChange(Expedition expedition, EtatExpedition ancienEtat, EtatExpedition nouvelEtat);
}

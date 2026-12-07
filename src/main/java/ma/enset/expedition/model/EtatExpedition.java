package ma.enset.expedition.model;

/**
 * Pattern STATE : etat d'une expedition.
 * Chaque etat decide si l'operation est autorisee ; sinon il la refuse et l'etat reste inchange.
 */
public interface EtatExpedition {

    void ajouterTroncon(Expedition expedition, Troncon troncon);

    void retirerDernierTroncon(Expedition expedition);

    void expedier(Expedition expedition);

    void confirmerLivraison(Expedition expedition);

    String getNom();
}

package ma.enset.expedition.model;

import ma.enset.expedition.securite.Role;
import ma.enset.expedition.securite.RoleRequis;

/** Le colis est en route : seule la confirmation de livraison est possible. */
public class EtatEnTransit extends EtatAbstrait {

    @Override
    @RoleRequis(Role.AGENT) // aussi controle ici : l'etat ne peut pas servir a contourner l'aspect
    public void confirmerLivraison(Expedition expedition) {
        expedition.changerEtat(new EtatLivree());
    }

    @Override
    public String getNom() { return "En transit"; }
}

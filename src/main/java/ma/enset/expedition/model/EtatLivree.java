package ma.enset.expedition.model;

/** Etat final : plus aucune operation n'est autorisee. */
public class EtatLivree extends EtatAbstrait {

    @Override
    public String getNom() { return "Livrée"; }
}

package ma.enset.expedition.model;

/** Type d'un site du reseau logistique. */
public enum TypeSite {
    DEPOT("Dépôt"),
    CENTRE_TRI("Centre de tri"),
    POINT_RELAIS("Point relais");

    private final String libelle;

    TypeSite(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }
}

package ma.enset.expedition.model;

import java.util.Objects;

/** Site du reseau (depot, centre de tri ou point relais), identifie par son code. */
public class Site {
    private final String code;
    private final String nom;
    private final TypeSite type;

    public Site(String code, String nom, TypeSite type) {
        if (code == null || code.isBlank()) throw new IllegalArgumentException("Le code du site est obligatoire");
        if (nom == null || nom.isBlank()) throw new IllegalArgumentException("Le nom du site est obligatoire");
        if (type == null) throw new IllegalArgumentException("Le type du site est obligatoire");
        this.code = code;
        this.nom = nom;
        this.type = type;
    }

    public String getCode() { return code; }
    public String getNom() { return nom; }
    public TypeSite getType() { return type; }

    /** Deux sites sont identiques s'ils ont le meme code. */
    @Override
    public boolean equals(Object o) {
        return this == o || (o instanceof Site other && code.equals(other.code));
    }

    @Override
    public int hashCode() { return Objects.hash(code); }

    @Override
    public String toString() { return nom + " (" + type.getLibelle() + ")"; }
}

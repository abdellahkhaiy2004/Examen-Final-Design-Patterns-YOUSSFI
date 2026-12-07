package ma.enset.expedition.model;

import ma.enset.expedition.legacy.AncienCalculateur;

/**
 * Pattern ADAPTER (adaptateur objet) : rend l'ancien calculateur utilisable comme une politique tarifaire.
 * Conversion du poids kg -> grammes (arrondi au gramme le plus proche) et du resultat centimes -> DH.
 */
public class AncienCalculateurAdapter implements PolitiqueTarifaire {
    private final AncienCalculateur ancienCalculateur;

    public AncienCalculateurAdapter(AncienCalculateur ancienCalculateur) {
        if (ancienCalculateur == null) throw new IllegalArgumentException("Le calculateur adapté est obligatoire");
        this.ancienCalculateur = ancienCalculateur;
    }

    @Override
    public double calculer(double poidsKg, double distanceKm) {
        int poidsGrammes = (int) Math.round(poidsKg * 1000);
        long centimes = ancienCalculateur.prixCentimes(poidsGrammes, distanceKm);
        return centimes / 100.0;
    }

    @Override
    public String getNom() { return "Ancien calculateur"; }
}

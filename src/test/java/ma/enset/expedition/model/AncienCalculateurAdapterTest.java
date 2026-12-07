package ma.enset.expedition.model;

import ma.enset.expedition.legacy.AncienCalculateur;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Contrainte b) : reutilisation de l'ancien calculateur (Adapter). */
class AncienCalculateurAdapterTest {

    /** Ancien calculateur espion : memorise le poids recu et renvoie un montant fixe en centimes. */
    static class CalculateurEspion extends AncienCalculateur {
        int poidsRecu;
        @Override
        public long prixCentimes(int poidsGrammes, double distanceKm) {
            poidsRecu = poidsGrammes;
            return 2035;
        }
    }

    @Test
    void convertitLeResultatEnDirhams() {
        PolitiqueTarifaire p = new AncienCalculateurAdapter(new CalculateurEspion());
        assertEquals(20.35, p.calculer(2.5, 90), 1e-9);
    }

    @Test
    void arrondiLePoidsAuGrammeLePlusProche() {
        CalculateurEspion espion = new CalculateurEspion();
        PolitiqueTarifaire p = new AncienCalculateurAdapter(espion);
        p.calculer(1.2344, 10);
        assertEquals(1234, espion.poidsRecu);
        p.calculer(1.2346, 10);
        assertEquals(1235, espion.poidsRecu);
        p.calculer(2.5, 10);
        assertEquals(2500, espion.poidsRecu);
    }

    @Test
    void utilisableCommeUnePolitiqueOrdinaire() {
        Site casa = new Site("CAS", "Casablanca", TypeSite.DEPOT);
        Site rabat = new Site("RAB", "Rabat", TypeSite.CENTRE_TRI);
        Troncon t = new TronconSimple(casa, rabat, 90, new AncienCalculateurAdapter(new AncienCalculateur()));
        // ancien calculateur : 800 + 9 x 90 + 0,17 x 2500 = 2035 centimes = 20,35 DH
        assertEquals(20.35, t.calculerCout(2.5), 1e-9);
    }
}

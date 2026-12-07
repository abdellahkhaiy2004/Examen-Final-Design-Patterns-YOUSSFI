package ma.enset.expedition.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Contrainte a) : politiques tarifaires encapsulees et interchangeables (Strategy). */
class PolitiqueTarifaireTest {
    private final Site casa = new Site("CAS", "Casablanca", TypeSite.DEPOT);
    private final Site rabat = new Site("RAB", "Rabat", TypeSite.CENTRE_TRI);

    @Test
    void tarifStandard() {
        // 5 + 0,08 x 90 + 1,50 x 2,5 = 15,95 DH
        assertEquals(15.95, new TarifStandard().calculer(2.5, 90), 1e-9);
    }

    @Test
    void tarifExpress() {
        // 10 + 0,12 x 45 + 2 x 2,5 = 20,40 DH
        assertEquals(20.40, new TarifExpress().calculer(2.5, 45), 1e-9);
    }

    @Test
    void leTronconDelegueLeCalculASaPolitique() {
        Troncon t = new TronconSimple(casa, rabat, 90, new TarifStandard());
        assertEquals(15.95, t.calculerCout(2.5), 1e-9);
    }

    @Test
    void remplacerLaPolitiqueSansModifierLeTroncon() {
        Troncon t = new TronconSimple(casa, rabat, 90, new TarifStandard());
        t.setPolitique(new TarifExpress());
        // 10 + 0,12 x 90 + 2 x 2,5 = 25,80 DH
        assertEquals(25.80, t.calculerCout(2.5), 1e-9);
        assertEquals("Express", t.getPolitique().getNom());
    }

    @Test
    void politiqueQuelconqueAcceptee() {
        // n'importe quelle implementation (ici une classe anonyme) est utilisable par un troncon
        Troncon t = new TronconSimple(casa, rabat, 10, new PolitiqueTarifaire() {
            public double calculer(double p, double d) { return 42; }
            public String getNom() { return "Forfait"; }
        });
        assertEquals(42, t.calculerCout(1), 1e-9);
    }

    @Test
    void tronconInvalideRefuse() {
        assertThrows(IllegalArgumentException.class, () -> new TronconSimple(casa, rabat, 0, new TarifStandard()));
        assertThrows(IllegalArgumentException.class, () -> new TronconSimple(casa, rabat, Double.NaN, new TarifStandard()));
        assertThrows(IllegalArgumentException.class, () -> new TronconSimple(casa, casa, 10, new TarifStandard()));
        assertThrows(IllegalArgumentException.class, () -> new TronconSimple(casa, rabat, 10, null));
    }
}

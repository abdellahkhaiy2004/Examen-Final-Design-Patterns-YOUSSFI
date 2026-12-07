package ma.enset.expedition.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Contrainte e) : options cumulables ajoutees dynamiquement a un troncon (Decorator). */
class OptionTronconTest {
    private final Site casa = new Site("CAS", "Casablanca", TypeSite.DEPOT);
    private final Site rabat = new Site("RAB", "Rabat", TypeSite.CENTRE_TRI);
    private final Site kenitra = new Site("KEN", "Kénitra", TypeSite.POINT_RELAIS);

    private Troncon casaRabat() {
        return new TronconSimple(casa, rabat, 90, new TarifStandard()); // 15,95 DH pour 2,5 kg
    }

    @Test
    void suiviRenforceAjoute3Dh() {
        assertEquals(18.95, new SuiviRenforce(casaRabat()).calculerCout(2.5), 1e-9);
    }

    @Test
    void manutentionSpecialeAjoute7Dh() {
        assertEquals(22.95, new ManutentionSpeciale(casaRabat()).calculerCout(2.5), 1e-9);
    }

    @Test
    void optionsCumulables() {
        Troncon t = new ManutentionSpeciale(new SuiviRenforce(casaRabat()));
        assertEquals(25.95, t.calculerCout(2.5), 1e-9);
        assertEquals("Casablanca -> Rabat (90.0 km, Standard) + suivi renforcé + manutention spéciale", t.getDescription());
    }

    @Test
    void laMemeOptionPeutEtreAjouteePlusieursFois() {
        Troncon t = new SuiviRenforce(new SuiviRenforce(casaRabat()));
        assertEquals(21.95, t.calculerCout(2.5), 1e-9);
    }

    @Test
    void leTronconDecoreGardeSesSitesEtSaPolitique() {
        Troncon t = new SuiviRenforce(casaRabat());
        assertEquals(casa, t.getDepart());
        assertEquals(rabat, t.getArrivee());
        t.setPolitique(new TarifExpress()); // Strategy toujours remplacable a travers le decorateur
        assertEquals(25.80 + 3, t.calculerCout(2.5), 1e-9);
    }

    @Test
    void estimerCoutOptionsComprises() {
        Expedition expedition = new Expedition(new Colis("C-001", 2.5));
        expedition.ajouterTroncon(new SuiviRenforce(casaRabat()));
        expedition.ajouterTroncon(new ManutentionSpeciale(new TronconSimple(rabat, kenitra, 45, new TarifExpress())));
        // (15,95 + 3) + (20,40 + 7) = 46,35 DH
        assertEquals(46.35, expedition.estimerCout(), 1e-9);
    }
}

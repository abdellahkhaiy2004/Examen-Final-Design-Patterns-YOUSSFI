package ma.enset.expedition.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Itineraire ordonne et estimation du cout (exemple de la figure 1). */
class ExpeditionItineraireTest {
    private final Site casa = new Site("CAS", "Casablanca", TypeSite.DEPOT);
    private final Site rabat = new Site("RAB", "Rabat", TypeSite.CENTRE_TRI);
    private final Site kenitra = new Site("KEN", "Kénitra", TypeSite.POINT_RELAIS);
    private Expedition expedition;

    @BeforeEach
    void setUp() {
        expedition = new Expedition(new Colis("C-001", 2.5));
    }

    @Test
    void itineraireDeLaFigure1() {
        expedition.ajouterTroncon(new TronconSimple(casa, rabat, 90, new TarifStandard()));
        expedition.ajouterTroncon(new TronconSimple(rabat, kenitra, 45, new TarifExpress()));
        assertTrue(expedition.itineraireValide());
        // 15,95 (standard) + 20,40 (express) = 36,35 DH
        assertEquals(36.35, expedition.estimerCout(), 1e-9);
    }

    @Test
    void tronconNonEnchaineRefuse() {
        expedition.ajouterTroncon(new TronconSimple(casa, rabat, 90, new TarifStandard()));
        Troncon nonEnchaine = new TronconSimple(casa, kenitra, 130, new TarifStandard());
        assertThrows(ItineraireInvalideException.class, () -> expedition.ajouterTroncon(nonEnchaine));
        assertEquals(1, expedition.getItineraire().size());
    }

    @Test
    void estimationImpossibleSansItineraire() {
        assertFalse(expedition.itineraireValide());
        assertThrows(ItineraireInvalideException.class, expedition::estimerCout);
    }

    @Test
    void retirerLeDernierTroncon() {
        expedition.ajouterTroncon(new TronconSimple(casa, rabat, 90, new TarifStandard()));
        expedition.ajouterTroncon(new TronconSimple(rabat, kenitra, 45, new TarifExpress()));
        expedition.retirerDernierTroncon();
        assertEquals(1, expedition.getItineraire().size());
        assertEquals(15.95, expedition.estimerCout(), 1e-9);
    }

    @Test
    void itineraireNonModifiableDeLExterieur() {
        assertThrows(UnsupportedOperationException.class,
                () -> expedition.getItineraire().add(new TronconSimple(casa, rabat, 90, new TarifStandard())));
    }
}

package ma.enset.expedition.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SiteColisTest {

    @Test
    void siteValide() {
        Site s = new Site("CAS", "Casablanca", TypeSite.DEPOT);
        assertEquals("CAS", s.getCode());
        assertEquals(TypeSite.DEPOT, s.getType());
    }

    @Test
    void deuxSitesDeMemeCodeSontEgaux() {
        assertEquals(new Site("RAB", "Rabat", TypeSite.CENTRE_TRI), new Site("RAB", "Rabat centre", TypeSite.CENTRE_TRI));
    }

    @Test
    void siteSansCodeOuSansTypeRefuse() {
        assertThrows(IllegalArgumentException.class, () -> new Site(" ", "Rabat", TypeSite.CENTRE_TRI));
        assertThrows(IllegalArgumentException.class, () -> new Site("RAB", "Rabat", null));
    }

    @Test
    void colisValide() {
        Colis c = new Colis("C-001", 2.5);
        assertEquals(2.5, c.getPoidsKg());
    }

    @Test
    void poidsNulOuNegatifRefuse() {
        assertThrows(IllegalArgumentException.class, () -> new Colis("C-001", 0));
        assertThrows(IllegalArgumentException.class, () -> new Colis("C-001", -1));
        assertThrows(IllegalArgumentException.class, () -> new Colis("C-001", Double.NaN));
    }

    @Test
    void colisSansReferenceRefuse() {
        assertThrows(IllegalArgumentException.class, () -> new Colis("", 1));
    }
}

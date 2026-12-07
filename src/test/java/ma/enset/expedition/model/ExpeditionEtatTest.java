package ma.enset.expedition.model;

import ma.enset.expedition.securite.Role;
import ma.enset.expedition.securite.SecurityContext;
import ma.enset.expedition.securite.Utilisateur;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Contrainte c) : cycle de vie Preparation -> En transit -> Livree (State). */
class ExpeditionEtatTest {
    private final Site casa = new Site("CAS", "Casablanca", TypeSite.DEPOT);
    private final Site rabat = new Site("RAB", "Rabat", TypeSite.CENTRE_TRI);
    private final Site kenitra = new Site("KEN", "Kénitra", TypeSite.POINT_RELAIS);
    private Expedition expedition;

    @AfterEach
    void deconnecter() {
        SecurityContext.deconnecter();
    }

    @BeforeEach
    void setUp() {
        SecurityContext.connecter(new Utilisateur("agent1", Role.AGENT)); // expedier/confirmer exigent le role AGENT
        expedition = new Expedition(new Colis("C-001", 2.5));
    }

    private void itineraireFigure1() {
        expedition.ajouterTroncon(new TronconSimple(casa, rabat, 90, new TarifStandard()));
        expedition.ajouterTroncon(new TronconSimple(rabat, kenitra, 45, new TarifExpress()));
    }

    @Test
    void commenceEnPreparation() {
        assertInstanceOf(EtatPreparation.class, expedition.getEtat());
        assertEquals("Préparation", expedition.getEtat().getNom());
    }

    @Test
    void cycleDeVieComplet() {
        itineraireFigure1();
        expedition.expedier();
        assertEquals("En transit", expedition.getEtat().getNom());
        expedition.confirmerLivraison();
        assertEquals("Livrée", expedition.getEtat().getNom());
    }

    @Test
    void expedierRefuseSiItineraireInvalide() {
        assertThrows(ItineraireInvalideException.class, expedition::expedier);
        assertEquals("Préparation", expedition.getEtat().getNom());
    }

    @Test
    void confirmerLivraisonRefuseeEnPreparation() {
        itineraireFigure1();
        assertThrows(OperationNonAutoriseeException.class, expedition::confirmerLivraison);
        assertEquals("Préparation", expedition.getEtat().getNom());
    }

    @Test
    void itineraireNonModifiableEnTransit() {
        itineraireFigure1();
        expedition.expedier();
        Troncon autre = new TronconSimple(kenitra, casa, 140, new TarifStandard());
        assertThrows(OperationNonAutoriseeException.class, () -> expedition.ajouterTroncon(autre));
        assertThrows(OperationNonAutoriseeException.class, expedition::retirerDernierTroncon);
        assertEquals(2, expedition.getItineraire().size());
        assertEquals("En transit", expedition.getEtat().getNom());
    }

    @Test
    void expedierDeuxFoisRefuse() {
        itineraireFigure1();
        expedition.expedier();
        assertThrows(OperationNonAutoriseeException.class, expedition::expedier);
        assertEquals("En transit", expedition.getEtat().getNom());
    }

    @Test
    void aucuneOperationApresLivraison() {
        itineraireFigure1();
        expedition.expedier();
        expedition.confirmerLivraison();
        assertThrows(OperationNonAutoriseeException.class, expedition::expedier);
        assertThrows(OperationNonAutoriseeException.class, expedition::confirmerLivraison);
        assertThrows(OperationNonAutoriseeException.class, expedition::retirerDernierTroncon);
        assertEquals("Livrée", expedition.getEtat().getNom());
    }

    @Test
    void estimationToujoursDisponibleApresExpedition() {
        itineraireFigure1();
        expedition.expedier();
        assertEquals(36.35, expedition.estimerCout(), 1e-9);
    }
}

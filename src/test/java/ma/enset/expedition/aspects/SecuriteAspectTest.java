package ma.enset.expedition.aspects;

import ma.enset.expedition.model.*;
import ma.enset.expedition.observers.TableauDeBord;
import ma.enset.expedition.securite.AccesRefuseException;
import ma.enset.expedition.securite.Role;
import ma.enset.expedition.securite.SecurityContext;
import ma.enset.expedition.securite.Utilisateur;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Contrainte g) : seul un AGENT peut expedier ou confirmer la livraison (aspect). */
class SecuriteAspectTest {
    private final Site casa = new Site("CAS", "Casablanca", TypeSite.DEPOT);
    private final Site rabat = new Site("RAB", "Rabat", TypeSite.CENTRE_TRI);
    private Expedition expedition;
    private TableauDeBord tableauDeBord;

    @BeforeEach
    void setUp() {
        expedition = new Expedition(new Colis("C-001", 2.5));
        expedition.ajouterTroncon(new TronconSimple(casa, rabat, 90, new TarifStandard()));
        tableauDeBord = new TableauDeBord();
        expedition.abonner(tableauDeBord);
        Journal.vider();
    }

    @AfterEach
    void tearDown() {
        SecurityContext.deconnecter();
    }

    @Test
    void unAgentPeutExpedierEtConfirmer() {
        SecurityContext.connecter(new Utilisateur("agent1", Role.AGENT));
        expedition.expedier();
        expedition.confirmerLivraison();
        assertEquals("Livrée", expedition.getEtat().getNom());
    }

    @Test
    void unClientNePeutPasExpedier() {
        SecurityContext.connecter(new Utilisateur("client1", Role.CLIENT));
        assertThrows(AccesRefuseException.class, expedition::expedier);
        assertEquals("Préparation", expedition.getEtat().getNom());
        assertTrue(tableauDeBord.getEvenements().isEmpty(), "aucune notification pour un appel refusé");
    }

    @Test
    void unClientNePeutPasConfirmerLaLivraison() {
        SecurityContext.connecter(new Utilisateur("agent1", Role.AGENT));
        expedition.expedier();
        SecurityContext.connecter(new Utilisateur("client1", Role.CLIENT));
        assertThrows(AccesRefuseException.class, expedition::confirmerLivraison);
        assertEquals("En transit", expedition.getEtat().getNom());
    }

    @Test
    void utilisateurNonConnecteRefuse() {
        assertThrows(AccesRefuseException.class, expedition::expedier);
        assertEquals("Préparation", expedition.getEtat().getNom());
    }

    @Test
    void lesOperationsNonSensiblesRestentLibres() {
        SecurityContext.connecter(new Utilisateur("client1", Role.CLIENT));
        assertEquals(15.95, expedition.estimerCout(), 1e-9);
        expedition.ajouterTroncon(new TronconSimple(rabat, casa, 90, new TarifStandard()));
        assertEquals(2, expedition.getItineraire().size());
    }

    @Test
    void impossibleDeContournerLAspectEnAppelantLEtatDirectement() {
        SecurityContext.connecter(new Utilisateur("client1", Role.CLIENT));
        assertThrows(AccesRefuseException.class, () -> expedition.getEtat().expedier(expedition));
        assertEquals("Préparation", expedition.getEtat().getNom());
        SecurityContext.connecter(new Utilisateur("agent1", Role.AGENT));
        expedition.expedier();
        SecurityContext.connecter(new Utilisateur("client1", Role.CLIENT));
        assertThrows(AccesRefuseException.class, () -> expedition.getEtat().confirmerLivraison(expedition));
        assertEquals("En transit", expedition.getEtat().getNom());
    }

    @Test
    void lAppelRefuseEstJournaliseCommeException() {
        SecurityContext.connecter(new Utilisateur("client1", Role.CLIENT));
        assertThrows(AccesRefuseException.class, expedition::expedier);
        assertTrue(Journal.getEntrees().stream().anyMatch(e ->
                e.startsWith("[JOURNAL] Expedition.expedier() : exception AccesRefuseException")));
        // la methode n'a pas ete executee : l'etat n'a pas ete consulte
        assertTrue(Journal.getEntrees().stream().noneMatch(e -> e.contains("EtatPreparation.expedier()")));
    }
}

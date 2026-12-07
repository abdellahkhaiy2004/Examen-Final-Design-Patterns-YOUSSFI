package ma.enset.expedition.aspects;

import ma.enset.expedition.model.*;
import ma.enset.expedition.securite.Role;
import ma.enset.expedition.securite.SecurityContext;
import ma.enset.expedition.securite.Utilisateur;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Contrainte f) : journalisation des appels aux methodes du modele (aspect). */
class JournalisationAspectTest {
    private final Site casa = new Site("CAS", "Casablanca", TypeSite.DEPOT);
    private final Site rabat = new Site("RAB", "Rabat", TypeSite.CENTRE_TRI);
    private Expedition expedition;

    @AfterEach
    void deconnecter() {
        SecurityContext.deconnecter();
    }

    @BeforeEach
    void setUp() {
        SecurityContext.connecter(new Utilisateur("agent1", Role.AGENT)); // expedier/confirmer exigent le role AGENT
        expedition = new Expedition(new Colis("C-001", 2.5));
        expedition.ajouterTroncon(new TronconSimple(casa, rabat, 90, new TarifStandard()));
        Journal.vider();
    }

    @Test
    void appelReussiJournaliseAvecSucces() {
        expedition.estimerCout();
        List<String> journal = Journal.getEntrees();
        assertTrue(journal.contains("[JOURNAL] Expedition.estimerCout() : succès"));
        // les methodes appelees en cascade sont aussi journalisees
        assertTrue(journal.contains("[JOURNAL] Expedition.itineraireValide() : succès"));
        assertTrue(journal.contains("[JOURNAL] TarifStandard.calculer() : succès"));
    }

    @Test
    void appelEnEchecJournaliseAvecException() {
        assertThrows(OperationNonAutoriseeException.class, expedition::confirmerLivraison);
        assertTrue(Journal.getEntrees().stream().anyMatch(e ->
                e.startsWith("[JOURNAL] Expedition.confirmerLivraison() : exception OperationNonAutoriseeException")));
    }

    @Test
    void lExceptionEstPropageeSansModification() {
        OperationNonAutoriseeException e = assertThrows(OperationNonAutoriseeException.class, expedition::confirmerLivraison);
        assertEquals("Impossible de confirmer la livraison : l'expédition est à l'état Préparation", e.getMessage());
    }
}

package ma.enset.expedition.model;

import ma.enset.expedition.observers.ServiceInformationClient;
import ma.enset.expedition.observers.TableauDeBord;
import ma.enset.expedition.securite.Role;
import ma.enset.expedition.securite.SecurityContext;
import ma.enset.expedition.securite.Utilisateur;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Contrainte d) : notification des abonnes a chaque changement d'etat reussi (Observer). */
class ExpeditionObserverTest {
    private final Site casa = new Site("CAS", "Casablanca", TypeSite.DEPOT);
    private final Site rabat = new Site("RAB", "Rabat", TypeSite.CENTRE_TRI);
    private Expedition expedition;
    private TableauDeBord tableauDeBord;
    private ServiceInformationClient infoClient;

    @AfterEach
    void deconnecter() {
        SecurityContext.deconnecter();
    }

    @BeforeEach
    void setUp() {
        SecurityContext.connecter(new Utilisateur("agent1", Role.AGENT)); // expedier/confirmer exigent le role AGENT
        expedition = new Expedition(new Colis("C-001", 2.5));
        expedition.ajouterTroncon(new TronconSimple(casa, rabat, 90, new TarifStandard()));
        tableauDeBord = new TableauDeBord();
        infoClient = new ServiceInformationClient();
        expedition.abonner(tableauDeBord);
        expedition.abonner(infoClient);
    }

    @Test
    void tousLesAbonnesSontNotifies() {
        expedition.expedier();
        expedition.confirmerLivraison();
        assertEquals(2, tableauDeBord.getEvenements().size());
        assertEquals("[Tableau de bord] C-001 : Préparation -> En transit", tableauDeBord.getEvenements().get(0));
        assertEquals("[Info client] Votre colis C-001 est maintenant : Livrée", infoClient.getMessages().get(1));
    }

    @Test
    void aucuneNotificationSiLeChangementEchoue() {
        assertThrows(OperationNonAutoriseeException.class, expedition::confirmerLivraison);
        assertTrue(tableauDeBord.getEvenements().isEmpty());
        assertTrue(infoClient.getMessages().isEmpty());
    }

    @Test
    void unComposantDesabonneNestPlusNotifie() {
        expedition.desabonner(infoClient);
        expedition.expedier();
        assertEquals(1, tableauDeBord.getEvenements().size());
        assertTrue(infoClient.getMessages().isEmpty());
    }

    @Test
    void aucuneNotificationPourUneModificationDItineraire() {
        expedition.ajouterTroncon(new TronconSimple(rabat, casa, 90, new TarifStandard()));
        assertTrue(tableauDeBord.getEvenements().isEmpty());
    }

    @Test
    void unObservateurPeutEtreUneLambda() {
        StringBuilder recu = new StringBuilder();
        expedition.abonner((exp, ancien, nouveau) -> recu.append(nouveau.getNom()));
        expedition.expedier();
        assertEquals("En transit", recu.toString());
    }
}

package ma.enset.expedition;

import ma.enset.expedition.aspects.Journal;
import ma.enset.expedition.legacy.AncienCalculateur;
import ma.enset.expedition.model.*;
import ma.enset.expedition.observers.ServiceInformationClient;
import ma.enset.expedition.observers.TableauDeBord;
import ma.enset.expedition.securite.Role;
import ma.enset.expedition.securite.SecurityContext;
import ma.enset.expedition.securite.Utilisateur;

/** Demonstration en console : l'itineraire de la figure 1 de l'enonce. */
public class Main {

    public static void main(String[] args) {
        Journal.setAffichageConsole(false); // le journal est affiche a la fin, pour garder la sortie lisible

        Site casablanca = new Site("CAS", "Casablanca", TypeSite.DEPOT);
        Site rabat = new Site("RAB", "Rabat", TypeSite.CENTRE_TRI);
        Site kenitra = new Site("KEN", "Kénitra", TypeSite.POINT_RELAIS);

        Expedition expedition = new Expedition(new Colis("C-2026-001", 2.5));
        TableauDeBord tableauDeBord = new TableauDeBord();
        ServiceInformationClient infoClient = new ServiceInformationClient();
        expedition.abonner(tableauDeBord);
        expedition.abonner(infoClient);

        titre("1. Itinéraire de la figure 1 (colis de 2,5 kg)");
        Troncon casaRabat = new TronconSimple(casablanca, rabat, 90, new TarifStandard());
        Troncon rabatKenitra = new TronconSimple(rabat, kenitra, 45, new TarifExpress());
        expedition.ajouterTroncon(casaRabat);
        expedition.ajouterTroncon(rabatKenitra);
        afficher(expedition);

        titre("2. Strategy : le tronçon Casablanca -> Rabat passe à l'ancien calculateur (Adapter)");
        casaRabat.setPolitique(new AncienCalculateurAdapter(new AncienCalculateur()));
        afficher(expedition);
        casaRabat.setPolitique(new TarifStandard());

        titre("3. Decorator : options ajoutées dynamiquement");
        expedition.retirerDernierTroncon();
        expedition.retirerDernierTroncon();
        expedition.ajouterTroncon(new SuiviRenforce(casaRabat));
        expedition.ajouterTroncon(new ManutentionSpeciale(new SuiviRenforce(rabatKenitra)));
        afficher(expedition);

        titre("4. Tronçon non enchaîné refusé");
        essayer(() -> expedition.ajouterTroncon(new TronconSimple(casablanca, rabat, 90, new TarifStandard())));

        titre("5. Contrôle d'accès : un CLIENT essaie d'expédier");
        SecurityContext.connecter(new Utilisateur("client.ali", Role.CLIENT));
        essayer(expedition::expedier);
        System.out.println("État : " + expedition.getEtat().getNom());

        titre("6. Un AGENT expédie (State + Observer)");
        SecurityContext.connecter(new Utilisateur("agent.sara", Role.AGENT));
        expedition.expedier();
        System.out.println("État : " + expedition.getEtat().getNom());

        titre("7. Opérations interdites en transit");
        essayer(() -> expedition.ajouterTroncon(new TronconSimple(kenitra, casablanca, 135, new TarifStandard())));
        essayer(expedition::expedier);
        System.out.println("État : " + expedition.getEtat().getNom());

        titre("8. Le service client se désabonne, puis l'agent confirme la livraison");
        expedition.desabonner(infoClient);
        expedition.confirmerLivraison();
        System.out.println("État : " + expedition.getEtat().getNom());
        essayer(expedition::confirmerLivraison);

        titre("9. Journal de l'aspect (extrait : opérations sur l'expédition)");
        Journal.getEntrees().stream()
                .filter(e -> e.contains("Expedition.") && !e.contains(".get"))
                .forEach(System.out::println);
    }

    private static void afficher(Expedition expedition) {
        double poids = expedition.getColis().getPoidsKg();
        for (Troncon t : expedition.getItineraire()) {
            System.out.printf("  %-75s %8.2f DH%n", t.getDescription(), t.calculerCout(poids));
        }
        System.out.printf("  %-75s %8.2f DH%n", "Coût estimé de l'expédition", expedition.estimerCout());
    }

    private static void essayer(Runnable action) {
        try {
            action.run();
            System.out.println("  OK");
        } catch (RuntimeException e) {
            System.out.println("  Refusé : " + e.getClass().getSimpleName() + " - " + e.getMessage());
        }
    }

    private static void titre(String texte) {
        System.out.println();
        System.out.println("=== " + texte);
    }
}

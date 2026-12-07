package ma.enset.expedition.aspects;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

/** Journal des appels, alimente par l'aspect de journalisation (console + memoire + ecouteurs, ex. l'interface). */
public final class Journal {
    private static final List<String> ENTREES = new CopyOnWriteArrayList<>();
    private static final List<Consumer<String>> ECOUTEURS = new CopyOnWriteArrayList<>();
    private static volatile boolean affichageConsole = true;

    private Journal() {
    }

    public static void ajouter(String entree) {
        ENTREES.add(entree);
        if (affichageConsole) System.out.println(entree);
        ECOUTEURS.forEach(ecouteur -> ecouteur.accept(entree));
    }

    public static List<String> getEntrees() {
        return List.copyOf(ENTREES);
    }

    public static void ajouterEcouteur(Consumer<String> ecouteur) {
        ECOUTEURS.add(ecouteur);
    }

    public static void setAffichageConsole(boolean actif) {
        affichageConsole = actif;
    }

    public static void vider() {
        ENTREES.clear();
    }
}

package ma.enset.expedition.ui;

import javafx.application.Platform;
import javafx.embed.swing.SwingFXUtils;
import javafx.scene.Scene;
import javafx.scene.SnapshotParameters;
import javafx.scene.image.WritableImage;
import javafx.scene.transform.Scale;
import javafx.stage.Stage;
import ma.enset.expedition.model.Site;

import javax.imageio.ImageIO;
import java.io.File;
import java.util.concurrent.CountDownLatch;

/**
 * Outil de test : pilote l'interface JavaFX sur un scenario complet et enregistre une capture PNG a chaque etape.
 * Usage : mvn test-compile exec:java -Dexec.classpathScope=test
 *         -Dexec.mainClass=ma.enset.expedition.ui.CaptureEcrans -Dexec.args="dossier/de/sortie"
 */
public class CaptureEcrans {
    private static ExpeditionView vue;
    private static Stage stage;
    private static File dossier;

    public static void main(String[] args) throws Exception {
        dossier = new File(args.length > 0 ? args[0] : "captures");
        dossier.mkdirs();
        CountDownLatch demarrage = new CountDownLatch(1);
        Platform.startup(demarrage::countDown);
        demarrage.await();

        etape(() -> {
            vue = new ExpeditionView();
            stage = new Stage();
            stage.setScene(new Scene(vue.getRacine(), ExpeditionView.LARGEUR, ExpeditionView.HAUTEUR));
            stage.setTitle("Expéditions de colis - Design Patterns");
            stage.show();
        });

        // 1. itineraire de la figure 1
        etape(() -> {
            troncon("Casablanca", "Rabat", "90", ExpeditionView.STANDARD, false, false);
            troncon("Rabat", "Kénitra", "45", ExpeditionView.EXPRESS, false, false);
        });
        capture("q6-1-itineraire-figure1.png");

        // 2. Strategy + Adapter : le premier troncon passe a l'ancien calculateur
        etape(() -> {
            vue.table.getSelectionModel().select(0);
            vue.politique.setValue(ExpeditionView.ANCIEN);
            vue.appliquerPolitique.fire();
        });
        capture("q6-2-strategie-adaptateur.png");

        // 3. Decorator : nouvelle expedition avec options
        etape(() -> {
            vue.nouvelleExpedition.fire();
            troncon("Casablanca", "Rabat", "90", ExpeditionView.STANDARD, true, false);
            troncon("Rabat", "Kénitra", "45", ExpeditionView.EXPRESS, true, true);
            vue.table.getSelectionModel().clearSelection();
        });
        capture("q6-3-options-decorateur.png");

        // 4. troncon non enchaine refuse
        etape(() -> troncon("Casablanca", "Marrakech", "240", ExpeditionView.STANDARD, false, false));
        capture("q6-4-chainage-refuse.png");

        // 5. un CLIENT essaie d'expedier : acces refuse, etat inchange
        etape(() -> {
            vue.utilisateur.getSelectionModel().select(1);
            vue.expedier.fire();
        });
        capture("q6-5-client-refuse.png");

        // 6. un AGENT expedie : En transit, les deux observateurs sont notifies
        etape(() -> {
            vue.utilisateur.getSelectionModel().select(0);
            vue.expedier.fire();
        });
        capture("q6-6-en-transit.png");

        // 7. modification de l'itineraire refusee en transit
        etape(() -> troncon("Kénitra", "Tanger", "200", ExpeditionView.STANDARD, false, false));
        capture("q6-7-transit-modification-refusee.png");

        // 8. le service client se desabonne puis l'agent confirme la livraison
        etape(() -> {
            vue.abonneClient.fire(); // decoche la case : desabonnement
            vue.confirmerLivraison.fire();
        });
        capture("q6-8-livree.png");

        // 9. journal complet de l'aspect
        etape(() -> {
            vue.journalComplet.fire();
        });
        capture("q6-9-journal-complet.png");

        etape(stage::close);
        Platform.exit();
        System.out.println("Captures enregistrées dans " + dossier.getAbsolutePath());
    }

    private static void troncon(String dep, String arr, String km, String politique, boolean suivi, boolean manutention) {
        vue.depart.setValue(site(dep));
        vue.arrivee.setValue(site(arr));
        vue.distance.setText(km);
        vue.politique.setValue(politique);
        vue.suiviRenforce.setSelected(suivi);
        vue.manutentionSpeciale.setSelected(manutention);
        vue.ajouterTroncon.fire();
    }

    private static Site site(String nom) {
        return vue.depart.getItems().stream().filter(s -> s.getNom().equals(nom)).findFirst().orElseThrow();
    }

    private static void etape(Runnable action) throws Exception {
        CountDownLatch fin = new CountDownLatch(1);
        Platform.runLater(() -> {
            try {
                action.run();
            } finally {
                fin.countDown();
            }
        });
        fin.await();
        Thread.sleep(500); // laisse JavaFX faire la mise en page
    }

    private static void capture(String nom) throws Exception {
        etape(() -> {
            try {
                SnapshotParameters parametres = new SnapshotParameters();
                parametres.setTransform(new Scale(1.5, 1.5));
                WritableImage image = stage.getScene().getRoot().snapshot(parametres, null);
                ImageIO.write(SwingFXUtils.fromFXImage(image, null), "png", new File(dossier, nom));
                System.out.println("capture : " + nom);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });
    }
}

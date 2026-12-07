package ma.enset.expedition.ui;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

/** Interface graphique JavaFX de preparation et de suivi d'une expedition. */
public class ExpeditionApp extends Application {

    @Override
    public void start(Stage stage) {
        ExpeditionView vue = new ExpeditionView();
        stage.setScene(new Scene(vue.getRacine(), ExpeditionView.LARGEUR, ExpeditionView.HAUTEUR));
        stage.setTitle("Expéditions de colis - Design Patterns");
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}

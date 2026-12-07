package ma.enset.expedition.ui;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import ma.enset.expedition.aspects.Journal;
import ma.enset.expedition.legacy.AncienCalculateur;
import ma.enset.expedition.model.*;
import ma.enset.expedition.observers.ServiceInformationClient;
import ma.enset.expedition.observers.TableauDeBord;
import ma.enset.expedition.securite.Role;
import ma.enset.expedition.securite.SecurityContext;
import ma.enset.expedition.securite.Utilisateur;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Vue principale : formulaire du colis et des troncons, itineraire avec les couts, etat de l'expedition,
 * notifications des observateurs et journal de l'aspect.
 * Les controles sont accessibles dans le paquetage pour que l'outil de captures puisse piloter l'interface.
 */
public class ExpeditionView {
    static final double LARGEUR = 1600;
    static final double HAUTEUR = 860;

    static final String STANDARD = "Standard";
    static final String EXPRESS = "Express";
    static final String ANCIEN = "Ancien calculateur (adapté)";

    private static final List<Site> SITES = List.of(
            new Site("CAS", "Casablanca", TypeSite.DEPOT),
            new Site("RAB", "Rabat", TypeSite.CENTRE_TRI),
            new Site("KEN", "Kénitra", TypeSite.POINT_RELAIS),
            new Site("MAR", "Marrakech", TypeSite.CENTRE_TRI),
            new Site("TNG", "Tanger", TypeSite.POINT_RELAIS),
            new Site("FES", "Fès", TypeSite.DEPOT));

    /** Operations sur l'expedition affichees par defaut dans le journal. */
    private static final Pattern OPERATIONS = Pattern.compile(
            "Expedition\\.(ajouterTroncon|retirerDernierTroncon|expedier|confirmerLivraison|abonner|desabonner)\\(\\)");

    // ------------------------------------------------------------ modele
    private final TableauDeBord tableauDeBord = new TableauDeBord();
    private final ServiceInformationClient infoClient = new ServiceInformationClient();
    private Expedition expedition;

    // ------------------------------------------------------------ controles
    final ComboBox<Utilisateur> utilisateur = new ComboBox<>();
    final TextField reference = new TextField("C-2026-001");
    final TextField poids = new TextField("2.5");
    final Button nouvelleExpedition = new Button("Nouvelle expédition");

    final ComboBox<Site> depart = new ComboBox<>();
    final ComboBox<Site> arrivee = new ComboBox<>();
    final TextField distance = new TextField("90");
    final ComboBox<String> politique = new ComboBox<>();
    final CheckBox suiviRenforce = new CheckBox("Suivi renforcé (+3 DH)");
    final CheckBox manutentionSpeciale = new CheckBox("Manutention spéciale (+7 DH)");
    final Button ajouterTroncon = new Button("Ajouter le tronçon");
    final Button retirerTroncon = new Button("Retirer le dernier");
    final Button appliquerPolitique = new Button("Changer la politique du tronçon sélectionné");

    final TableView<LigneTroncon> table = new TableView<>();
    final Label colisInfo = new Label();
    final Label total = new Label();
    final Label etat = new Label();
    final Button expedier = new Button("Expédier");
    final Button confirmerLivraison = new Button("Confirmer la livraison");

    final CheckBox abonneTableau = new CheckBox("Abonné");
    final CheckBox abonneClient = new CheckBox("Abonné");
    final ListView<String> notificationsTableau = new ListView<>();
    final ListView<String> notificationsClient = new ListView<>();

    final CheckBox journalComplet = new CheckBox("Afficher tous les appels du modèle");
    final ListView<String> journal = new ListView<>();
    final Label statut = new Label();

    private final ObservableList<String> entreesJournal = FXCollections.observableArrayList();
    private final FilteredList<String> journalFiltre = new FilteredList<>(entreesJournal);
    private final BorderPane racine = new BorderPane();

    public ExpeditionView() {
        initialiserControles();
        construireMiseEnPage();
        Journal.ajouterEcouteur(this::recevoirJournal);
        SecurityContext.connecter(utilisateur.getValue());
        creerExpedition();
        rafraichir();
        afficherSucces("Prêt : ajoutez les tronçons de l'itinéraire.");
    }

    public Parent getRacine() {
        return racine;
    }

    // ------------------------------------------------------------ initialisation

    private void initialiserControles() {
        utilisateur.getItems().addAll(new Utilisateur("agent.sara", Role.AGENT), new Utilisateur("client.ali", Role.CLIENT));
        utilisateur.getSelectionModel().selectFirst();
        utilisateur.setOnAction(e -> {
            SecurityContext.connecter(utilisateur.getValue());
            afficherSucces("Utilisateur connecté : " + utilisateur.getValue());
        });

        depart.getItems().addAll(SITES);
        arrivee.getItems().addAll(SITES);
        depart.getSelectionModel().select(0);
        arrivee.getSelectionModel().select(1);
        politique.getItems().addAll(STANDARD, EXPRESS, ANCIEN);
        politique.getSelectionModel().selectFirst();
        for (Control c : List.of(depart, arrivee, politique, utilisateur, reference, poids, distance)) c.setMaxWidth(Double.MAX_VALUE);

        abonneTableau.setSelected(true);
        abonneClient.setSelected(true);

        nouvelleExpedition.setOnAction(e -> executer(this::creerExpedition, "Nouvelle expédition créée"));
        ajouterTroncon.setOnAction(e -> executer(this::ajouterTroncon, "Tronçon ajouté"));
        retirerTroncon.setOnAction(e -> executer(() -> expedition.retirerDernierTroncon(), "Dernier tronçon retiré"));
        appliquerPolitique.setOnAction(e -> executer(this::appliquerPolitique, "Politique tarifaire remplacée"));
        expedier.setOnAction(e -> executer(() -> expedition.expedier(), "Expédition en transit"));
        confirmerLivraison.setOnAction(e -> executer(() -> expedition.confirmerLivraison(), "Livraison confirmée"));
        abonneTableau.setOnAction(e -> executer(() -> abonnement(abonneTableau, tableauDeBord),
                abonneTableau.isSelected() ? "Tableau de bord abonné" : "Tableau de bord désabonné"));
        abonneClient.setOnAction(e -> executer(() -> abonnement(abonneClient, infoClient),
                abonneClient.isSelected() ? "Service client abonné" : "Service client désabonné"));

        journalComplet.setOnAction(e -> filtrerJournal());
        journal.setItems(journalFiltre);
        filtrerJournal();

        TableColumn<LigneTroncon, Integer> numero = colonne("N°", "numero", 40);
        TableColumn<LigneTroncon, String> dep = colonne("Départ", "depart", 150);
        TableColumn<LigneTroncon, String> arr = colonne("Arrivée", "arrivee", 150);
        TableColumn<LigneTroncon, String> dist = colonne("Distance", "distance", 80);
        TableColumn<LigneTroncon, String> pol = colonne("Politique", "politique", 170);
        TableColumn<LigneTroncon, String> opt = colonne("Options", "options", 210);
        TableColumn<LigneTroncon, String> cout = colonne("Coût", "cout", 90);
        cout.setStyle("-fx-alignment: CENTER-RIGHT; -fx-font-weight: bold;");
        dist.setStyle("-fx-alignment: CENTER-RIGHT;");
        table.getColumns().addAll(List.of(numero, dep, arr, dist, pol, opt, cout));
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        table.setPlaceholder(new Label("Aucun tronçon : l'itinéraire est vide"));
    }

    private <T> TableColumn<LigneTroncon, T> colonne(String titre, String propriete, double largeur) {
        TableColumn<LigneTroncon, T> c = new TableColumn<>(titre);
        c.setCellValueFactory(new PropertyValueFactory<>(propriete));
        c.setPrefWidth(largeur);
        c.setSortable(false);
        return c;
    }

    private void construireMiseEnPage() {
        racine.setStyle("-fx-background-color: #eef2f7; -fx-font-size: 13px;");

        Label titre = new Label("Suivi des expéditions de colis");
        titre.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: white;");
        Label connecte = new Label("Utilisateur connecté :");
        connecte.setStyle("-fx-text-fill: white;");
        utilisateur.setPrefWidth(200);
        Region espace = new Region();
        HBox.setHgrow(espace, Priority.ALWAYS);
        HBox entete = new HBox(12, titre, espace, connecte, utilisateur);
        entete.setAlignment(Pos.CENTER_LEFT);
        entete.setPadding(new Insets(12, 16, 12, 16));
        entete.setStyle("-fx-background-color: #1f3a68;");
        racine.setTop(entete);

        // colonne gauche : colis + troncon
        GridPane formColis = grille();
        formColis.addRow(0, new Label("Référence"), reference);
        formColis.addRow(1, new Label("Poids (kg)"), poids);
        nouvelleExpedition.setMaxWidth(Double.MAX_VALUE);

        GridPane formTroncon = grille();
        formTroncon.addRow(0, new Label("Départ"), depart);
        formTroncon.addRow(1, new Label("Arrivée"), arrivee);
        formTroncon.addRow(2, new Label("Distance (km)"), distance);
        formTroncon.addRow(3, new Label("Politique"), politique);
        ajouterTroncon.setMaxWidth(Double.MAX_VALUE);
        retirerTroncon.setMaxWidth(Double.MAX_VALUE);
        appliquerPolitique.setMaxWidth(Double.MAX_VALUE);
        appliquerPolitique.setWrapText(true);
        ajouterTroncon.setStyle(styleBouton("#2e86c1"));

        VBox gauche = new VBox(12,
                carte("Colis", formColis, nouvelleExpedition),
                carte("Tronçon", formTroncon, new Label("Options :"), suiviRenforce, manutentionSpeciale,
                        ajouterTroncon, retirerTroncon, appliquerPolitique));
        gauche.setPrefWidth(330);
        gauche.setMinWidth(330);

        // centre : itineraire + etat
        total.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");
        colisInfo.setStyle("-fx-text-fill: #555;");
        expedier.setStyle(styleBouton("#1e8449"));
        confirmerLivraison.setStyle(styleBouton("#1f3a68"));
        Region espace2 = new Region();
        HBox.setHgrow(espace2, Priority.ALWAYS);
        HBox resume = new HBox(14, new Label("Coût estimé :"), total, espace2, new Label("État :"), etat);
        resume.setAlignment(Pos.CENTER_LEFT);
        HBox actions = new HBox(10, expedier, confirmerLivraison);
        VBox.setVgrow(table, Priority.ALWAYS);
        VBox centreCarte = carte("Itinéraire", colisInfo, table, resume, actions);
        VBox.setVgrow(centreCarte, Priority.ALWAYS);
        VBox centre = new VBox(centreCarte);

        // droite : observateurs
        notificationsTableau.setPrefHeight(200);
        notificationsClient.setPrefHeight(200);
        VBox droite = new VBox(12,
                carte("Observateur : tableau de bord", abonneTableau, notificationsTableau),
                carte("Observateur : information client", abonneClient, notificationsClient));
        droite.setPrefWidth(330);
        droite.setMinWidth(330);
        retourALaLigne(notificationsTableau);
        retourALaLigne(notificationsClient);

        HBox corps = new HBox(12, gauche, centre, droite);
        HBox.setHgrow(centre, Priority.ALWAYS);
        corps.setPadding(new Insets(12, 12, 0, 12));
        racine.setCenter(corps);

        // bas : journal + statut
        journal.setPrefHeight(150);
        journal.setStyle("-fx-font-family: 'Consolas'; -fx-font-size: 12px;");
        VBox journalCarte = carte("Journal (aspect de journalisation)", journalComplet, journal);
        statut.setMaxWidth(Double.MAX_VALUE);
        statut.setPadding(new Insets(6, 10, 6, 10));
        VBox bas = new VBox(8, journalCarte, statut);
        bas.setPadding(new Insets(12));
        racine.setBottom(bas);
    }

    /** Les notifications longues passent a la ligne au lieu d'etre coupees. */
    private static void retourALaLigne(ListView<String> liste) {
        liste.setCellFactory(l -> new ListCell<>() {
            {
                setWrapText(true);
                prefWidthProperty().bind(l.widthProperty().subtract(24));
            }

            @Override
            protected void updateItem(String item, boolean vide) {
                super.updateItem(item, vide);
                setText(vide ? null : item);
            }
        });
    }

    private static GridPane grille() {
        GridPane g = new GridPane();
        g.setMaxWidth(Double.MAX_VALUE);
        g.setHgap(8);
        g.setVgap(8);
        ColumnConstraints c1 = new ColumnConstraints(100);
        ColumnConstraints c2 = new ColumnConstraints(150, 220, Double.MAX_VALUE);
        c2.setHgrow(Priority.ALWAYS);
        c2.setFillWidth(true);
        g.getColumnConstraints().addAll(c1, c2);
        return g;
    }

    private static VBox carte(String titre, Node... contenu) {
        Label t = new Label(titre);
        t.setStyle("-fx-font-weight: bold; -fx-font-size: 14px; -fx-text-fill: #1f3a68;");
        VBox box = new VBox(8);
        box.getChildren().add(t);
        box.getChildren().addAll(contenu);
        box.setPadding(new Insets(12));
        box.setStyle("-fx-background-color: white; -fx-background-radius: 6; -fx-border-color: #d0d7e2; -fx-border-radius: 6;");
        return box;
    }

    private static String styleBouton(String couleur) {
        return "-fx-background-color: " + couleur + "; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 7 16;";
    }

    // ------------------------------------------------------------ actions

    private void creerExpedition() {
        Expedition nouvelle = new Expedition(new Colis(reference.getText().trim(), lireNombre(poids, "poids")));
        if (abonneTableau.isSelected()) nouvelle.abonner(tableauDeBord);
        if (abonneClient.isSelected()) nouvelle.abonner(infoClient);
        expedition = nouvelle;
        entreesJournal.clear();
        tableauDeBord.getEvenements().clear();
        infoClient.getMessages().clear();
    }

    private void ajouterTroncon() {
        Troncon troncon = new TronconSimple(depart.getValue(), arrivee.getValue(),
                lireNombre(distance, "distance"), creerPolitique(politique.getValue()));
        // Decorator : options ajoutees dynamiquement, cumulables
        if (suiviRenforce.isSelected()) troncon = new SuiviRenforce(troncon);
        if (manutentionSpeciale.isSelected()) troncon = new ManutentionSpeciale(troncon);
        expedition.ajouterTroncon(troncon);
        // le troncon suivant part naturellement de l'arrivee de celui-ci
        depart.setValue(arrivee.getValue());
        suiviRenforce.setSelected(false);
        manutentionSpeciale.setSelected(false);
    }

    private void appliquerPolitique() {
        int index = table.getSelectionModel().getSelectedIndex();
        if (index < 0) throw new IllegalStateException("Sélectionnez d'abord un tronçon dans l'itinéraire");
        // Strategy : la politique du troncon est remplacee sans toucher a son code
        expedition.getItineraire().get(index).setPolitique(creerPolitique(politique.getValue()));
    }

    private void abonnement(CheckBox case_, ExpeditionObserver observateur) {
        if (case_.isSelected()) expedition.abonner(observateur);
        else expedition.desabonner(observateur);
    }

    static PolitiqueTarifaire creerPolitique(String nom) {
        return switch (nom) {
            case EXPRESS -> new TarifExpress();
            case ANCIEN -> new AncienCalculateurAdapter(new AncienCalculateur());
            default -> new TarifStandard();
        };
    }

    private static double lireNombre(TextField champ, String nom) {
        try {
            return Double.parseDouble(champ.getText().trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Valeur invalide pour " + nom + " : " + champ.getText());
        }
    }

    /** Execute une action de l'utilisateur et affiche son issue (les erreurs ne bloquent pas l'interface). */
    private void executer(Runnable action, String succes) {
        int selection = table.getSelectionModel().getSelectedIndex();
        try {
            action.run();
            afficherSucces(succes);
        } catch (RuntimeException e) {
            afficherErreur(e.getClass().getSimpleName() + " : " + e.getMessage());
        }
        rafraichir();
        if (selection >= 0 && selection < table.getItems().size()) table.getSelectionModel().select(selection);
    }

    // ------------------------------------------------------------ affichage

    private void rafraichir() {
        double poidsKg = expedition.getColis().getPoidsKg();
        List<LigneTroncon> lignes = new ArrayList<>();
        int n = 1;
        for (Troncon t : expedition.getItineraire()) {
            lignes.add(new LigneTroncon(n++, t.getDepart().toString(), t.getArrivee().toString(),
                    String.format(Locale.FRANCE, "%.0f km", t.getDistanceKm()), t.getPolitique().getNom(),
                    options(t), dh(t.calculerCout(poidsKg))));
        }
        table.getItems().setAll(lignes);
        colisInfo.setText(expedition.getColis().toString());
        total.setText(expedition.itineraireValide() ? dh(expedition.estimerCout()) : "—");

        String nomEtat = expedition.getEtat().getNom();
        String couleur = switch (nomEtat) {
            case "En transit" -> "#d68910";
            case "Livrée" -> "#1e8449";
            default -> "#2e86c1";
        };
        etat.setText(nomEtat);
        etat.setStyle("-fx-background-color: " + couleur + "; -fx-text-fill: white; -fx-font-weight: bold;"
                + " -fx-padding: 4 12; -fx-background-radius: 12;");

        notificationsTableau.getItems().setAll(tableauDeBord.getEvenements());
        notificationsClient.getItems().setAll(infoClient.getMessages());
    }

    /** Options d'un troncon decore, lues dans sa description ("... + suivi renforcé + ..."). */
    private static String options(Troncon troncon) {
        String[] parties = troncon.getDescription().split(" \\+ ");
        return parties.length <= 1 ? "—" : String.join(", ", Arrays.copyOfRange(parties, 1, parties.length));
    }

    private static String dh(double montant) {
        return String.format(Locale.FRANCE, "%.2f DH", montant);
    }

    private void afficherSucces(String message) {
        statut.setText("✔ " + message);
        statut.setStyle("-fx-background-color: #d5f5e3; -fx-text-fill: #145a32; -fx-background-radius: 4;");
    }

    private void afficherErreur(String message) {
        statut.setText("✖ Refusé : " + message);
        statut.setStyle("-fx-background-color: #fadbd8; -fx-text-fill: #922b21; -fx-background-radius: 4;");
    }

    private void recevoirJournal(String entree) {
        if (Platform.isFxApplicationThread()) {
            entreesJournal.add(entree);
            if (!journal.getItems().isEmpty()) journal.scrollTo(journal.getItems().size() - 1);
        } else {
            Platform.runLater(() -> recevoirJournal(entree));
        }
    }

    private void filtrerJournal() {
        journalFiltre.setPredicate(e -> journalComplet.isSelected() || OPERATIONS.matcher(e).find());
        if (!journal.getItems().isEmpty()) journal.scrollTo(journal.getItems().size() - 1);
    }

    /** Ligne affichee dans la table de l'itineraire. */
    public static class LigneTroncon {
        private final int numero;
        private final String depart, arrivee, distance, politique, options, cout;

        LigneTroncon(int numero, String depart, String arrivee, String distance, String politique, String options, String cout) {
            this.numero = numero;
            this.depart = depart;
            this.arrivee = arrivee;
            this.distance = distance;
            this.politique = politique;
            this.options = options;
            this.cout = cout;
        }

        public int getNumero() { return numero; }
        public String getDepart() { return depart; }
        public String getArrivee() { return arrivee; }
        public String getDistance() { return distance; }
        public String getPolitique() { return politique; }
        public String getOptions() { return options; }
        public String getCout() { return cout; }
    }
}

package edu.pompier.controllers;

import edu.pompier.entities.Pompier;
import edu.pompier.services.PompierService;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.ButtonBar;
import java.util.function.Supplier;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.IOException;
import java.net.URL;
import java.time.LocalDate;
import java.util.List;

public class PompierController {

    // Sidebar
    @FXML private VBox menuLateral;
    @FXML private Button btnPompiers, btnForets, btnCapteurs, btnDonnees, btnAlertes, btnUtilisateurs;

    // Stats
    @FXML private Label lblDisponibles, lblEnMission, lblTotal, lblGardes;

    // Onglets
    @FXML private Button btnTabPompiers, btnTabGardes, btnTabAffectations;

    // Vue Pompiers
    @FXML private VBox vuePompiers;
    @FXML private ListView<Pompier> listView;
    @FXML private TextField tfRecherche;

    // Vue Gardes
    @FXML private VBox vueGardes;
    @FXML private ListView<Pompier> listPompiers;
    @FXML private ListView<GestionGardesController.GardeInfo> listGardes;
    @FXML private Label lblPompierSelectionne, lblTitreForm;
    @FXML private ComboBox<String> cbCreneau;
    @FXML private DatePicker dpDateDebut, dpDateFin;
    @FXML private Button btnSauvegarder;
    @FXML private Label lblErreurGarde;

    // Vue Affectations
    @FXML private VBox vueAffectations;
    @FXML private ComboBox<String> cbAlertes;
    @FXML private Label lblResultatAffectation;
    @FXML private ListView<String[]> listAffectations;
    @FXML private Label lblStatutAffectation;

    // Vue IA Performance
    @FXML private VBox vueIA;
    // Vue Chatbot
    @FXML private VBox vueChatbot;
    @FXML private Button btnTabChatbot;
    @FXML private javafx.scene.control.ScrollPane scrollChat;
    @FXML private VBox vboxMessages;
    @FXML private javafx.scene.control.TextField tfMessageChat;
    @FXML private Button btnTabIA;
    @FXML private ComboBox<String> cbPeriodeIA;
    @FXML private ListView<edu.pompier.services.PerformanceIA.ResultatPerformance> listPerformances;
    @FXML private VBox panneauGagnant;
    @FXML private Label lblGagnantNom;
    @FXML private Label lblGagnantScore;
    @FXML private Label lblGagnantExplication;
    @FXML private Label lblGagnantTitre;

    private boolean menuOuvert = false;
    PompierService service = new PompierService();
    private ObservableList<Pompier> listeTotale = FXCollections.observableArrayList();
    private ObservableList<Pompier> listePompiersGardes = FXCollections.observableArrayList();
    private Pompier pompierSelectionne = null;
    private int gardeIdEnEdition = -1;

    // Stockage des alertes chargées (id → index dans cbAlertes)
    private List<String[]> alertesDisponibles;

    // ── Surveillance automatique des alertes ──
    private edu.pompier.services.AlerteWatcher alerteWatcher;
    private Thread watcherThread;
    // ── Chatbot ──
    private edu.pompier.services.ChatbotService chatbotService;

    // ══════════════════════════════════════════
    //  INITIALIZE
    // ══════════════════════════════════════════
    @FXML
    public void initialize() {

        // ── CellFactory vue Pompiers ──
        listView.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(Pompier p, boolean empty) {
                super.updateItem(p, empty);
                if (empty || p == null) { setGraphic(null); setStyle("-fx-background-color: transparent;"); return; }

                String initiales = p.getNom().substring(0, 1).toUpperCase() + p.getPrenom().substring(0, 1).toUpperCase();
                Label avatar = new Label(initiales);
                avatar.setStyle("-fx-background-color: #1B5E20; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 16; -fx-min-width: 46; -fx-min-height: 46; -fx-background-radius: 50; -fx-alignment: center;");

                Label lblNom = new Label(p.getNom() + " " + p.getPrenom());
                lblNom.setStyle("-fx-font-weight: bold; -fx-font-size: 14; -fx-text-fill: #1B5E20;");
                Label lblEmail = new Label("\u2709  " + p.getEmail());
                lblEmail.setStyle("-fx-text-fill: #2E7D32; -fx-font-size: 12;");
                Label lblTel = new Label("\ud83d\udcde  " + (p.getTelephone() != null ? p.getTelephone() : "-"));
                lblTel.setStyle("-fx-text-fill: #2E7D32; -fx-font-size: 12;");
                Label lblForet = new Label("\uD83C\uDF32  " + (p.getNomForet() != null ? p.getNomForet() : "Aucune foret"));
                lblForet.setStyle("-fx-text-fill: #1B5E20; -fx-font-size: 11; -fx-font-weight: bold;");
                Label lblCertif = new Label("\uD83C\uDF96  " + (p.getNiveauCertification() != null ? p.getNiveauCertification().toUpperCase() : "Aucune"));
                lblCertif.setStyle("-fx-text-fill: #4A148C; -fx-font-size: 11; -fx-font-weight: bold;");
                // ✅ CORRIGÉ : affichage ville / zone du pompier
                String locText = (p.getVille() != null && p.getZoneAdresse() != null)
                        ? "\uD83D\uDCCD  " + p.getVille() + " - " + p.getZoneAdresse()
                        : "\uD83D\uDCCD  Localisation non renseignee";
                Label lblLocalisation = new Label(locText);
                lblLocalisation.setStyle((p.getVille() != null)
                        ? "-fx-text-fill: #0369a1; -fx-font-size: 11; -fx-font-weight: bold;"
                        : "-fx-text-fill: #94a3b8; -fx-font-size: 11; -fx-font-style: italic;");

                boolean aUneGarde = p.getCreneauGarde() != null;
                String gardeTexte = aUneGarde
                        ? "\uD83D\uDD50  " + p.getCreneauGarde().toUpperCase()
                        + (p.getDateGarde() != null ? "  \u2022  " + p.getDateGarde() : "")
                        : "\uD83D\uDD50  Aucune garde";

                Label lblGardeInfo = new Label(gardeTexte);
                lblGardeInfo.setStyle(aUneGarde
                        ? "-fx-text-fill: #92400E; -fx-font-size: 11; -fx-font-weight: bold;"
                        : "-fx-text-fill: #BF360C; -fx-font-size: 11; -fx-font-weight: bold;");

                HBox ligneGarde = new HBox(8, lblGardeInfo);
                ligneGarde.setAlignment(Pos.CENTER_LEFT);

                if (aUneGarde) {
                    Button btnModifGarde = new Button("\u270E Garde");
                    btnModifGarde.setStyle("-fx-background-color: #FFF3E0; -fx-text-fill: #E65100; -fx-background-radius: 6; -fx-font-size: 10; -fx-font-weight: bold; -fx-padding: 3 8; -fx-cursor: hand; -fx-border-color: #FFCC80; -fx-border-radius: 6;");
                    Button btnSuppGarde = new Button("\u2716 Garde");
                    btnSuppGarde.setStyle("-fx-background-color: #FFEBEE; -fx-text-fill: #C62828; -fx-background-radius: 6; -fx-font-size: 10; -fx-font-weight: bold; -fx-padding: 3 8; -fx-cursor: hand; -fx-border-color: #FFCDD2; -fx-border-radius: 6;");
                    btnModifGarde.setOnAction(e -> ouvrirModifGardeDepuisPompier(p));
                    btnSuppGarde.setOnAction(e -> supprimerGardeDepuisPompier(p));
                    ligneGarde.getChildren().addAll(btnModifGarde, btnSuppGarde);
                } else {
                    Button btnAssigner = new Button("+ Assigner garde");
                    btnAssigner.setStyle("-fx-background-color: #E8F5E9; -fx-text-fill: #2E7D32; -fx-background-radius: 6; -fx-font-size: 10; -fx-font-weight: bold; -fx-padding: 3 8; -fx-cursor: hand; -fx-border-color: #A5D6A7; -fx-border-radius: 6;");
                    btnAssigner.setOnAction(e -> {
                        afficherVueGardes();
                        preselectPompierGardes(p);
                    });
                    ligneGarde.getChildren().add(btnAssigner);
                }

                VBox infos = new VBox(3, lblNom, lblEmail, lblTel, lblForet, lblLocalisation, lblCertif, ligneGarde);
                infos.setAlignment(Pos.CENTER_LEFT);
                HBox.setHgrow(infos, Priority.ALWAYS);

                String couleur = "disponible".equals(p.getStatut()) ? "#2E7D32" : "en_mission".equals(p.getStatut()) ? "#E65100" : "#757575";
                Label lblStatut = new Label(p.getStatut().replace("_", " ").toUpperCase());
                lblStatut.setStyle("-fx-background-color: " + couleur + "; -fx-text-fill: white; -fx-background-radius: 12; -fx-padding: 4 10; -fx-font-size: 10; -fx-font-weight: bold;");

                Button btnModifier = new Button("\u270E");
                btnModifier.setStyle("-fx-background-color: #2E7D32; -fx-text-fill: white; -fx-background-radius: 6; -fx-font-size: 14; -fx-padding: 6 12;");
                Button btnSupprimer = new Button("\u2716");
                btnSupprimer.setStyle("-fx-background-color: #C62828; -fx-text-fill: white; -fx-background-radius: 6; -fx-font-size: 14; -fx-padding: 6 12;");

                btnModifier.setOnAction(e -> {
                    try {
                        URL fxmlUrl = getClass().getClassLoader().getResource("ModifierPompier.fxml");
                        FXMLLoader loader = new FXMLLoader(fxmlUrl);
                        Parent root = loader.load();
                        ModifierPompierController controller = loader.getController();
                        controller.setPompier(p);
                        Stage stage = new Stage();
                        stage.setTitle("Modifier un pompier");
                        stage.setScene(new Scene(root));
                        stage.setOnHidden(ev -> chargerListe());
                        stage.show();
                    } catch (IOException ex) { System.out.println(ex.getMessage()); }
                });
                btnSupprimer.setOnAction(e -> {
                    Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
                    confirm.setTitle("Confirmation");
                    confirm.setContentText("Supprimer " + p.getNom() + " " + p.getPrenom() + " ?");
                    confirm.showAndWait().ifPresent(response -> {
                        if (response == ButtonType.OK) { service.deleteEntity(p); chargerListe(); }
                    });
                });

                VBox droite = new VBox(8, lblStatut, new HBox(6, btnModifier, btnSupprimer));
                droite.setAlignment(Pos.CENTER_RIGHT);

                HBox row = new HBox(12, avatar, infos, droite);
                row.setAlignment(Pos.CENTER_LEFT);

                String styleNormal = "-fx-padding: 12 15; -fx-background-color: rgba(220,245,220,0.85); -fx-background-radius: 10; -fx-border-color: #A5D6A7; -fx-border-radius: 10; -fx-border-width: 1;";
                String styleHover  = "-fx-padding: 12 15; -fx-background-color: rgba(200,240,200,0.95); -fx-background-radius: 10; -fx-border-color: #2E7D32; -fx-border-radius: 10; -fx-border-width: 1.5;";
                row.setStyle(styleNormal);
                row.setOnMouseEntered(e -> row.setStyle(styleHover));
                row.setOnMouseExited(e -> row.setStyle(styleNormal));
                setGraphic(row);
                setStyle("-fx-background-color: transparent; -fx-padding: 4 2;");
            }
        });

        // Recherche
        tfRecherche.textProperty().addListener((obs, o, n) -> {
            if (n == null || n.isEmpty()) { listView.setItems(listeTotale); }
            else {
                FilteredList<Pompier> f = new FilteredList<>(listeTotale,
                        p -> p.getNom().toLowerCase().contains(n.toLowerCase())
                                || p.getPrenom().toLowerCase().contains(n.toLowerCase())
                                || p.getEmail().toLowerCase().contains(n.toLowerCase()));
                listView.setItems(f);
            }
        });

        // CellFactory liste pompiers dans vue Gardes
        listPompiers.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(Pompier p, boolean empty) {
                super.updateItem(p, empty);
                if (empty || p == null) { setGraphic(null); setStyle("-fx-background-color: transparent;"); return; }
                Label lblNom = new Label(p.getNom() + " " + p.getPrenom());
                lblNom.setPrefWidth(180);
                lblNom.setStyle("-fx-font-size: 13; -fx-font-weight: bold; -fx-text-fill: #1e293b;");
                Label lblTelLabel = new Label(p.getTelephone() != null ? p.getTelephone() : "-");
                lblTelLabel.setPrefWidth(130);
                lblTelLabel.setStyle("-fx-font-size: 12; -fx-text-fill: #475569;");
                String couleur = switch (p.getStatut() != null ? p.getStatut() : "") {
                    case "disponible" -> "#16a34a"; case "en_mission" -> "#E65100"; default -> "#757575";
                };
                Label lblStatut = new Label(p.getStatut() != null ? p.getStatut().replace("_", " ").toUpperCase() : "-");
                lblStatut.setStyle("-fx-background-color: " + couleur + "; -fx-text-fill: white; -fx-background-radius: 10; -fx-padding: 3 8; -fx-font-size: 10; -fx-font-weight: bold;");
                HBox row = new HBox(0, lblNom, lblTelLabel, lblStatut);
                row.setAlignment(Pos.CENTER_LEFT);
                row.setStyle("-fx-padding: 10 14;");
                String bgNormal = getIndex() % 2 == 0 ? "rgba(255,255,255,0.95)" : "rgba(248,250,252,0.95)";
                setStyle("-fx-background-color: " + bgNormal + "; -fx-border-color: #f1f5f9; -fx-border-width: 0 0 1 0;");
                setOnMouseEntered(e -> setStyle("-fx-background-color: #f0fdf4; -fx-border-color: #bbf7d0; -fx-border-width: 0 0 1 0;"));
                setOnMouseExited(e -> setStyle("-fx-background-color: " + bgNormal + "; -fx-border-color: #f1f5f9; -fx-border-width: 0 0 1 0;"));
                setGraphic(row);
            }
        });

        // Sélection pompier dans vue Gardes
        listPompiers.getSelectionModel().selectedItemProperty().addListener((obs, o, n) -> {
            if (n != null) {
                pompierSelectionne = n;
                lblPompierSelectionne.setText(n.getNom() + " " + n.getPrenom() + "  |  " + (n.getTelephone() != null ? n.getTelephone() : "-"));
                lblErreurGarde.setText("");
            }
        });

        dpDateDebut.valueProperty().addListener((obs, o, n) -> {
            if (n != null && (dpDateFin.getValue() == null || dpDateFin.getValue().isBefore(n))) {
                dpDateFin.setValue(n);
            }
            lblErreurGarde.setText("");
        });
        dpDateFin.valueProperty().addListener((obs, o, n) -> lblErreurGarde.setText(""));

        cbCreneau.setItems(FXCollections.observableArrayList("matin", "apres-midi", "nuit", "24h"));
        dpDateDebut.setValue(LocalDate.now());
        dpDateFin.setValue(LocalDate.now());

        try { chargerListe(); } catch (Exception e) {
            System.out.println("BD non connectee : " + e.getMessage());
            lblDisponibles.setText("0"); lblEnMission.setText("0"); lblTotal.setText("0"); lblGardes.setText("0");
        }

        // ── Charger les alertes annulées en mémoire (anti-réaffectation) ──
        service.chargerAlertesAnnulees();
        // ── Initialiser le chatbot ──
        chatbotService = new edu.pompier.services.ChatbotService();

        // ── Initialiser le ComboBox période IA ──
        if (cbPeriodeIA != null) {
            cbPeriodeIA.setItems(javafx.collections.FXCollections.observableArrayList(
                    "Ce mois-ci", "Cette semaine"));
            cbPeriodeIA.setValue("Ce mois-ci");
        }

        // ── Démarrage de la surveillance automatique des alertes ──
        demarrerSurveillance();
    }

    /**
     * Démarre le thread de surveillance en arrière-plan.
     * Toutes les 5 secondes, il vérifie les alertes non affectées
     * et déclenche l'affectation automatique si besoin.
     */
    private void demarrerSurveillance() {
        alerteWatcher = new edu.pompier.services.AlerteWatcher(service, () -> {
            // Vérifier fins d'interventions → remettre pompiers disponibles
            new edu.pompier.services.PerformanceIA().verifierFinInterventions();
            chargerListe();
            if (listAffectations != null) chargerHistoriqueAffectations();
            if (cbAlertes != null)        chargerAlertesNonAffectees();
        });

        watcherThread = new Thread(alerteWatcher);
        watcherThread.setDaemon(true);  // s'arrête quand la fenêtre se ferme
        watcherThread.setName("AlerteWatcher");
        watcherThread.start();
        System.out.println("[PompierController] Surveillance automatique démarrée.");
    }

    /** Arrête proprement le watcher (appelé si besoin à la fermeture). */
    public void arreterSurveillance() {
        if (alerteWatcher != null) alerteWatcher.arreter();
    }

    // ══════════════════════════════════════════
    //  HELPERS GARDES
    // ══════════════════════════════════════════

    private void preselectPompierGardes(Pompier p) {
        for (Pompier pg : listePompiersGardes) {
            if (pg.getId() == p.getId()) {
                listPompiers.getSelectionModel().select(pg);
                pompierSelectionne = pg;
                lblPompierSelectionne.setText(pg.getNom() + " " + pg.getPrenom() + "  |  " + pg.getTelephone());
                break;
            }
        }
    }

    private void ouvrirModifGardeDepuisPompier(Pompier p) {
        afficherVueGardes();
        List<GestionGardesController.GardeInfo> gardes = service.getAllGardesInfo();
        String dateMin = null, dateMax = null, creneau = null;
        int premierIdGarde = -1;
        for (GestionGardesController.GardeInfo g : gardes) {
            if (g.idPompier == p.getId()) {
                if (premierIdGarde == -1) { premierIdGarde = g.idGarde; creneau = g.creneau; dateMin = g.dateGarde; }
                dateMax = g.dateGarde;
            }
        }
        if (premierIdGarde == -1) return;
        gardeIdEnEdition = premierIdGarde;
        preselectPompierGardes(p);
        cbCreneau.setValue(creneau);
        try { dpDateDebut.setValue(LocalDate.parse(dateMin)); } catch (Exception ex) { dpDateDebut.setValue(LocalDate.now()); }
        try { dpDateFin.setValue(LocalDate.parse(dateMax)); }   catch (Exception ex) { dpDateFin.setValue(LocalDate.now()); }
        lblTitreForm.setText("Modifier la garde");
        btnSauvegarder.setText("Mettre a jour");
        lblErreurGarde.setText("");
    }

    private void supprimerGardeDepuisPompier(Pompier p) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirmation");
        confirm.setContentText("Supprimer toutes les gardes de " + p.getNom() + " " + p.getPrenom() + " ?");
        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                List<GestionGardesController.GardeInfo> gardes = service.getAllGardesInfo();
                for (GestionGardesController.GardeInfo g : gardes) {
                    if (g.idPompier == p.getId()) service.deleteGardeById(g.idGarde);
                }
                chargerListe();
            }
        });
    }

    // ══════════════════════════════════════════
    //  ONGLETS
    // ══════════════════════════════════════════

    @FXML
    public void afficherVuePompiers() {
        vuePompiers.setVisible(true);      vuePompiers.setManaged(true);
        vueGardes.setVisible(false);       vueGardes.setManaged(false);
        vueAffectations.setVisible(false); vueAffectations.setManaged(false);
        if (vueIA != null) { vueIA.setVisible(false); vueIA.setManaged(false); }
        if (vueChatbot != null) { vueChatbot.setVisible(false); vueChatbot.setManaged(false); }
        if (btnTabPompiers != null) btnTabPompiers.setStyle("-fx-background-color:#16a34a;-fx-text-fill:white;-fx-font-size:13;-fx-font-weight:bold;-fx-padding:8 20;-fx-cursor:hand;-fx-effect:dropshadow(gaussian,rgba(22,163,74,0.6),10,0,0,3);-fx-border-color:#15803d;-fx-border-width:1;-fx-background-radius:10 0 0 10;-fx-border-radius:10 0 0 10;");
        if (btnTabGardes != null) btnTabGardes.setStyle("-fx-background-color:rgba(255,255,255,0.10);-fx-text-fill:rgba(255,255,255,0.65);-fx-font-size:13;-fx-font-weight:bold;-fx-padding:8 20;-fx-cursor:hand;-fx-border-color:rgba(255,255,255,0.2);-fx-border-width:1;-fx-background-radius:0;-fx-border-radius:0;");
        if (btnTabAffectations != null) btnTabAffectations.setStyle("-fx-background-color:rgba(255,255,255,0.10);-fx-text-fill:rgba(255,255,255,0.65);-fx-font-size:13;-fx-font-weight:bold;-fx-padding:8 20;-fx-cursor:hand;-fx-border-color:rgba(255,255,255,0.2);-fx-border-width:1;-fx-background-radius:0;-fx-border-radius:0;");
        if (btnTabIA != null) btnTabIA.setStyle("-fx-background-color:rgba(255,255,255,0.10);-fx-text-fill:rgba(255,255,255,0.65);-fx-font-size:13;-fx-font-weight:bold;-fx-padding:8 20;-fx-cursor:hand;-fx-border-color:rgba(255,255,255,0.2);-fx-border-width:1;-fx-background-radius:0;-fx-border-radius:0;");
        if (btnTabChatbot != null) btnTabChatbot.setStyle("-fx-background-color:rgba(255,255,255,0.10);-fx-text-fill:rgba(255,255,255,0.65);-fx-font-size:13;-fx-font-weight:bold;-fx-padding:8 20;-fx-cursor:hand;-fx-border-color:rgba(255,255,255,0.2);-fx-border-width:1;-fx-background-radius:0 10 10 0;-fx-border-radius:0 10 10 0;");
        chargerListe();
    }

    @FXML
    public void afficherVueGardes() {
        vuePompiers.setVisible(false);     vuePompiers.setManaged(false);
        vueGardes.setVisible(true);        vueGardes.setManaged(true);
        vueAffectations.setVisible(false); vueAffectations.setManaged(false);
        if (vueIA != null) { vueIA.setVisible(false); vueIA.setManaged(false); }
        if (vueChatbot != null) { vueChatbot.setVisible(false); vueChatbot.setManaged(false); }
        if (btnTabGardes != null) btnTabGardes.setStyle("-fx-background-color:#16a34a;-fx-text-fill:white;-fx-font-size:13;-fx-font-weight:bold;-fx-padding:8 20;-fx-cursor:hand;-fx-effect:dropshadow(gaussian,rgba(22,163,74,0.6),10,0,0,3);-fx-border-color:#15803d;-fx-border-width:1;-fx-background-radius:0;-fx-border-radius:0;");
        if (btnTabPompiers != null) btnTabPompiers.setStyle("-fx-background-color:rgba(255,255,255,0.10);-fx-text-fill:rgba(255,255,255,0.65);-fx-font-size:13;-fx-font-weight:bold;-fx-padding:8 20;-fx-cursor:hand;-fx-border-color:rgba(255,255,255,0.2);-fx-border-width:1;-fx-background-radius:10 0 0 10;-fx-border-radius:10 0 0 10;");
        if (btnTabAffectations != null) btnTabAffectations.setStyle("-fx-background-color:rgba(255,255,255,0.10);-fx-text-fill:rgba(255,255,255,0.65);-fx-font-size:13;-fx-font-weight:bold;-fx-padding:8 20;-fx-cursor:hand;-fx-border-color:rgba(255,255,255,0.2);-fx-border-width:1;-fx-background-radius:0;-fx-border-radius:0;");
        if (btnTabIA != null) btnTabIA.setStyle("-fx-background-color:rgba(255,255,255,0.10);-fx-text-fill:rgba(255,255,255,0.65);-fx-font-size:13;-fx-font-weight:bold;-fx-padding:8 20;-fx-cursor:hand;-fx-border-color:rgba(255,255,255,0.2);-fx-border-width:1;-fx-background-radius:0;-fx-border-radius:0;");
        if (btnTabChatbot != null) btnTabChatbot.setStyle("-fx-background-color:rgba(255,255,255,0.10);-fx-text-fill:rgba(255,255,255,0.65);-fx-font-size:13;-fx-font-weight:bold;-fx-padding:8 20;-fx-cursor:hand;-fx-border-color:rgba(255,255,255,0.2);-fx-border-width:1;-fx-background-radius:0 10 10 0;-fx-border-radius:0 10 10 0;");
        chargerPompiersGardes();
        chargerGardesListe();
    }

    @FXML
    public void afficherVueAffectations() {
        vuePompiers.setVisible(false);     vuePompiers.setManaged(false);
        vueGardes.setVisible(false);       vueGardes.setManaged(false);
        vueAffectations.setVisible(true);  vueAffectations.setManaged(true);
        if (vueIA != null) { vueIA.setVisible(false); vueIA.setManaged(false); }
        if (vueChatbot != null) { vueChatbot.setVisible(false); vueChatbot.setManaged(false); }
        if (btnTabAffectations != null) btnTabAffectations.setStyle("-fx-background-color:#16a34a;-fx-text-fill:white;-fx-font-size:13;-fx-font-weight:bold;-fx-padding:8 20;-fx-cursor:hand;-fx-effect:dropshadow(gaussian,rgba(22,163,74,0.6),10,0,0,3);-fx-border-color:#15803d;-fx-border-width:1;-fx-background-radius:0;-fx-border-radius:0;");
        if (btnTabPompiers != null) btnTabPompiers.setStyle("-fx-background-color:rgba(255,255,255,0.10);-fx-text-fill:rgba(255,255,255,0.65);-fx-font-size:13;-fx-font-weight:bold;-fx-padding:8 20;-fx-cursor:hand;-fx-border-color:rgba(255,255,255,0.2);-fx-border-width:1;-fx-background-radius:10 0 0 10;-fx-border-radius:10 0 0 10;");
        if (btnTabGardes != null) btnTabGardes.setStyle("-fx-background-color:rgba(255,255,255,0.10);-fx-text-fill:rgba(255,255,255,0.65);-fx-font-size:13;-fx-font-weight:bold;-fx-padding:8 20;-fx-cursor:hand;-fx-border-color:rgba(255,255,255,0.2);-fx-border-width:1;-fx-background-radius:0;-fx-border-radius:0;");
        if (btnTabIA != null) btnTabIA.setStyle("-fx-background-color:rgba(255,255,255,0.10);-fx-text-fill:rgba(255,255,255,0.65);-fx-font-size:13;-fx-font-weight:bold;-fx-padding:8 20;-fx-cursor:hand;-fx-border-color:rgba(255,255,255,0.2);-fx-border-width:1;-fx-background-radius:0;-fx-border-radius:0;");
        if (btnTabChatbot != null) btnTabChatbot.setStyle("-fx-background-color:rgba(255,255,255,0.10);-fx-text-fill:rgba(255,255,255,0.65);-fx-font-size:13;-fx-font-weight:bold;-fx-padding:8 20;-fx-cursor:hand;-fx-border-color:rgba(255,255,255,0.2);-fx-border-width:1;-fx-background-radius:0 10 10 0;-fx-border-radius:0 10 10 0;");
        chargerAlertesNonAffectees();
        chargerHistoriqueAffectations();
    }

    @FXML
    public void afficherVueIA() {
        vuePompiers.setVisible(false);     vuePompiers.setManaged(false);
        vueGardes.setVisible(false);       vueGardes.setManaged(false);
        vueAffectations.setVisible(false); vueAffectations.setManaged(false);
        if (vueIA != null) { vueIA.setVisible(true); vueIA.setManaged(true); }
        if (vueChatbot != null) { vueChatbot.setVisible(false); vueChatbot.setManaged(false); }
        if (btnTabIA != null) btnTabIA.setStyle("-fx-background-color:#16a34a;-fx-text-fill:white;-fx-font-size:13;-fx-font-weight:bold;-fx-padding:8 20;-fx-cursor:hand;-fx-effect:dropshadow(gaussian,rgba(22,163,74,0.6),10,0,0,3);-fx-border-color:#15803d;-fx-border-width:1;-fx-background-radius:0;-fx-border-radius:0;");
        if (btnTabPompiers != null) btnTabPompiers.setStyle("-fx-background-color:rgba(255,255,255,0.10);-fx-text-fill:rgba(255,255,255,0.65);-fx-font-size:13;-fx-font-weight:bold;-fx-padding:8 20;-fx-cursor:hand;-fx-border-color:rgba(255,255,255,0.2);-fx-border-width:1;-fx-background-radius:10 0 0 10;-fx-border-radius:10 0 0 10;");
        if (btnTabGardes != null) btnTabGardes.setStyle("-fx-background-color:rgba(255,255,255,0.10);-fx-text-fill:rgba(255,255,255,0.65);-fx-font-size:13;-fx-font-weight:bold;-fx-padding:8 20;-fx-cursor:hand;-fx-border-color:rgba(255,255,255,0.2);-fx-border-width:1;-fx-background-radius:0;-fx-border-radius:0;");
        if (btnTabAffectations != null) btnTabAffectations.setStyle("-fx-background-color:rgba(255,255,255,0.10);-fx-text-fill:rgba(255,255,255,0.65);-fx-font-size:13;-fx-font-weight:bold;-fx-padding:8 20;-fx-cursor:hand;-fx-border-color:rgba(255,255,255,0.2);-fx-border-width:1;-fx-background-radius:0;-fx-border-radius:0;");
        if (btnTabChatbot != null) btnTabChatbot.setStyle("-fx-background-color:rgba(255,255,255,0.10);-fx-text-fill:rgba(255,255,255,0.65);-fx-font-size:13;-fx-font-weight:bold;-fx-padding:8 20;-fx-cursor:hand;-fx-border-color:rgba(255,255,255,0.2);-fx-border-width:1;-fx-background-radius:0 10 10 0;-fx-border-radius:0 10 10 0;");
        chargerPerformances();
    }

    @FXML
    public void chargerPerformances() {
        if (listPerformances == null) return;
        String periode = (cbPeriodeIA != null && cbPeriodeIA.getValue() != null
                && cbPeriodeIA.getValue().contains("semaine")) ? "semaine" : "mois";

        edu.pompier.services.PerformanceIA ia = new edu.pompier.services.PerformanceIA();
        List<edu.pompier.services.PerformanceIA.ResultatPerformance> resultats = ia.evaluer(periode);

        // Mise à jour labels cachés (compatibilité)
        if (!resultats.isEmpty()) {
            edu.pompier.services.PerformanceIA.ResultatPerformance g = resultats.get(0);
            if (lblGagnantNom   != null) lblGagnantNom.setText(g.prenom + " " + g.nom);
            if (lblGagnantScore != null) lblGagnantScore.setText(String.format("%.1f", g.scoreTotal));
        }

        listPerformances.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(edu.pompier.services.PerformanceIA.ResultatPerformance r, boolean empty) {
                super.updateItem(r, empty);
                setGraphic(null); setText(null);
                if (empty || r == null) { setStyle("-fx-background-color:transparent;"); return; }

                int rang = getIndex();

                // ══════════════════════════════════
                // PODIUM (rangs 0, 1, 2) — rendu SVG
                // ══════════════════════════════════
                if (rang == 0) {
                    // Podium complet : 2ème | 1er | 3ème
                    // Nécessite les 3 premiers résultats
                    edu.pompier.services.PerformanceIA.ResultatPerformance r1 = resultats.get(0);
                    edu.pompier.services.PerformanceIA.ResultatPerformance r2 = resultats.size() > 1 ? resultats.get(1) : null;
                    edu.pompier.services.PerformanceIA.ResultatPerformance r3 = resultats.size() > 2 ? resultats.get(2) : null;

                    VBox podiumContainer = construirePodium(r1, r2, r3);
                    setGraphic(podiumContainer);
                    setStyle("-fx-background-color:transparent;-fx-padding:0;");
                    setPrefHeight(javafx.scene.control.Control.USE_COMPUTED_SIZE);
                    return;
                }
                // Sauter les rangs 1 et 2 (déjà affichés dans le podium)
                if (rang == 1 || rang == 2) {
                    setPrefHeight(0); setMaxHeight(0); setStyle("-fx-background-color:transparent;-fx-padding:0;");
                    return;
                }

                // ══════════════════════════════════
                // En-tête "Autres participants" avant le rang 3
                // ══════════════════════════════════
                if (rang == 3) {
                    Label sep = new Label("  Autres participants");
                    sep.setStyle("-fx-font-size:12;-fx-font-weight:bold;-fx-text-fill:#374151;" +
                            "-fx-background-color:rgba(255,255,255,0.85);-fx-background-radius:8;" +
                            "-fx-padding:8 16;-fx-border-color:#e2e8f0;-fx-border-radius:8;-fx-border-width:1;");
                    VBox wrap = new VBox(sep);
                    wrap.setStyle("-fx-padding:8 0 4 0;");
                    setGraphic(wrap);
                    setStyle("-fx-background-color:transparent;");
                    // PUIS afficher la ligne du rang 3 dans la même cellule
                }

                // ══════════════════════════════════
                // Tableau des autres (rang >= 3)
                // ══════════════════════════════════
                int rangAff = rang + 1; // 1-based
                String scoreBarColor = r.scoreTotal >= 60 ? "#16a34a" : r.scoreTotal >= 40 ? "#0369a1" : "#94a3b8";

                Label lblRangNum = new Label(String.valueOf(rangAff));
                lblRangNum.setStyle("-fx-font-size:13;-fx-font-weight:bold;-fx-text-fill:#64748b;" +
                        "-fx-min-width:28;-fx-alignment:center;");

                String initiales = r.nom.substring(0,1).toUpperCase() + r.prenom.substring(0,1).toUpperCase();
                Label avatar = new Label(initiales);
                avatar.setStyle("-fx-background-color:#e2e8f0;-fx-text-fill:#475569;-fx-font-weight:bold;" +
                        "-fx-font-size:12;-fx-min-width:34;-fx-min-height:34;-fx-background-radius:50;-fx-alignment:center;");

                Label lblNom = new Label(r.prenom + " " + r.nom);
                lblNom.setStyle("-fx-font-size:13;-fx-font-weight:bold;-fx-text-fill:#1e293b;");
                HBox.setHgrow(lblNom, Priority.ALWAYS);

                Label lblMiss = new Label(r.nbMissions + " miss.");
                lblMiss.setStyle("-fx-font-size:10;-fx-background-color:#dbeafe;-fx-text-fill:#1d4ed8;-fx-background-radius:5;-fx-padding:2 6;");
                Label lblTaux = new Label(r.tauxReussite > 0 ? Math.round(r.tauxReussite*100)+"%" : "N/A");
                lblTaux.setStyle("-fx-font-size:10;-fx-background-color:#dcfce7;-fx-text-fill:#166534;-fx-background-radius:5;-fx-padding:2 6;");
                Label lblScore = new Label(String.format("%.0f pts", r.scoreTotal));
                lblScore.setStyle("-fx-font-size:12;-fx-font-weight:bold;-fx-text-fill:" + scoreBarColor + ";");

                HBox row = new HBox(10, lblRangNum, avatar, lblNom, lblMiss, lblTaux, lblScore);
                row.setAlignment(Pos.CENTER_LEFT);
                row.setStyle("-fx-background-color:rgba(255,255,255,0.90);-fx-background-radius:10;" +
                        "-fx-border-color:#e2e8f0;-fx-border-radius:10;-fx-border-width:1;-fx-padding:10 14;");

                VBox wrapper;
                if (rang == 3) {
                    Label sep2 = new Label("  Autres participants");
                    sep2.setStyle("-fx-font-size:12;-fx-font-weight:bold;-fx-text-fill:#374151;");
                    VBox sepBox = new VBox(sep2);
                    sepBox.setStyle("-fx-background-color:rgba(255,255,255,0.7);-fx-background-radius:8;" +
                            "-fx-padding:8 16 4 16;");
                    wrapper = new VBox(6, sepBox, row);
                } else {
                    wrapper = new VBox(row);
                }
                wrapper.setStyle("-fx-padding:2 0;");
                setGraphic(wrapper);
                setStyle("-fx-background-color:transparent;-fx-padding:2 2;");
            }
        });
        listPerformances.setItems(javafx.collections.FXCollections.observableArrayList(resultats));
    }

    /**
     * Construit le podium avec du pur JavaFX (pas de WebView, pas de modules supplémentaires).
     * L'arbre est dessiné avec Canvas, le podium avec des StackPane/VBox colorés.
     */
    private VBox construirePodium(
            edu.pompier.services.PerformanceIA.ResultatPerformance r1,
            edu.pompier.services.PerformanceIA.ResultatPerformance r2,
            edu.pompier.services.PerformanceIA.ResultatPerformance r3) {

        String nom1 = r1.prenom + " " + r1.nom;
        String nom2 = r2 != null ? r2.prenom + " " + r2.nom : "-";
        String nom3 = r3 != null ? r3.prenom + " " + r3.nom : "-";
        String sc1  = String.format("%.0f pts", r1.scoreTotal);
        String sc2  = r2 != null ? String.format("%.0f pts", r2.scoreTotal) : "";
        String sc3  = r3 != null ? String.format("%.0f pts", r3.scoreTotal) : "";

        // ── Arbre Canvas (pur JavaFX, pas de WebView) ──
        javafx.scene.canvas.Canvas arbre = new javafx.scene.canvas.Canvas(60, 80);
        javafx.scene.canvas.GraphicsContext gc = arbre.getGraphicsContext2D();
        // Tronc
        gc.setFill(javafx.scene.paint.Color.web("#7c4a14"));
        gc.fillRoundRect(24, 58, 12, 22, 4, 4);
        // Couches de feuilles (triangles empilés)
        gc.setFill(javafx.scene.paint.Color.web("#15803d"));
        gc.fillPolygon(new double[]{30,50,10}, new double[]{2,30,30}, 3);
        gc.setFill(javafx.scene.paint.Color.web("#16a34a"));
        gc.fillPolygon(new double[]{30,54,6}, new double[]{16,46,46}, 3);
        gc.setFill(javafx.scene.paint.Color.web("#22c55e"));
        gc.fillPolygon(new double[]{30,56,4}, new double[]{30,60,60}, 3);
        // Reflet clair
        gc.setFill(javafx.scene.paint.Color.web("#4ade80"));
        gc.setGlobalAlpha(0.4);
        gc.fillPolygon(new double[]{30,40,30}, new double[]{6,24,24}, 3);
        gc.setGlobalAlpha(1.0);

        // ── Blocs podium (pur JavaFX) ──
        // Bloc 2ème — hauteur 90, vert moyen
        VBox bloc2 = creerBlocPodium("2", "#4ade80", "#16a34a", 100, 90);
        // Bloc 1er — hauteur 120, vert foncé
        VBox bloc1 = creerBlocPodium("1", "#16a34a", "#15803d", 100, 120);
        // Bloc 3ème — hauteur 65, vert clair
        VBox bloc3 = creerBlocPodium("3", "#86efac", "#4ade80", 100, 65);

        // ── Colonnes noms + blocs ──
        // Colonne 2ème
        VBox col2Top = buildPodiumName(nom2, sc2, "🥈", "#15803d", 100);
        VBox col2 = new VBox(0, col2Top, bloc2);
        col2.setAlignment(Pos.BOTTOM_CENTER);
        col2.setPrefWidth(100);

        // Colonne 1er (avec arbre au-dessus)
        VBox col1Top = buildPodiumName(nom1, sc1, "★", "#854d0e", 100);
        VBox arbreBox = new VBox(arbre);
        arbreBox.setAlignment(Pos.CENTER);
        VBox col1 = new VBox(2, arbreBox, col1Top, bloc1);
        col1.setAlignment(Pos.BOTTOM_CENTER);
        col1.setPrefWidth(100);

        // Colonne 3ème
        VBox col3Top = buildPodiumName(nom3, sc3, "🥉", "#475569", 100);
        VBox col3 = new VBox(0, col3Top, bloc3);
        col3.setAlignment(Pos.BOTTOM_CENTER);
        col3.setPrefWidth(100);

        // ── Assemblage horizontal ──
        HBox podiumRow = new HBox(6, col2, col1, col3);
        podiumRow.setAlignment(Pos.BOTTOM_CENTER);

        VBox podiumBox = new VBox(8, podiumRow);
        podiumBox.setAlignment(Pos.CENTER);
        podiumBox.setStyle(
                "-fx-background-color:rgba(255,255,255,0.92);" +
                        "-fx-background-radius:18;" +
                        "-fx-border-color:#86efac;" +
                        "-fx-border-radius:18;" +
                        "-fx-border-width:2;" +
                        "-fx-padding:18 24 0 24;" +
                        "-fx-effect:dropshadow(gaussian,rgba(22,163,74,0.3),18,0,0,6);");

        // Explication du gagnant
        Label lblExpl = new Label(r1.explication);
        lblExpl.setStyle(
                "-fx-font-size:11;-fx-text-fill:#166534;-fx-wrap-text:true;" +
                        "-fx-font-style:italic;-fx-background-color:#f0fdf4;" +
                        "-fx-background-radius:8;-fx-padding:8 14;" +
                        "-fx-border-color:#bbf7d0;-fx-border-radius:8;-fx-border-width:1;");
        lblExpl.setWrapText(true);

        VBox container = new VBox(10, podiumBox, lblExpl);
        container.setStyle("-fx-padding:4 2 8 2;");
        return container;
    }

    /**
     * Crée un bloc de podium coloré avec le numéro de rang.
     * Utilise uniquement VBox + StackPane (pas de CSS externe).
     */
    private VBox creerBlocPodium(String rang, String couleurPrincipale, String couleurBarre, double largeur, double hauteur) {
        // Barre du haut (couleur foncée)
        javafx.scene.layout.HBox barre = new javafx.scene.layout.HBox();
        barre.setPrefHeight(10);
        barre.setPrefWidth(largeur);
        barre.setStyle("-fx-background-color:" + couleurBarre + ";-fx-background-radius:8 8 0 0;");

        // Corps principal
        Label lblRang = new Label(rang);
        lblRang.setStyle("-fx-font-size:32;-fx-font-weight:bold;-fx-text-fill:white;");

        javafx.scene.layout.StackPane corps = new javafx.scene.layout.StackPane(lblRang);
        corps.setPrefWidth(largeur);
        corps.setPrefHeight(hauteur - 10);
        corps.setStyle("-fx-background-color:" + couleurPrincipale + ";-fx-background-radius:0 0 8 8;");

        VBox bloc = new VBox(0, barre, corps);
        bloc.setPrefWidth(largeur);
        bloc.setPrefHeight(hauteur);
        return bloc;
    }

    private VBox buildPodiumName(String nom, String score, String icon, String color, double width) {
        Label lblIcon = new Label(icon);
        lblIcon.setStyle("-fx-font-size:18;");
        lblIcon.setAlignment(Pos.CENTER);

        Label lblNom = new Label(nom);
        lblNom.setStyle("-fx-font-size:12;-fx-font-weight:bold;-fx-text-fill:#0f172a;");
        lblNom.setWrapText(true);
        lblNom.setMaxWidth(width);
        lblNom.setAlignment(Pos.CENTER);

        Label lblScore = new Label(score);
        lblScore.setStyle("-fx-font-size:10;-fx-font-weight:bold;-fx-text-fill:" + color + ";" +
                "-fx-background-color:#f0fdf4;-fx-background-radius:5;-fx-padding:1 6;");

        VBox box = new VBox(2, lblIcon, lblNom, lblScore);
        box.setAlignment(Pos.CENTER);
        box.setPrefWidth(width);
        box.setMaxWidth(width);
        box.setStyle("-fx-padding:0 4 6 4;");
        return box;
    }


    @FXML
    public void afficherVueChatbot() {
        vuePompiers.setVisible(false);     vuePompiers.setManaged(false);
        vueGardes.setVisible(false);       vueGardes.setManaged(false);
        vueAffectations.setVisible(false); vueAffectations.setManaged(false);
        if (vueIA != null) { vueIA.setVisible(false); vueIA.setManaged(false); }
        vueChatbot.setVisible(true);       vueChatbot.setManaged(true);
        if (btnTabChatbot != null) btnTabChatbot.setStyle("-fx-background-color:#16a34a;-fx-text-fill:white;-fx-font-size:13;-fx-font-weight:bold;-fx-padding:8 20;-fx-cursor:hand;-fx-effect:dropshadow(gaussian,rgba(22,163,74,0.6),10,0,0,3);-fx-border-color:#15803d;-fx-border-width:1;-fx-background-radius:0 10 10 0;-fx-border-radius:0 10 10 0;");
        if (btnTabPompiers != null) btnTabPompiers.setStyle("-fx-background-color:rgba(255,255,255,0.10);-fx-text-fill:rgba(255,255,255,0.65);-fx-font-size:13;-fx-font-weight:bold;-fx-padding:8 20;-fx-cursor:hand;-fx-border-color:rgba(255,255,255,0.2);-fx-border-width:1;-fx-background-radius:10 0 0 10;-fx-border-radius:10 0 0 10;");
        if (btnTabGardes != null) btnTabGardes.setStyle("-fx-background-color:rgba(255,255,255,0.10);-fx-text-fill:rgba(255,255,255,0.65);-fx-font-size:13;-fx-font-weight:bold;-fx-padding:8 20;-fx-cursor:hand;-fx-border-color:rgba(255,255,255,0.2);-fx-border-width:1;-fx-background-radius:0;-fx-border-radius:0;");
        if (btnTabAffectations != null) btnTabAffectations.setStyle("-fx-background-color:rgba(255,255,255,0.10);-fx-text-fill:rgba(255,255,255,0.65);-fx-font-size:13;-fx-font-weight:bold;-fx-padding:8 20;-fx-cursor:hand;-fx-border-color:rgba(255,255,255,0.2);-fx-border-width:1;-fx-background-radius:0;-fx-border-radius:0;");
        if (btnTabIA != null) btnTabIA.setStyle("-fx-background-color:rgba(255,255,255,0.10);-fx-text-fill:rgba(255,255,255,0.65);-fx-font-size:13;-fx-font-weight:bold;-fx-padding:8 20;-fx-cursor:hand;-fx-border-color:rgba(255,255,255,0.2);-fx-border-width:1;-fx-background-radius:0;-fx-border-radius:0;");
        // Message d        // Message d'accueil si premiere ouverture
        if (vboxMessages != null && vboxMessages.getChildren().isEmpty()) {
            ajouterBulleBot(
                    "Bonjour ! Je suis l'assistant IA de ForestGuard.\n\n" +
                            "Vous pouvez me poser n'importe quelle question : sur vos pompiers, " +
                            "les incendies, les interventions, les performances... ou meme des questions " +
                            "generales sur la gestion des incendies, la securite forestiere, ou autre chose.\n\n" +
                            "Je suis la pour vous aider !"
            );
        }
    }

    @FXML
    public void envoyerMessageChat() {
        if (tfMessageChat == null || tfMessageChat.getText().isBlank()) return;
        String question = tfMessageChat.getText().trim();
        tfMessageChat.clear();

        // Bulle utilisateur
        ajouterBulleUtilisateur(question);

        // Bulle "en cours..."
        javafx.scene.control.Label lblTyping = new javafx.scene.control.Label("...");
        lblTyping.setStyle("-fx-background-color:#e2e8f0;-fx-background-radius:12 12 12 2;" +
                "-fx-padding:10 14;-fx-font-size:13;-fx-text-fill:#64748b;");
        javafx.scene.layout.HBox typingBox = new javafx.scene.layout.HBox(lblTyping);
        typingBox.setAlignment(Pos.CENTER_LEFT);
        typingBox.setStyle("-fx-padding:2 60 2 8;");
        if (vboxMessages != null) vboxMessages.getChildren().add(typingBox);
        scrollToBottom();

        // Appel API dans un thread séparé
        Thread t = new Thread(() -> {
            String reponse = chatbotService.envoyerMessage(question);
            javafx.application.Platform.runLater(() -> {
                if (vboxMessages != null) vboxMessages.getChildren().remove(typingBox);
                ajouterBulleBot(reponse);
            });
        });
        t.setDaemon(true);
        t.start();
    }

    /** Bulle utilisateur — droite, vert brillant */
    private void ajouterBulleUtilisateur(String texte) {
        if (vboxMessages == null) return;
        javafx.scene.control.Label lbl = new javafx.scene.control.Label(texte);
        lbl.setWrapText(true);
        lbl.setMaxWidth(380);
        lbl.setStyle(
                "-fx-background-color:linear-gradient(to bottom right,#16a34a,#15803d);" +
                        "-fx-text-fill:white;" +
                        "-fx-background-radius:18 18 4 18;" +
                        "-fx-padding:11 16;" +
                        "-fx-font-size:13;" +
                        "-fx-effect:dropshadow(gaussian,rgba(22,163,74,0.5),10,0,0,3);" +
                        "-fx-border-color:rgba(134,239,172,0.4);-fx-border-radius:18 18 4 18;-fx-border-width:1;");
        javafx.scene.layout.HBox box = new javafx.scene.layout.HBox(lbl);
        box.setAlignment(Pos.CENTER_RIGHT);
        box.setStyle("-fx-padding:2 4 2 80;");
        vboxMessages.getChildren().add(box);
        scrollToBottom();
    }

    /** Bulle bot — gauche, sombre translucide avec bordure verte */
    private void ajouterBulleBot(String texte) {
        if (vboxMessages == null) return;
        // Avatar feuille
        javafx.scene.layout.StackPane avatarBox = new javafx.scene.layout.StackPane();
        avatarBox.setMinWidth(36); avatarBox.setMinHeight(36);
        avatarBox.setMaxWidth(36); avatarBox.setMaxHeight(36);
        avatarBox.setStyle(
                "-fx-background-color:linear-gradient(to bottom,#16a34a,#14532d);" +
                        "-fx-background-radius:50;" +
                        "-fx-effect:dropshadow(gaussian,rgba(74,222,128,0.6),8,0,0,2);" +
                        "-fx-border-color:rgba(74,222,128,0.5);-fx-border-radius:50;-fx-border-width:1.5;");
        javafx.scene.control.Label iconLbl = new javafx.scene.control.Label("FG");
        iconLbl.setStyle("-fx-font-size:11;-fx-font-weight:bold;-fx-text-fill:#bbf7d0;");
        avatarBox.getChildren().add(iconLbl);

        javafx.scene.control.Label lbl = new javafx.scene.control.Label(texte);
        lbl.setWrapText(true);
        lbl.setMaxWidth(440);
        lbl.setStyle(
                "-fx-background-color:rgba(20,83,45,0.7);" +
                        "-fx-text-fill:#dcfce7;" +
                        "-fx-background-radius:4 18 18 18;" +
                        "-fx-padding:12 16;" +
                        "-fx-font-size:13;" +
                        "-fx-border-color:rgba(74,222,128,0.3);" +
                        "-fx-border-radius:4 18 18 18;" +
                        "-fx-border-width:1;" +
                        "-fx-effect:dropshadow(gaussian,rgba(0,0,0,0.3),8,0,0,2);");
        javafx.scene.layout.HBox box = new javafx.scene.layout.HBox(10, avatarBox, lbl);
        box.setAlignment(Pos.CENTER_LEFT);
        box.setStyle("-fx-padding:2 80 2 4;");
        vboxMessages.getChildren().add(box);
        scrollToBottom();
    }

    private void scrollToBottom() {
        if (scrollChat != null) {
            javafx.application.Platform.runLater(() -> scrollChat.setVvalue(1.0));
        }
    }

    @FXML public void envoyerSuggestion1() { envoyerSuggestion("Qui sont les pompiers disponibles maintenant ?"); }
    @FXML public void envoyerSuggestion2() { envoyerSuggestion("Qui est le meilleur pompier du mois ?"); }
    @FXML public void envoyerSuggestion3() { envoyerSuggestion("Quelles sont les alertes recentes ?"); }

    private void envoyerSuggestion(String texte) {
        if (tfMessageChat != null) {
            tfMessageChat.setText(texte);
            envoyerMessageChat();
        }
    }

    @FXML public void ouvrirGestionGardes() { afficherVueGardes(); }

    // ══════════════════════════════════════════
    //  FORMULAIRE GARDE
    // ══════════════════════════════════════════

    @FXML
    public void sauvegarderGarde() {
        lblErreurGarde.setText("");
        if (pompierSelectionne == null) { lblErreurGarde.setText("Veuillez selectionner un pompier dans la liste de gauche."); return; }
        if (cbCreneau.getValue() == null) { lblErreurGarde.setText("Veuillez choisir un creneau."); return; }
        if (dpDateDebut.getValue() == null || dpDateFin.getValue() == null) { lblErreurGarde.setText("Veuillez choisir une date de debut et de fin."); return; }

        LocalDate debut = dpDateDebut.getValue();
        LocalDate fin   = dpDateFin.getValue();
        if (fin.isBefore(debut)) { lblErreurGarde.setText("La date de fin doit etre apres ou egale a la date de debut."); dpDateFin.setValue(debut); return; }

        String creneau   = cbCreneau.getValue();
        String dateDebut = debut.toString();
        String dateFin   = fin.toString();

        if (service.gardeConflitExiste(pompierSelectionne.getId(), creneau, dateDebut, dateFin, gardeIdEnEdition)) {
            lblErreurGarde.setText("Ce pompier a deja une garde \"" + creneau + "\" sur cette periode. Conflit detecte.");
            return;
        }

        if (gardeIdEnEdition == -1) {
            service.addGardePeriode(pompierSelectionne.getId(), creneau, dateDebut, dateFin);
        } else {
            service.deleteGardesByPompierCreneau(pompierSelectionne.getId(), creneau);
            service.addGardePeriode(pompierSelectionne.getId(), creneau, dateDebut, dateFin);
        }

        annulerEdition();
        chargerGardesListe();
        chargerListe();
    }

    @FXML
    public void annulerEdition() {
        gardeIdEnEdition = -1;
        pompierSelectionne = null;
        listPompiers.getSelectionModel().clearSelection();
        cbCreneau.setValue(null);
        dpDateDebut.setValue(LocalDate.now());
        dpDateFin.setValue(LocalDate.now());
        lblTitreForm.setText("Nouvelle Garde");
        lblPompierSelectionne.setText("Aucun pompier selectionne");
        btnSauvegarder.setText("Enregistrer");
        lblErreurGarde.setText("");
    }

    // ══════════════════════════════════════════
    //  AFFECTATION AUTOMATIQUE
    // ══════════════════════════════════════════

    /** Charge les alertes non encore affectées - met à jour le badge uniquement */
    private void chargerAlertesNonAffectees() {
        alertesDisponibles = service.getAlertesNonAffectees();
        if (lblStatutAffectation == null) return;
        if (alertesDisponibles.isEmpty()) {
            lblStatutAffectation.setText("Aucune alerte en attente");
            lblStatutAffectation.setStyle("-fx-background-color:#e2e8f0;-fx-text-fill:#64748b;-fx-background-radius:8;-fx-padding:4 10;-fx-font-weight:bold;");
        } else {
            lblStatutAffectation.setText(alertesDisponibles.size() + " alerte(s) en attente");
            lblStatutAffectation.setStyle("-fx-background-color:#fee2e2;-fx-text-fill:#dc2626;-fx-background-radius:8;-fx-padding:4 10;-fx-font-weight:bold;");
        }
    }

    /**
     * Ouvre un dialogue pour affecter manuellement un pompier à une alerte existante.
     * Appelé par le bouton "+ Affecter un autre pompier" dans chaque ligne du tableau.
     */
    private void ouvrirDialogueAffectationManuelle(String idAlerte, String nomLieu, String localisation) {
        List<edu.pompier.entities.Pompier> tous = service.getPompiersDisponiblesPourAffectation();
        if (tous.isEmpty()) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Aucun pompier disponible");
            alert.setContentText("Tous les pompiers sont actuellement en mission ou inactifs.");
            alert.showAndWait();
            return;
        }

        // ── Tri : même région en premier, puis par niveau décroissant ──
        java.util.List<edu.pompier.entities.Pompier> memeRegion = new java.util.ArrayList<>();
        java.util.List<edu.pompier.entities.Pompier> autreRegion = new java.util.ArrayList<>();
        // Extraire le gouvernorat depuis le nomLieu (ex: "Mateur, Bizerte" → "Bizerte")
        String gouvernorat = nomLieu.contains(",") ? nomLieu.split(",")[1].trim().toLowerCase() : nomLieu.toLowerCase();
        for (edu.pompier.entities.Pompier p : tous) {
            String villeP = p.getVille() != null ? p.getVille().toLowerCase() : "";
            String foretP = p.getNomForet() != null ? p.getNomForet().toLowerCase() : "";
            if (villeP.contains(gouvernorat) || foretP.contains(gouvernorat)
                    || gouvernorat.contains(villeP) && !villeP.isEmpty())
                memeRegion.add(p);
            else
                autreRegion.add(p);
        }
        // Tri par niveau dans chaque groupe
        java.util.Comparator<edu.pompier.entities.Pompier> parNiveau = (a, b) -> {
            int nA = niveauScore(a.getNiveauCertification());
            int nB = niveauScore(b.getNiveauCertification());
            return Integer.compare(nB, nA); // décroissant
        };
        memeRegion.sort(parNiveau);
        autreRegion.sort(parNiveau);

        java.util.List<edu.pompier.entities.Pompier> ordonnes = new java.util.ArrayList<>(memeRegion);
        ordonnes.addAll(autreRegion);

        // ── Dialogue stylisé ──
        Dialog<edu.pompier.entities.Pompier> dialog = new Dialog<>();
        dialog.setTitle("Affecter un pompier supplémentaire");

        ButtonType btnAffecter = new ButtonType("✔  Affecter", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnAffecter, ButtonType.CANCEL);

        // En-tête custom
        VBox header = new VBox(4);
        header.setStyle("-fx-background-color:linear-gradient(to right,#dc2626,#991b1b);-fx-padding:16 20;");
        Label hTitre = new Label("🚒  Affecter un pompier supplémentaire");
        hTitre.setStyle("-fx-font-size:15;-fx-font-weight:bold;-fx-text-fill:white;");
        Label hSub   = new Label("🔥  Alerte : " + nomLieu);
        hSub.setStyle("-fx-font-size:12;-fx-text-fill:rgba(255,255,255,0.85);");
        header.getChildren().addAll(hTitre, hSub);
        dialog.getDialogPane().setHeader(header);

        // Barre de recherche
        javafx.scene.control.TextField tfSearch = new javafx.scene.control.TextField();
        tfSearch.setPromptText("🔍  Rechercher un pompier...");
        tfSearch.setStyle("-fx-padding:9 14;-fx-font-size:12;-fx-background-radius:10;-fx-border-radius:10;" +
                "-fx-border-color:#e2e8f0;-fx-background-color:#f8fafc;");

        // Séparateur région
        Label lblSepRegion = new Label("  📍 Même région — prioritaires");
        lblSepRegion.setStyle("-fx-font-size:10;-fx-font-weight:bold;-fx-text-fill:#dc2626;" +
                "-fx-background-color:#fee2e2;-fx-background-radius:6;-fx-padding:4 12;");
        Label lblSepAutre  = new Label("  🗺 Autres régions");
        lblSepAutre.setStyle("-fx-font-size:10;-fx-font-weight:bold;-fx-text-fill:#64748b;" +
                "-fx-background-color:#f1f5f9;-fx-background-radius:6;-fx-padding:4 12;");
        lblSepAutre.setVisible(!autreRegion.isEmpty());
        lblSepAutre.setManaged(!autreRegion.isEmpty());

        // ListView
        ListView<Object> listChoix = new ListView<>(); // Object = Pompier | String (séparateur)
        listChoix.setPrefSize(480, 300);
        java.util.function.Supplier<Void> remplirListe = () -> {
            listChoix.getItems().clear();
            String q = tfSearch.getText().toLowerCase().trim();
            java.util.List<edu.pompier.entities.Pompier> filtreRegion = memeRegion.stream()
                    .filter(p -> q.isBlank() || (p.getNom()+" "+p.getPrenom()).toLowerCase().contains(q))
                    .toList();
            java.util.List<edu.pompier.entities.Pompier> filtreAutre = autreRegion.stream()
                    .filter(p -> q.isBlank() || (p.getNom()+" "+p.getPrenom()).toLowerCase().contains(q))
                    .toList();
            if (!filtreRegion.isEmpty()) {
                listChoix.getItems().add("SEP_REGION");
                listChoix.getItems().addAll(filtreRegion);
            }
            if (!filtreAutre.isEmpty()) {
                listChoix.getItems().add("SEP_AUTRE");
                listChoix.getItems().addAll(filtreAutre);
            }
            return null;
        };
        remplirListe.get();
        tfSearch.textProperty().addListener((obs, o, n) -> remplirListe.get());

        listChoix.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(Object item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(null); setText(null);
                if (empty || item == null) { setStyle("-fx-background-color:transparent;"); return; }

                // Séparateurs
                if ("SEP_REGION".equals(item)) {
                    Label sep = new Label("  📍  Même région — prioritaires");
                    sep.setStyle("-fx-font-size:10;-fx-font-weight:bold;-fx-text-fill:#991b1b;");
                    HBox box = new HBox(sep);
                    box.setStyle("-fx-background-color:#fee2e2;-fx-padding:5 12;");
                    setGraphic(box);
                    setStyle("-fx-background-color:transparent;-fx-padding:0;");
                    setMouseTransparent(true);
                    return;
                }
                if ("SEP_AUTRE".equals(item)) {
                    Label sep = new Label("  🗺  Autres régions");
                    sep.setStyle("-fx-font-size:10;-fx-font-weight:bold;-fx-text-fill:#475569;");
                    HBox box = new HBox(sep);
                    box.setStyle("-fx-background-color:#f1f5f9;-fx-padding:5 12;");
                    setGraphic(box);
                    setStyle("-fx-background-color:transparent;-fx-padding:0;");
                    setMouseTransparent(true);
                    return;
                }

                // Carte pompier
                edu.pompier.entities.Pompier p = (edu.pompier.entities.Pompier) item;
                boolean estRegion = memeRegion.contains(p);
                String certif = p.getNiveauCertification() != null ? p.getNiveauCertification().toUpperCase() : "N/A";
                String loc    = p.getVille() != null ? p.getVille() + (p.getZoneAdresse() != null ? " — " + p.getZoneAdresse() : "") : "Localisation inconnue";

                // Avatar initiales
                String init = p.getNom().substring(0,1).toUpperCase() + p.getPrenom().substring(0,1).toUpperCase();
                Label avatar = new Label(init);
                avatar.setStyle("-fx-background-color:" + (estRegion ? "#dc2626" : "#475569") + ";-fx-text-fill:white;" +
                        "-fx-font-weight:bold;-fx-font-size:13;-fx-min-width:36;-fx-min-height:36;" +
                        "-fx-background-radius:50;-fx-alignment:center;");

                Label lblNom  = new Label(p.getNom() + " " + p.getPrenom());
                lblNom.setStyle("-fx-font-weight:bold;-fx-font-size:13;-fx-text-fill:#0f172a;");

                // Badge certification
                String certifBg = switch (certif) {
                    case "EXPERT" -> "#fef9c3"; case "AVANCE" -> "#dcfce7";
                    case "INTERMEDIAIRE" -> "#dbeafe"; default -> "#f1f5f9";
                };
                String certifFg = switch (certif) {
                    case "EXPERT" -> "#854d0e"; case "AVANCE" -> "#166534";
                    case "INTERMEDIAIRE" -> "#1d4ed8"; default -> "#64748b";
                };
                Label lblCertif = new Label(certif);
                lblCertif.setStyle("-fx-background-color:"+certifBg+";-fx-text-fill:"+certifFg+
                        ";-fx-background-radius:6;-fx-padding:2 8;-fx-font-size:10;-fx-font-weight:bold;");

                Label lblLoc = new Label("📍 " + loc);
                lblLoc.setStyle("-fx-font-size:11;-fx-text-fill:#64748b;");

                if (estRegion) {
                    Label badge = new Label("Même région");
                    badge.setStyle("-fx-background-color:#fee2e2;-fx-text-fill:#dc2626;" +
                            "-fx-background-radius:6;-fx-padding:2 8;-fx-font-size:9;-fx-font-weight:bold;");
                    HBox topRow = new HBox(8, lblNom, lblCertif, badge);
                    topRow.setAlignment(Pos.CENTER_LEFT);
                    VBox info = new VBox(3, topRow, lblLoc);
                    HBox row = new HBox(10, avatar, info);
                    row.setAlignment(Pos.CENTER_LEFT);
                    row.setStyle("-fx-padding:8 12;");
                    setGraphic(row);
                } else {
                    HBox topRow = new HBox(8, lblNom, lblCertif);
                    topRow.setAlignment(Pos.CENTER_LEFT);
                    VBox info = new VBox(3, topRow, lblLoc);
                    HBox row = new HBox(10, avatar, info);
                    row.setAlignment(Pos.CENTER_LEFT);
                    row.setStyle("-fx-padding:8 12;");
                    setGraphic(row);
                }

                String bgNormal = estRegion ? "rgba(254,242,242,0.6)" : "rgba(255,255,255,0.95)";
                setStyle("-fx-background-color:" + bgNormal + ";-fx-border-color:#f1f5f9;-fx-border-width:0 0 1 0;");
                setOnMouseEntered(e -> setStyle("-fx-background-color:#f0fdf4;-fx-border-color:#bbf7d0;-fx-border-width:0 0 1 0;"));
                setOnMouseExited(e -> setStyle("-fx-background-color:" + bgNormal + ";-fx-border-color:#f1f5f9;-fx-border-width:0 0 1 0;"));
            }
        });

        // Désactiver Affecter si séparateur sélectionné ou rien
        VBox content = new VBox(10, tfSearch, listChoix);
        content.setStyle("-fx-padding:14;-fx-background-color:#ffffff;");
        dialog.getDialogPane().setContent(content);
        dialog.getDialogPane().setPrefWidth(500);
        dialog.getDialogPane().setStyle("-fx-background-color:#ffffff;");

        javafx.scene.Node btnAff = dialog.getDialogPane().lookupButton(btnAffecter);
        btnAff.setDisable(true);
        btnAff.setStyle("-fx-background-color:#16a34a;-fx-text-fill:white;-fx-font-weight:bold;-fx-background-radius:8;-fx-padding:8 18;");
        listChoix.getSelectionModel().selectedItemProperty().addListener((obs, o, n) ->
                btnAff.setDisable(n == null || "SEP_REGION".equals(n) || "SEP_AUTRE".equals(n)));

        dialog.setResultConverter(bt -> {
            if (bt != btnAffecter) return null;
            Object sel = listChoix.getSelectionModel().getSelectedItem();
            return (sel instanceof edu.pompier.entities.Pompier) ? (edu.pompier.entities.Pompier) sel : null;
        });

        dialog.showAndWait().ifPresent(pompierChoisi -> {
            PompierService.ResultatAffectation res = service.affecterManuellement(
                    Integer.parseInt(idAlerte), pompierChoisi.getId(), localisation);
            if (res != null) {
                edu.pompier.tools.EmailService.envoyerEmailAffectation(
                        res.pompier.getEmail(),
                        res.pompier.getPrenom() + " " + res.pompier.getNom(),
                        "Incendie", "MANUEL", nomLieu, res.distanceKm, res.score);
                chargerHistoriqueAffectations();
                chargerListe();
                Alert ok = new Alert(Alert.AlertType.INFORMATION);
                ok.setTitle("Affectation réussie");
                ok.setContentText("✅ " + res.pompier.getNom() + " " + res.pompier.getPrenom() +
                        " affecté avec succès !\nUn email lui a été envoyé.");
                ok.showAndWait();
            }
        });
    }

    /** Score numérique pour le tri par niveau */
    private int niveauScore(String niveau) {
        if (niveau == null) return 0;
        return switch (niveau.toUpperCase()) {
            case "EXPERT"        -> 4;
            case "AVANCE"        -> 3;
            case "INTERMEDIAIRE" -> 2;
            case "DEBUTANT"      -> 1;
            default              -> 0;
        };
    }

    /** Charge l'historique des affectations dans la listView — format carte par alerte */
    private void chargerHistoriqueAffectations() {
        if (listAffectations == null) return;
        List<String[]> affectations = service.getAffectations();
        // a = { id_aff[0], nom[1], prenom[2], type_alerte[3], niveau[4], nom_lieu[5],
        //        date_aff[6], statut[7], distance_km[8], score[9], mode[10], id_pompier[11], id_alerte[12] }

        listAffectations.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(String[] a, boolean empty) {
                super.updateItem(a, empty);
                if (empty || a == null) { setGraphic(null); setStyle("-fx-background-color:transparent;"); return; }

                // ── Source : affectation normale ou intervention volontaire ──
                boolean estIntervention = a.length > 14 && "intervention".equals(a[14]);

                // ── Couleurs carte selon source ──
                String cardBg     = estIntervention ? "#f0fdf4" : "white";
                String cardBorder = estIntervention ? "#86efac" : "#e2e8f0";

                // ── Niveau badge couleur ──
                String nvBg = switch (a[4] != null ? a[4].toUpperCase() : "") {
                    case "CRITIQUE" -> "#fee2e2"; case "ELEVE" -> "#fecaca"; case "MOYEN" -> "#fef3c7"; default -> "#f1f5f9";
                };
                String nvFg = switch (a[4] != null ? a[4].toUpperCase() : "") {
                    case "CRITIQUE" -> "#7f1d1d"; case "ELEVE" -> "#991b1b"; case "MOYEN" -> "#b45309"; default -> "#374151";
                };

                // ── Statut badge ──
                String statutNorm = a[7] != null ? a[7].toLowerCase() : "";
                String stBg = switch (statutNorm) {
                    case "en_cours","en cours","active" -> "#fef3c7";
                    case "termine","terminee","completed" -> "#dcfce7";
                    case "annule","annulee","cancelled" -> "#fee2e2";
                    default -> "#f1f5f9";
                };
                String stFg = switch (statutNorm) {
                    case "en_cours","en cours","active" -> "#d97706";
                    case "termine","terminee","completed" -> "#16a34a";
                    case "annule","annulee","cancelled" -> "#dc2626";
                    default -> "#64748b";
                };

                // ── Ligne 1 : Alerte info ──
                Label lblFeu  = new Label("\uD83D\uDD25");
                lblFeu.setStyle("-fx-font-size:16;");
                Label lblType = new Label(a[3] != null ? a[3].toUpperCase() : "-");
                lblType.setStyle("-fx-font-size:13;-fx-font-weight:bold;-fx-text-fill:#991b1b;");
                Label lblNiv  = new Label(a[4] != null ? a[4].toUpperCase() : "-");
                lblNiv.setStyle("-fx-background-color:"+nvBg+";-fx-text-fill:"+nvFg+
                        ";-fx-background-radius:6;-fx-padding:2 10;-fx-font-size:10;-fx-font-weight:bold;");
                Label lblLieu = new Label("\uD83D\uDCCD  " + (a[5] != null ? a[5] : "-"));
                lblLieu.setStyle("-fx-font-size:12;-fx-text-fill:#475569;-fx-font-weight:bold;");
                Label lblDate = new Label("\uD83D\uDD50 " + (a[6] != null ? a[6].substring(0, Math.min(16, a[6].length())) : ""));
                lblDate.setStyle("-fx-font-size:11;-fx-text-fill:#94a3b8;");

                // Badge "VOLONTAIRE" pour les interventions
                HBox ligne1;
                Region spacer1 = new Region(); HBox.setHgrow(spacer1, Priority.ALWAYS);
                if (estIntervention) {
                    Label lblVol = new Label("\uD83D\uDC4B VOLONTAIRE");
                    lblVol.setStyle("-fx-background-color:#dcfce7;-fx-text-fill:#166534;" +
                            "-fx-background-radius:6;-fx-padding:2 10;-fx-font-size:10;-fx-font-weight:bold;");
                    ligne1 = new HBox(8, lblFeu, lblType, lblNiv, lblLieu, lblVol, spacer1, lblDate);
                } else {
                    ligne1 = new HBox(8, lblFeu, lblType, lblNiv, lblLieu, spacer1, lblDate);
                }
                ligne1.setAlignment(Pos.CENTER_LEFT);

                // ── Ligne 2 : Agent / Pompier ──
                String agentIcon = estIntervention ? "\uD83D\uDC64" : "\uD83D\uDC68\u200D\uD83D\uDE92";
                Label lblAgent = new Label(agentIcon + "  " + a[1] + " " + a[2]);
                lblAgent.setStyle("-fx-font-size:13;-fx-font-weight:bold;" +
                        "-fx-text-fill:" + (estIntervention ? "#166534" : "#1e293b") + ";");

                Label lblStatutBadge = new Label(a[7] != null ? a[7].toUpperCase().replace("_"," ") : "-");
                lblStatutBadge.setStyle("-fx-background-color:"+stBg+";-fx-text-fill:"+stFg+
                        ";-fx-background-radius:8;-fx-padding:3 10;-fx-font-size:10;-fx-font-weight:bold;");

                Label lblMode = new Label(a[10] != null ? a[10].toUpperCase() : "AUTO");
                String modeBg = estIntervention ? "#dcfce7" : "#e0e7ff";
                String modeFg = estIntervention ? "#166534" : "#3730a3";
                lblMode.setStyle("-fx-background-color:"+modeBg+";-fx-text-fill:"+modeFg+
                        ";-fx-background-radius:6;-fx-padding:2 8;-fx-font-size:10;-fx-font-weight:bold;");

                String idAffLocal     = a[0];
                String idPompierLocal = a[11];
                String idAlerteLocal  = a[12];
                String nomLieuLocal   = a[5];
                String locRaw         = (a.length > 13 && a[13] != null) ? a[13] : a[5];

                Region spacer2 = new Region(); HBox.setHgrow(spacer2, Priority.ALWAYS);
                HBox ligne2;

                if (estIntervention) {
                    // Intervention volontaire : pas de bouton supprimer/affecter autre
                    ligne2 = new HBox(8, lblAgent, lblStatutBadge, lblMode, spacer2);
                    ligne2.setAlignment(Pos.CENTER_LEFT);
                    ligne2.setStyle("-fx-padding:6 0 0 0;");
                } else {
                    // Affectation normale : distance + boutons
                    Label lblDist = new Label("\uD83D\uDDFA " + a[8] + " km");
                    lblDist.setStyle("-fx-font-size:11;-fx-text-fill:#0369a1;" +
                            "-fx-background-color:#dbeafe;-fx-background-radius:6;-fx-padding:2 8;");

                    Button btnAutre = new Button("+ Affecter un autre");
                    btnAutre.setStyle("-fx-background-color:#16a34a;-fx-text-fill:white;-fx-background-radius:8;" +
                            "-fx-font-size:11;-fx-font-weight:bold;-fx-padding:4 14;-fx-cursor:hand;");
                    btnAutre.setOnAction(ev -> ouvrirDialogueAffectationManuelle(idAlerteLocal, nomLieuLocal, locRaw));

                    Button btnSupprAff = new Button("\u2716 Supprimer");
                    btnSupprAff.setStyle("-fx-background-color:#fee2e2;-fx-text-fill:#dc2626;-fx-background-radius:8;" +
                            "-fx-font-size:11;-fx-font-weight:bold;-fx-padding:4 14;-fx-cursor:hand;" +
                            "-fx-border-color:#fca5a5;-fx-border-radius:8;-fx-border-width:1;");
                    btnSupprAff.setOnAction(ev -> {
                        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
                        confirm.setTitle("Supprimer l'affectation");
                        confirm.setHeaderText(null);
                        confirm.setContentText("Supprimer l'affectation de " + a[1] + " " + a[2] +
                                " pour l'alerte à " + nomLieuLocal + " ?\n\nLe pompier redeviendra disponible.");
                        confirm.showAndWait().ifPresent(r -> {
                            if (r == ButtonType.OK) {
                                service.supprimerAffectation(Integer.parseInt(idAffLocal),
                                        Integer.parseInt(idPompierLocal));
                                chargerHistoriqueAffectations();
                                chargerListe();
                            }
                        });
                    });

                    ligne2 = new HBox(8, lblAgent, lblDist, lblStatutBadge, lblMode, spacer2, btnAutre, btnSupprAff);
                    ligne2.setAlignment(Pos.CENTER_LEFT);
                    ligne2.setStyle("-fx-padding:6 0 0 0;");
                }

                VBox card = new VBox(4, ligne1, ligne2);
                card.setStyle("-fx-background-color:" + cardBg + ";-fx-background-radius:10;" +
                        "-fx-border-color:" + cardBorder + ";-fx-border-radius:10;" +
                        "-fx-border-width:" + (estIntervention ? "2" : "1") + ";-fx-padding:12 16;");

                setGraphic(card);
                setStyle("-fx-background-color:transparent;-fx-padding:4 2;");
            }
        });
        listAffectations.setItems(FXCollections.observableArrayList(affectations));
    }

    // ══════════════════════════════════════════
    //  DONNÉES
    // ══════════════════════════════════════════

    public void chargerListe() {
        try {
            listeTotale.clear();
            listeTotale.addAll(service.getData());
            listView.setItems(listeTotale);
            listView.refresh();
            long disponibles = listeTotale.stream().filter(p -> "disponible".equals(p.getStatut())).count();
            long enMission   = listeTotale.stream().filter(p -> "en_mission".equals(p.getStatut())).count();
            lblDisponibles.setText(String.valueOf(disponibles));
            lblEnMission.setText(String.valueOf(enMission));
            lblTotal.setText(String.valueOf(listeTotale.size()));
            lblGardes.setText(String.valueOf(service.getAllGardesInfo().size()));
        } catch (Exception e) {
            System.out.println("Erreur chargerListe : " + e.getMessage());
        }
    }

    private void chargerPompiersGardes() {
        listePompiersGardes.clear();
        listePompiersGardes.addAll(service.getData());
        listPompiers.setItems(listePompiersGardes);
    }

    public void chargerGardesListe() {
        List<GestionGardesController.GardeInfo> gardes = service.getAllGardesInfo();
        ObservableList<GestionGardesController.GardeInfo> obs = FXCollections.observableArrayList(gardes);

        listGardes.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(GestionGardesController.GardeInfo g, boolean empty) {
                super.updateItem(g, empty);
                if (empty || g == null) { setGraphic(null); setStyle("-fx-background-color: transparent;"); return; }

                String creneauBg = switch (g.creneau != null ? g.creneau : "") {
                    case "matin" -> "#fef9c3"; case "apres-midi" -> "#dbeafe"; case "nuit" -> "#ede9fe"; default -> "#dcfce7";
                };
                String creneauFg = switch (g.creneau != null ? g.creneau : "") {
                    case "matin" -> "#ca8a04"; case "apres-midi" -> "#1d4ed8"; case "nuit" -> "#6d28d9"; default -> "#15803d";
                };
                Label lblCreneau = new Label(g.creneau != null ? g.creneau.toUpperCase() : "-");
                lblCreneau.setPrefWidth(110);
                lblCreneau.setStyle("-fx-background-color:" + creneauBg + "; -fx-text-fill:" + creneauFg + "; -fx-font-size:10; -fx-font-weight:bold; -fx-background-radius:20; -fx-padding:3 8;");

                Label lblDate = new Label(g.dateGarde != null ? g.dateGarde : "-");
                lblDate.setPrefWidth(110);
                lblDate.setStyle("-fx-font-size:12; -fx-text-fill:#64748b;");

                Label lblNom = new Label(g.nomPompier != null ? g.nomPompier : "-");
                lblNom.setPrefWidth(200);
                lblNom.setStyle("-fx-font-size:12; -fx-font-weight:bold; -fx-text-fill:#1e293b;");

                Label lblTel = new Label(g.telephone != null ? g.telephone : "-");
                lblTel.setPrefWidth(130);
                lblTel.setStyle("-fx-font-size:12; -fx-text-fill:#475569;");

                Label lblStatut = new Label("PLANIFIEE");
                HBox.setHgrow(lblStatut, Priority.ALWAYS);
                lblStatut.setStyle("-fx-background-color:#fef3c7; -fx-text-fill:#d97706; -fx-font-size:10; -fx-font-weight:bold; -fx-background-radius:8; -fx-padding:3 8;");

                Button btnMod = new Button("\u270E");
                btnMod.setStyle("-fx-background-color:#ede9fe; -fx-text-fill:#7c3aed; -fx-background-radius:6; -fx-font-size:12; -fx-cursor:hand; -fx-min-width:30; -fx-min-height:28;");
                btnMod.setOnAction(e -> {
                    gardeIdEnEdition = g.idGarde;
                    for (Pompier pg : listePompiersGardes) {
                        if (pg.getId() == g.idPompier) {
                            listPompiers.getSelectionModel().select(pg);
                            pompierSelectionne = pg;
                            lblPompierSelectionne.setText(pg.getNom() + " " + pg.getPrenom() + "  |  " + pg.getTelephone());
                            break;
                        }
                    }
                    cbCreneau.setValue(g.creneau);
                    try { dpDateDebut.setValue(LocalDate.parse(g.dateGarde)); dpDateFin.setValue(LocalDate.parse(g.dateGarde)); }
                    catch (Exception ex) { dpDateDebut.setValue(LocalDate.now()); dpDateFin.setValue(LocalDate.now()); }
                    lblTitreForm.setText("Modifier la garde");
                    btnSauvegarder.setText("Mettre a jour");
                    lblErreurGarde.setText("");
                });

                Button btnSup = new Button("\u2716");
                btnSup.setStyle("-fx-background-color:#fee2e2; -fx-text-fill:#dc2626; -fx-background-radius:6; -fx-font-size:12; -fx-cursor:hand; -fx-min-width:30; -fx-min-height:28;");
                btnSup.setOnAction(e -> {
                    Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
                    confirm.setContentText("Supprimer la garde du " + g.dateGarde + " pour " + g.nomPompier + " ?");
                    confirm.showAndWait().ifPresent(r -> {
                        if (r == ButtonType.OK) { service.deleteGardeById(g.idGarde); chargerGardesListe(); chargerListe(); }
                    });
                });

                HBox actions = new HBox(6, btnMod, btnSup);
                actions.setAlignment(Pos.CENTER_RIGHT);
                HBox row = new HBox(0, lblCreneau, lblDate, lblNom, lblTel, lblStatut, actions);
                row.setAlignment(Pos.CENTER_LEFT);
                row.setStyle("-fx-padding:10 14;");
                String bgNormal = getIndex() % 2 == 0 ? "rgba(255,255,255,0.95)" : "rgba(248,250,252,0.95)";
                setStyle("-fx-background-color:" + bgNormal + "; -fx-border-color:#f1f5f9; -fx-border-width:0 0 1 0;");
                setOnMouseEntered(e -> setStyle("-fx-background-color:#fffbeb; -fx-border-color:#fde68a; -fx-border-width:0 0 1 0;"));
                setOnMouseExited(e -> setStyle("-fx-background-color:" + bgNormal + "; -fx-border-color:#f1f5f9; -fx-border-width:0 0 1 0;"));
                setGraphic(row);
            }
        });
        listGardes.setItems(obs);
    }

    // ══════════════════════════════════════════
    //  AJOUTER POMPIER
    // ══════════════════════════════════════════
    @FXML
    public void ouvrirAjout() {
        try {
            URL fxmlUrl = getClass().getClassLoader().getResource("AjouterPompier.fxml");
            FXMLLoader loader = new FXMLLoader(fxmlUrl);
            Parent root = loader.load();
            Stage stage = new Stage();
            stage.setTitle("Ajouter un pompier");
            stage.setScene(new Scene(root));
            stage.setOnHidden(e -> chargerListe());
            stage.show();
        } catch (IOException e) { System.out.println(e.getMessage()); }
    }

    // ══════════════════════════════════════════
    //  SIDEBAR
    // ══════════════════════════════════════════
    @FXML
    public void toggleMenu() {
        Timeline tl = new Timeline();
        if (!menuOuvert) {
            menuLateral.setMinWidth(200); menuLateral.setMaxWidth(200);
            tl.getKeyFrames().add(new KeyFrame(Duration.millis(300), new KeyValue(menuLateral.prefWidthProperty(), 200)));
            tl.setOnFinished(e -> {
                btnPompiers.setText("  Pompiers"); btnPompiers.setPrefWidth(184); btnPompiers.setMinWidth(184);
                btnForets.setText("  Forets"); btnForets.setPrefWidth(184); btnForets.setMinWidth(184);
                btnCapteurs.setText("  Capteurs"); btnCapteurs.setPrefWidth(184); btnCapteurs.setMinWidth(184);
                btnDonnees.setText("  Donnees"); btnDonnees.setPrefWidth(184); btnDonnees.setMinWidth(184);
                btnAlertes.setText("  Alertes"); btnAlertes.setPrefWidth(184); btnAlertes.setMinWidth(184);
                btnUtilisateurs.setText("  Utilisateurs"); btnUtilisateurs.setPrefWidth(184); btnUtilisateurs.setMinWidth(184);
            });
            menuOuvert = true;
        } else {
            tl.setOnFinished(e -> {
                menuLateral.setMinWidth(70); menuLateral.setMaxWidth(70);
                btnPompiers.setText("P"); btnPompiers.setPrefWidth(54); btnPompiers.setMinWidth(54);
                btnForets.setText("F"); btnForets.setPrefWidth(54); btnForets.setMinWidth(54);
                btnCapteurs.setText("C"); btnCapteurs.setPrefWidth(54); btnCapteurs.setMinWidth(54);
                btnDonnees.setText("D"); btnDonnees.setPrefWidth(54); btnDonnees.setMinWidth(54);
                btnAlertes.setText("A"); btnAlertes.setPrefWidth(54); btnAlertes.setMinWidth(54);
                btnUtilisateurs.setText("U"); btnUtilisateurs.setPrefWidth(54); btnUtilisateurs.setMinWidth(54);
            });
            tl.getKeyFrames().add(new KeyFrame(Duration.millis(300), new KeyValue(menuLateral.prefWidthProperty(), 70)));
            menuOuvert = false;
        }
        tl.play();
    }
}
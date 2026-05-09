package edu.pompier.controllers;

import edu.pompier.entities.Pompier;
import edu.pompier.services.PompierService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;

import java.time.LocalDate;
import java.util.List;

public class GestionGardesController {

    // ── Panneau gauche ──
    @FXML private TextField tfRecherchePompier;
    @FXML private ListView<Pompier> listPompiers;

    // ── Panneau droit ──
    @FXML private Label lblPompierSelectionne;
    @FXML private Label lblTitreForm;
    @FXML private Button btnSauvegarder;
    @FXML private ComboBox<String> cbCreneau;
    @FXML private DatePicker dpDateGarde;
    @FXML private ListView<GardeInfo> listGardes;

    private PompierService service = new PompierService();
    private ObservableList<Pompier> tousLesPompiers = FXCollections.observableArrayList();
    private Pompier pompierSelectionne = null;
    private int gardeIdEnEdition = -1;

    @FXML
    public void initialize() {
        cbCreneau.setItems(FXCollections.observableArrayList(
                "matin", "apres-midi", "nuit", "24h"));
        dpDateGarde.setValue(LocalDate.now());

        chargerPompiers();
        chargerGardesListe();

        // ── Recherche par frappe ──
        tfRecherchePompier.textProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal == null || newVal.trim().isEmpty()) {
                listPompiers.setItems(tousLesPompiers);
            } else {
                String filtre = newVal.toLowerCase();
                FilteredList<Pompier> filtered = new FilteredList<>(tousLesPompiers,
                        p -> p.getNom().toLowerCase().contains(filtre)
                                || p.getPrenom().toLowerCase().contains(filtre)
                                || (p.getTelephone() != null && p.getTelephone().contains(filtre)));
                listPompiers.setItems(filtered);
            }
        });

        // ── Sélection d'un pompier ──
        listPompiers.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldVal, newVal) -> {
                    if (newVal != null) {
                        pompierSelectionne = newVal;
                        lblPompierSelectionne.setText(
                                "Pompier : " + newVal.getNom() + " " + newVal.getPrenom());
                    }
                });

        // ── CellFactory liste pompiers ──
        listPompiers.setCellFactory(lv -> new ListCell<Pompier>() {
            @Override
            protected void updateItem(Pompier p, boolean empty) {
                super.updateItem(p, empty);
                if (empty || p == null) {
                    setGraphic(null);
                    setStyle("-fx-background-color: transparent;");
                    return;
                }

                Label lblNom = new Label(p.getNom() + " " + p.getPrenom());
                lblNom.setPrefWidth(200);
                lblNom.setStyle("-fx-font-size: 13; -fx-font-weight: bold; -fx-text-fill: #1e293b;");

                Label lblTel = new Label(p.getTelephone() != null ? p.getTelephone() : "-");
                lblTel.setPrefWidth(140);
                lblTel.setStyle("-fx-font-size: 12; -fx-text-fill: #475569;");

                String couleur = switch (p.getStatut() != null ? p.getStatut() : "") {
                    case "disponible" -> "#16a34a";
                    case "en_mission" -> "#E65100";
                    default           -> "#757575";
                };
                Label lblStatut = new Label(
                        p.getStatut() != null ? p.getStatut().replace("_", " ").toUpperCase() : "-");
                lblStatut.setStyle(
                        "-fx-background-color: " + couleur + ";" +
                                "-fx-text-fill: white; -fx-background-radius: 10;" +
                                "-fx-padding: 3 8; -fx-font-size: 10; -fx-font-weight: bold;");

                HBox row = new HBox(0, lblNom, lblTel, lblStatut);
                row.setAlignment(Pos.CENTER_LEFT);
                row.setStyle("-fx-padding: 10 14;");

                String bgNormal = getIndex() % 2 == 0
                        ? "rgba(255,255,255,0.95)" : "rgba(248,250,252,0.95)";
                setStyle("-fx-background-color: " + bgNormal + ";" +
                        "-fx-border-color: #f1f5f9; -fx-border-width: 0 0 1 0;");
                setOnMouseEntered(e -> setStyle(
                        "-fx-background-color: #f0fdf4;" +
                                "-fx-border-color: #bbf7d0; -fx-border-width: 0 0 1 0;"));
                setOnMouseExited(e -> setStyle(
                        "-fx-background-color: " + bgNormal + ";" +
                                "-fx-border-color: #f1f5f9; -fx-border-width: 0 0 1 0;"));
                setGraphic(row);
            }
        });
    }

    private void chargerPompiers() {
        tousLesPompiers = FXCollections.observableArrayList(service.getData());
        listPompiers.setItems(tousLesPompiers);
    }

    public void chargerGardesListe() {
        List<GardeInfo> gardes = service.getAllGardesInfo();
        ObservableList<GardeInfo> obs = FXCollections.observableArrayList(gardes);

        listGardes.setCellFactory(lv -> new ListCell<GardeInfo>() {
            @Override
            protected void updateItem(GardeInfo g, boolean empty) {
                super.updateItem(g, empty);
                if (empty || g == null) {
                    setGraphic(null);
                    setStyle("-fx-background-color: transparent;");
                    return;
                }

                Label lblNom = new Label(g.nomPompier);
                lblNom.setPrefWidth(160);
                lblNom.setStyle("-fx-font-size: 12; -fx-font-weight: bold; -fx-text-fill: #1e293b;");

                Label lblTel = new Label(g.telephone != null ? g.telephone : "-");
                lblTel.setPrefWidth(120);
                lblTel.setStyle("-fx-font-size: 12; -fx-text-fill: #475569;");

                String creneauBg = switch (g.creneau != null ? g.creneau : "") {
                    case "matin"      -> "#fef9c3";
                    case "apres-midi" -> "#dbeafe";
                    case "nuit"       -> "#ede9fe";
                    default           -> "#dcfce7";
                };
                String creneauFg = switch (g.creneau != null ? g.creneau : "") {
                    case "matin"      -> "#ca8a04";
                    case "apres-midi" -> "#1d4ed8";
                    case "nuit"       -> "#6d28d9";
                    default           -> "#15803d";
                };
                Label lblCreneau = new Label(g.creneau != null ? g.creneau : "-");
                lblCreneau.setPrefWidth(100);
                lblCreneau.setStyle(
                        "-fx-background-color: " + creneauBg + ";" +
                                "-fx-text-fill: " + creneauFg + ";" +
                                "-fx-font-size: 10; -fx-font-weight: bold;" +
                                "-fx-background-radius: 20; -fx-padding: 3 7;");

                Label lblDate = new Label(g.dateGarde != null ? g.dateGarde : "-");
                lblDate.setPrefWidth(90);
                lblDate.setStyle("-fx-font-size: 11; -fx-text-fill: #64748b;");

                Button btnModifier = new Button("✎");
                btnModifier.setStyle(
                        "-fx-background-color: #ede9fe; -fx-text-fill: #7c3aed;" +
                                "-fx-background-radius: 6; -fx-font-size: 11; -fx-cursor: hand;" +
                                "-fx-min-width: 28; -fx-min-height: 28;");
                btnModifier.setOnAction(e -> {
                    gardeIdEnEdition = g.idGarde;
                    // Sélectionner le pompier dans la liste gauche
                    for (Pompier p : tousLesPompiers)
                        if (p.getId() == g.idPompier) {
                            listPompiers.getSelectionModel().select(p);
                            pompierSelectionne = p;
                            lblPompierSelectionne.setText(
                                    "Pompier : " + p.getNom() + " " + p.getPrenom());
                            break;
                        }
                    cbCreneau.setValue(g.creneau);
                    try { dpDateGarde.setValue(LocalDate.parse(g.dateGarde)); }
                    catch (Exception ex) { dpDateGarde.setValue(LocalDate.now()); }
                    lblTitreForm.setText("Modifier la garde");
                    btnSauvegarder.setText("Mettre a jour");
                });

                Button btnSupprimer = new Button("✖");
                btnSupprimer.setStyle(
                        "-fx-background-color: #fee2e2; -fx-text-fill: #dc2626;" +
                                "-fx-background-radius: 6; -fx-font-size: 11; -fx-cursor: hand;" +
                                "-fx-min-width: 28; -fx-min-height: 28;");
                btnSupprimer.setOnAction(e -> {
                    Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
                    confirm.setContentText("Supprimer la garde de " + g.nomPompier + " ?");
                    confirm.showAndWait().ifPresent(r -> {
                        if (r == ButtonType.OK) {
                            service.deleteGardeById(g.idGarde);
                            chargerGardesListe();
                        }
                    });
                });

                HBox actions = new HBox(6, btnModifier, btnSupprimer);
                actions.setAlignment(Pos.CENTER_LEFT);

                HBox row = new HBox(0, lblNom, lblTel, lblCreneau, lblDate, actions);
                row.setAlignment(Pos.CENTER_LEFT);
                row.setStyle("-fx-padding: 9 14;");

                String bgNormal = getIndex() % 2 == 0
                        ? "rgba(255,255,255,0.95)" : "rgba(248,250,252,0.95)";
                setStyle("-fx-background-color: " + bgNormal + ";" +
                        "-fx-border-color: #f1f5f9; -fx-border-width: 0 0 1 0;");
                setOnMouseEntered(e -> setStyle(
                        "-fx-background-color: #f0fdf4;" +
                                "-fx-border-color: #bbf7d0; -fx-border-width: 0 0 1 0;"));
                setOnMouseExited(e -> setStyle(
                        "-fx-background-color: " + bgNormal + ";" +
                                "-fx-border-color: #f1f5f9; -fx-border-width: 0 0 1 0;"));
                setGraphic(row);
            }
        });

        listGardes.setItems(obs);
    }

    @FXML
    public void sauvegarderGarde() {
        if (pompierSelectionne == null) {
            new Alert(Alert.AlertType.WARNING,
                    "Veuillez selectionner un pompier dans la liste de gauche.").show();
            return;
        }
        if (cbCreneau.getValue() == null || dpDateGarde.getValue() == null) {
            new Alert(Alert.AlertType.WARNING,
                    "Veuillez choisir un creneau et une date.").show();
            return;
        }

        String creneau = cbCreneau.getValue();
        String date = dpDateGarde.getValue().toString();

        if (gardeIdEnEdition == -1) {
            service.addGarde(pompierSelectionne.getId(), creneau, date);
        } else {
            service.updateGardeById(gardeIdEnEdition, creneau, date);
        }

        annulerEdition();
        chargerGardesListe();
    }

    @FXML
    public void annulerEdition() {
        gardeIdEnEdition = -1;
        pompierSelectionne = null;
        listPompiers.getSelectionModel().clearSelection();
        cbCreneau.setValue(null);
        dpDateGarde.setValue(LocalDate.now());
        lblTitreForm.setText("Assigner une garde");
        lblPompierSelectionne.setText("Aucun pompier selectionne");
        btnSauvegarder.setText("Sauvegarder");
    }

    // ── Classe interne GardeInfo ──
    public static class GardeInfo {
        public int idGarde, idPompier;
        public String nomPompier, telephone, creneau, dateGarde;

        public GardeInfo(int idGarde, int idPompier, String nomPompier,
                         String telephone, String creneau, String dateGarde) {
            this.idGarde    = idGarde;
            this.idPompier  = idPompier;
            this.nomPompier = nomPompier;
            this.telephone  = telephone;
            this.creneau    = creneau;
            this.dateGarde  = dateGarde;
        }
    }
}
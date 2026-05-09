package edu.pompier.controllers;

import edu.pompier.entities.Pompier;
import edu.pompier.services.PompierService;
import edu.pompier.tools.EmailService;
import edu.pompier.tools.LocalisationData;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import java.util.List;

public class AjouterPompierController {

    @FXML private TextField tfNom, tfPrenom, tfEmail, tfTelephone;
    @FXML private PasswordField tfMotDePasse;
    @FXML private ComboBox<String> cbStatut, cbForet, cbNiveauCertif;

    // ── NOUVEAUX CHAMPS LOCALISATION ──
    @FXML private ComboBox<String> cbVille, cbZone;
    @FXML private Label lblCoordonnees;
    @FXML private Label lblStatutMail;

    // Coordonnées GPS calculées automatiquement
    private double latitudePompier  = 0;
    private double longitudePompier = 0;

    PompierService service = new PompierService();
    private List<String[]> foretsList;

    @FXML
    public void initialize() {
        cbStatut.setItems(FXCollections.observableArrayList("disponible", "en_mission", "inactif"));
        cbStatut.setValue("disponible");
        cbNiveauCertif.setItems(FXCollections.observableArrayList("debutant", "intermediaire", "avance", "expert"));
        chargerForets();

        // ── Charger les villes ──
        cbVille.setItems(FXCollections.observableArrayList(LocalisationData.getVilles()));

        // ── Quand la ville change → mettre à jour les zones ──
        cbVille.valueProperty().addListener((obs, ancien, nouveau) -> {
            cbZone.setItems(FXCollections.observableArrayList(
                    LocalisationData.getZones(nouveau)));
            cbZone.setValue(null);
            latitudePompier  = 0;
            longitudePompier = 0;
            lblCoordonnees.setText("Selectionnez une zone pour obtenir les coordonnees");
            lblCoordonnees.setStyle("-fx-text-fill: #86efac; -fx-font-size: 11;");
        });

        // ── Quand la zone change → calculer les coordonnées ──
        cbZone.valueProperty().addListener((obs, ancien, nouveau) -> {
            if (nouveau == null || cbVille.getValue() == null) return;
            double[] coords = LocalisationData.getCoordonnees(cbVille.getValue(), nouveau);
            if (coords != null) {
                latitudePompier  = coords[0];
                longitudePompier = coords[1];
                lblCoordonnees.setText(
                        "📍 " + cbVille.getValue() + " - " + nouveau +
                                "   |   Lat: " + coords[0] + "  Lon: " + coords[1]);
                lblCoordonnees.setStyle("-fx-text-fill: #4ade80; -fx-font-size: 11; -fx-font-weight: bold;");
            }
        });

        // ── Validation email en temps réel ──
        tfEmail.focusedProperty().addListener((obs, wasFocused, isNowFocused) -> {
            if (!isNowFocused && !tfEmail.getText().isBlank()) {
                boolean existe = service.emailExiste(tfEmail.getText().trim(), 0);
                tfEmail.setStyle(existe
                        ? "-fx-border-color: #C62828; -fx-border-radius: 8; -fx-background-radius: 8;"
                        : "-fx-border-color: #16a34a; -fx-border-radius: 8; -fx-background-radius: 8;");
                if (existe && lblStatutMail != null)
                    lblStatutMail.setText("⚠ Cet email est deja utilise.");
                else if (lblStatutMail != null)
                    lblStatutMail.setText("");
            }
        });

        // ── Validation téléphone en temps réel ──
        tfTelephone.focusedProperty().addListener((obs, wasFocused, isNowFocused) -> {
            if (!isNowFocused && !tfTelephone.getText().isBlank()) {
                boolean existe = service.telephoneExiste(tfTelephone.getText().trim(), 0);
                tfTelephone.setStyle(existe
                        ? "-fx-border-color: #C62828; -fx-border-radius: 8; -fx-background-radius: 8;"
                        : "-fx-border-color: #16a34a; -fx-border-radius: 8; -fx-background-radius: 8;");
            }
        });
    }

    private void chargerForets() {
        foretsList = service.getForets();
        javafx.collections.ObservableList<String> noms = FXCollections.observableArrayList();
        for (String[] f : foretsList) noms.add(f[1]);
        cbForet.setItems(noms);
    }

    @FXML
    public void sauvegarder() {
        // ── Champs obligatoires ──
        if (tfNom.getText().trim().isEmpty() || tfPrenom.getText().trim().isEmpty()
                || tfEmail.getText().trim().isEmpty() || tfMotDePasse.getText().trim().isEmpty()
                || cbStatut.getValue() == null) {
            afficherErreur("Champs manquants",
                    "Veuillez remplir tous les champs obligatoires (nom, prenom, email, mot de passe, statut).");
            return;
        }

        // ── Localisation obligatoire ──
        if (cbVille.getValue() == null || cbZone.getValue() == null) {
            afficherErreur("Localisation manquante",
                    "Veuillez selectionner la ville et la zone du pompier.\n" +
                            "Cela est necessaire pour le calcul de distance lors des incendies.");
            return;
        }

        String email      = tfEmail.getText().trim();
        String telephone  = tfTelephone.getText().trim();
        String motDePasse = tfMotDePasse.getText().trim();
        String nomComplet = tfPrenom.getText().trim() + " " + tfNom.getText().trim();

        // ── Contrôle unicité email ──
        if (service.emailExiste(email, 0)) {
            tfEmail.setStyle("-fx-border-color: #C62828; -fx-border-radius: 8; -fx-background-radius: 8;");
            afficherErreur("Email deja utilise",
                    "Un pompier avec l'adresse « " + email + " » existe deja.");
            return;
        }

        // ── Contrôle unicité téléphone ──
        if (!telephone.isEmpty() && service.telephoneExiste(telephone, 0)) {
            tfTelephone.setStyle("-fx-border-color: #C62828; -fx-border-radius: 8; -fx-background-radius: 8;");
            afficherErreur("Telephone deja utilise",
                    "Un pompier avec le numero « " + telephone + " » existe deja.");
            return;
        }

        // ── Zone forêt ──
        int zoneId = 0;
        if (cbForet.getValue() != null)
            for (String[] f : foretsList)
                if (f[1].equals(cbForet.getValue())) { zoneId = Integer.parseInt(f[0]); break; }

        // ── Création du pompier avec coordonnées GPS ──
        Pompier p = new Pompier(
                tfNom.getText().trim(), tfPrenom.getText().trim(),
                email, telephone, motDePasse, cbStatut.getValue(), zoneId
        );
        p.setVille(cbVille.getValue());
        p.setZoneAdresse(cbZone.getValue());
        p.setLatitude(latitudePompier);
        p.setLongitude(longitudePompier);

        int idPompier = service.addEntityAndGetId(p);

        if (cbNiveauCertif.getValue() != null && idPompier > 0)
            service.addCertification(idPompier, cbNiveauCertif.getValue());

        // ── Envoi de l'email de bienvenue ──
        if (lblStatutMail != null) {
            lblStatutMail.setStyle("-fx-text-fill: #2E7D32; -fx-font-size: 11;");
            lblStatutMail.setText("📧 Envoi de l'email de bienvenue en cours...");
        }

        EmailService.envoyerEmailBienvenue(email, nomComplet, motDePasse);

        Platform.runLater(() -> {
            Alert ok = new Alert(Alert.AlertType.INFORMATION);
            ok.setTitle("Succes");
            ok.setHeaderText(null);
            ok.setContentText(
                    "Pompier « " + nomComplet + " » ajoute avec succes !\n" +
                            "Localisation : " + cbVille.getValue() + " - " + cbZone.getValue() + "\n" +
                            "Un email de bienvenue a ete envoye a " + email + ".");
            ok.showAndWait();
            ((Stage) tfNom.getScene().getWindow()).close();
        });
    }

    private void afficherErreur(String titre, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(titre);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    @FXML
    public void fermerFenetre() {
        ((Stage) tfNom.getScene().getWindow()).close();
    }
}
package com.pfm.baccalaureat.controller;

import com.pfm.baccalaureat.model.dao.SQLiteWordDAO;
import com.pfm.baccalaureat.model.dao.WordDAO;
import com.pfm.baccalaureat.util.Config;
import com.pfm.baccalaureat.util.ConfigWriter;
import com.pfm.baccalaureat.util.UiSettings;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class SettingsController {

    @FXML private ChoiceBox<String> choiceValidationMode;
    @FXML private ChoiceBox<String> choiceLanguage;
    @FXML private TextField txtMultiPort;
    @FXML private TextField txtMultiTimeout;
    @FXML private TextField txtSoloDuration;
    @FXML private TextField txtPointsValid;
    @FXML private TextField txtPointsUnique;
    @FXML private ChoiceBox<String> choiceTheme;
    @FXML private CheckBox chkAnimations;
    @FXML private CheckBox chkSoundEffects;
    @FXML private Label lblStatus;
    @FXML private Label lblError;

    private final WordDAO wordDAO = new SQLiteWordDAO();

    @FXML
    public void initialize() {
        // Initialiser les choix
        choiceValidationMode.getItems().addAll("RELAX", "STRICT");
        choiceValidationMode.setValue(Config.getOrDefault("validation.mode", "RELAX"));

        choiceLanguage.getItems().addAll("FR", "EN");
        choiceLanguage.setValue(Config.getOrDefault("validation.language", "FR"));

        choiceTheme.getItems().addAll("Clair", "Sombre", "Bleu");
        choiceTheme.setValue(Config.getOrDefault("ui.theme", "Clair"));

        // Charger les valeurs depuis config
        txtMultiPort.setText(Config.getOrDefault("multi.port", "5000"));
        txtMultiTimeout.setText(Config.getOrDefault("multi.timeoutSec", "60"));
        txtSoloDuration.setText(Config.getOrDefault("solo.duration", "60"));
        txtPointsValid.setText(Config.getOrDefault("score.valid", "10"));
        txtPointsUnique.setText(Config.getOrDefault("score.unique", "20"));

        chkAnimations.setSelected(Boolean.parseBoolean(Config.getOrDefault("ui.animations", "true")));
        chkSoundEffects.setSelected(Boolean.parseBoolean(Config.getOrDefault("ui.sounds", "false")));
    }

    @FXML
    public void sauvegarder(ActionEvent e) {
        try {
            clearMessages();

            // Validation
            validateInteger(txtMultiPort.getText(), "Port");
            validateInteger(txtMultiTimeout.getText(), "Timeout");
            validateInteger(txtSoloDuration.getText(), "Durée solo");
            validateInteger(txtPointsValid.getText(), "Points valide");
            validateInteger(txtPointsUnique.getText(), "Points unique");

            // Sauvegarder toutes les valeurs
            ConfigWriter.set("validation.mode", choiceValidationMode.getValue());
            ConfigWriter.set("validation.language", choiceLanguage.getValue());
            ConfigWriter.set("multi.port", txtMultiPort.getText().trim());
            ConfigWriter.set("multi.timeoutSec", txtMultiTimeout.getText().trim());
            ConfigWriter.set("solo.duration", txtSoloDuration.getText().trim());
            ConfigWriter.set("score.valid", txtPointsValid.getText().trim());
            ConfigWriter.set("score.unique", txtPointsUnique.getText().trim());
            ConfigWriter.set("ui.theme", choiceTheme.getValue());
            ConfigWriter.set("ui.animations", String.valueOf(chkAnimations.isSelected()));
            ConfigWriter.set("ui.sounds", String.valueOf(chkSoundEffects.isSelected()));

            UiSettings.applyToScene(((Node) e.getSource()).getScene());
            lblStatus.setText("✅ Paramètres sauvegardés avec succès !");

        } catch (IllegalArgumentException ex) {
            lblError.setText("❌ " + ex.getMessage());
        } catch (Exception ex) {
            lblError.setText("❌ Erreur lors de la sauvegarde : " + ex.getMessage());
            ex.printStackTrace();
        }
    }

    @FXML
    public void reinitialiser(ActionEvent e) {
        // Réinitialiser aux valeurs par défaut
        choiceValidationMode.setValue("RELAX");
        choiceLanguage.setValue("FR");
        txtMultiPort.setText("5000");
        txtMultiTimeout.setText("60");
        txtSoloDuration.setText("60");
        txtPointsValid.setText("10");
        txtPointsUnique.setText("20");
        choiceTheme.setValue("Clair");
        chkAnimations.setSelected(true);
        chkSoundEffects.setSelected(false);

        lblStatus.setText("ℹ️ Valeurs réinitialisées (cliquez sur Sauvegarder pour appliquer)");
    }

    @FXML
    public void effacerCache(ActionEvent e) {
        try {
            clearMessages();
            int count = wordDAO.clearAll();
            lblStatus.setText("✅ Cache effacé : " + count + " mots supprimés.");
        } catch (Exception ex) {
            lblError.setText("❌ Erreur lors de l'effacement : " + ex.getMessage());
            ex.printStackTrace();
        }
    }

    @FXML
    public void retourMenu(ActionEvent e) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/main.fxml"));
            Scene scene = new Scene(loader.load());
            UiSettings.applyToScene(scene);

            Stage stage = (Stage) ((Node) e.getSource()).getScene().getWindow();
            stage.setTitle("Jeu du Baccalauréat");
            stage.setScene(scene);
            stage.show();
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void validateInteger(String value, String fieldName) {
        try {
            int val = Integer.parseInt(value.trim());
            if (val <= 0) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(fieldName + " doit être un nombre entier positif.");
        }
    }

    private void clearMessages() {
        lblStatus.setText("");
        lblError.setText("");
    }
}

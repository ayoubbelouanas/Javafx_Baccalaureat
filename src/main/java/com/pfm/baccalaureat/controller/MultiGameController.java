package com.pfm.baccalaureat.controller;

import com.pfm.baccalaureat.multiplayer.client.GameClient;
import com.pfm.baccalaureat.multiplayer.protocol.StateMsg;
import com.pfm.baccalaureat.util.UiSettings;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

public class MultiGameController {

    @FXML private Label lblLetter;
    @FXML private Label lblTimer;
    @FXML private VBox formBox;
    @FXML private Label lblInfo;
    @FXML private Label lblError;

    private GameClient client;
    private String nickname;
    private StateMsg state;

    // inputs : categoryId -> TextField
    private final Map<Integer, TextField> inputs = new LinkedHashMap<>();

    // ✅ même signature que celle utilisée dans MultiJoinController
    public void init(GameClient client, StateMsg state, String nickname) {
        this.client = client;
        this.nickname = nickname;
        this.state = state;

        lblLetter.setText(state.letter);
        startTimer(state.timeoutSec);
        buildForm(state);
        lblInfo.setText("✅ Connecté ! Lettre: " + state.letter + " | Temps: " + state.timeoutSec + "s");

        // ✅ écouter les scores en thread (côté client) et mettre à jour l'UI
        client.listenScores(scores -> Platform.runLater(() -> {
            lblInfo.setText("🏁 Partie terminée !");
            lblError.setText("");
            // Affichage simple (tu peux faire une vraie page résultat ensuite)
            StringBuilder sb = new StringBuilder("📊 Scores:\n");
            scores.totalScoreByPlayer.forEach((p, sc) -> sb.append(p).append(" : ").append(sc).append(" pts\n"));
            // si tu as un TextArea dédié, mets-le ici.
            System.out.println(sb);
        }));
    }

    private void buildForm(StateMsg state) {
        formBox.getChildren().clear();
        inputs.clear();

        // Streams ✅
        state.categories.stream().forEach(cat -> {
            HBox row = new HBox(10);

            Label label = new Label(cat.name);
            label.setMinWidth(220);

            TextField tf = new TextField();
            tf.setPromptText("Mot commençant par " + state.letter + "...");
            HBox.setHgrow(tf, Priority.ALWAYS);

            row.getChildren().addAll(label, tf);
            formBox.getChildren().add(row);

            inputs.put(cat.id, tf);
        });
    }

    private void startTimer(int seconds) {
        AtomicInteger t = new AtomicInteger(seconds);
        lblTimer.setText(seconds + "s");

        // Thread ✅
        Thread timerThread = new Thread(() -> {
            while (t.get() > 0) {
                try { Thread.sleep(1000); } catch (InterruptedException ignored) {}
                int left = t.decrementAndGet();
                Platform.runLater(() -> lblTimer.setText(left + "s"));
            }
            Platform.runLater(() ->
                    lblInfo.setText("⏱ Temps écoulé ! Envoi encore possible, mais le serveur peut clôturer.")
            );
        }, "ui-timer-thread");

        timerThread.setDaemon(true);
        timerThread.start();
    }

    @FXML
    public void valider(ActionEvent e) {
        lblError.setText("");
        lblInfo.setText("");

        if (client == null || state == null) {
            lblError.setText("❌ Client non initialisé.");
            return;
        }

        // Streams ✅ : categoryId -> word
        Map<Integer, String> answers = inputs.entrySet().stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        en -> {
                            String v = en.getValue().getText();
                            return v == null ? "" : v.trim();
                        },
                        (a,b) -> a,
                        LinkedHashMap::new
                ));

        try {
            // ✅ LA correction principale : on utilise la méthode du GameClient
            client.submit(nickname, state.letter, answers);
            lblInfo.setText("✅ Réponses envoyées au serveur !");
        } catch (Exception ex) {
            lblError.setText("❌ Envoi échoué: " + ex.getMessage());
            ex.printStackTrace();
        }
    }

    @FXML
    public void retour(ActionEvent e) {
        try {
            if (client != null) client.close();

            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/multi_menu.fxml"));
            Scene scene = new Scene(loader.load());
            UiSettings.applyToScene(scene);

            Stage stage = (Stage) ((Node) e.getSource()).getScene().getWindow();
            stage.setTitle("Multijoueur");
            stage.setScene(scene);
            stage.show();
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }
}

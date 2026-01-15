package com.pfm.baccalaureat.util;

import javafx.animation.FadeTransition;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.util.Duration;

import java.net.URL;

public final class UiSettings {

    private static final String BASE_STYLESHEET = "/css/style.css";
    private static final String ANIMATIONS_STYLESHEET = "/css/animations.css";

    private UiSettings() {}

    public static void applyToScene(Scene scene) {
        if (scene == null) return;

        scene.getStylesheets().clear();
        addStylesheet(scene, BASE_STYLESHEET);

        String themeStylesheet = themeStylesheetFor(Config.getOrDefault("ui.theme", "Clair"));
        if (themeStylesheet != null) {
            addStylesheet(scene, themeStylesheet);
        }

        if (animationsEnabled()) {
            addStylesheet(scene, ANIMATIONS_STYLESHEET);
            playFadeIn(scene);
        }
    }

    private static void addStylesheet(Scene scene, String path) {
        URL url = UiSettings.class.getResource(path);
        if (url != null) {
            scene.getStylesheets().add(url.toExternalForm());
        }
    }

    private static boolean animationsEnabled() {
        return Boolean.parseBoolean(Config.getOrDefault("ui.animations", "true"));
    }

    private static String themeStylesheetFor(String theme) {
        String normalized = theme == null ? "" : theme.trim().toLowerCase();
        return switch (normalized) {
            case "sombre" -> "/css/theme-sombre.css";
            case "bleu" -> "/css/theme-bleu.css";
            case "clair" -> null;
            default -> null;
        };
    }

    private static void playFadeIn(Scene scene) {
        Node root = scene.getRoot();
        if (root == null) return;

        root.setOpacity(0.0);
        FadeTransition ft = new FadeTransition(Duration.millis(180), root);
        ft.setToValue(1.0);
        ft.play();
    }
}

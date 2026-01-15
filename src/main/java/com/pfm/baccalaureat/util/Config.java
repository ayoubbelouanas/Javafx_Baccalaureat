package com.pfm.baccalaureat.util;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Properties;

public final class Config {

    private static Properties props = new Properties();
    private static final Path USER_CONFIG_PATH = Paths.get(System.getProperty("user.home"), 
                                                           ".baccalaureat", 
                                                           "config.properties");

    static {
        loadConfig();
    }

    private Config() {}

    /**
     * Charge la configuration (priorité au fichier utilisateur, sinon resources)
     */
    private static void loadConfig() {
        props = new Properties();
        
        // 1. Charger d'abord la config par défaut depuis resources
        try (InputStream in = Config.class.getResourceAsStream("/config.properties")) {
            if (in != null) {
                props.load(in);
            }
        } catch (IOException e) {
            System.err.println("Impossible de charger config.properties depuis resources: " + e.getMessage());
        }
        
        // 2. Surcharger avec la config utilisateur si elle existe
        if (Files.exists(USER_CONFIG_PATH)) {
            try (InputStream in = Files.newInputStream(USER_CONFIG_PATH)) {
                Properties userProps = new Properties();
                userProps.load(in);
                // Fusionner avec les propriétés par défaut
                userProps.forEach((key, value) -> props.setProperty(key.toString(), value.toString()));
            } catch (IOException e) {
                System.err.println("Impossible de charger la config utilisateur: " + e.getMessage());
            }
        }
    }

    /**
     * Recharge la configuration (appelé après modification)
     */
    public static void reload() {
        loadConfig();
    }

    /**
     * Récupère une valeur (lève une exception si absente)
     */
    public static String get(String key) {
        String v = props.getProperty(key);
        if (v == null) throw new IllegalArgumentException("Clé manquante: " + key);
        return v.trim();
    }

    /**
     * Récupère une valeur avec une valeur par défaut
     */
    public static String getOrDefault(String key, String defaultValue) {
        String v = props.getProperty(key);
        if (v == null || v.isBlank()) {
            return defaultValue;
        }
        return v.trim();
    }
}

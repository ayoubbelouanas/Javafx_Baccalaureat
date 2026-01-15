package com.pfm.baccalaureat.util;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Properties;

public class ConfigWriter {

    private static final Path USER_CONFIG_PATH = Paths.get(System.getProperty("user.home"), 
                                                           ".baccalaureat", 
                                                           "config.properties");

    /**
     * Initialise le fichier de configuration utilisateur s'il n'existe pas
     */
    private static void initUserConfig() {
        try {
            // Créer le dossier si nécessaire
            Files.createDirectories(USER_CONFIG_PATH.getParent());
            
            if (!Files.exists(USER_CONFIG_PATH)) {
                // Copier la config par défaut depuis les resources
                try (InputStream defaultConfig = ConfigWriter.class.getResourceAsStream("/config.properties");
                     OutputStream out = new FileOutputStream(USER_CONFIG_PATH.toFile())) {
                    
                    if (defaultConfig != null) {
                        defaultConfig.transferTo(out);
                    } else {
                        // Créer une config minimale si le fichier resource n'existe pas
                        Properties defaultProps = getDefaultProperties();
                        defaultProps.store(out, "Configuration par défaut du Baccalauréat");
                    }
                }
            }
        } catch (Exception e) {
            throw new RuntimeException("Impossible d'initialiser la configuration utilisateur", e);
        }
    }

    /**
     * Définit une valeur dans la configuration utilisateur
     */
    public static void set(String key, String value) {
        try {
            initUserConfig();
            
            Properties props = new Properties();
            try (InputStream in = Files.newInputStream(USER_CONFIG_PATH)) {
                props.load(in);
            }
            
            props.setProperty(key, value);
            
            try (OutputStream out = new FileOutputStream(USER_CONFIG_PATH.toFile())) {
                props.store(out, "Mis à jour par l'application");
            }
            
            // Recharger la configuration dans Config
            Config.reload();
            
        } catch (Exception e) {
            throw new RuntimeException("Impossible de sauvegarder la configuration: " + e.getMessage(), e);
        }
    }

    /**
     * Récupère le chemin du fichier de configuration utilisateur
     */
    public static Path getUserConfigPath() {
        return USER_CONFIG_PATH;
    }

    /**
     * Propriétés par défaut
     */
    private static Properties getDefaultProperties() {
        Properties props = new Properties();
        props.setProperty("validation.mode", "RELAX");
        props.setProperty("validation.language", "FR");
        props.setProperty("api.dictionary.url.en", "https://api.dictionaryapi.dev/api/v2/entries/en/{word}");
        props.setProperty("api.wikidata.search", "https://www.wikidata.org/w/api.php?action=wbsearchentities&search={query}&language=fr&format=json&limit=1");
        props.setProperty("api.wikidata.entity", "https://www.wikidata.org/wiki/Special:EntityData/{id}.json");
        props.setProperty("db.url", "jdbc:sqlite:baccalaureat.db");
        props.setProperty("multi.port", "5000");
        props.setProperty("multi.timeoutSec", "60");
        props.setProperty("solo.duration", "60");
        props.setProperty("score.valid", "10");
        props.setProperty("score.unique", "20");
        props.setProperty("ui.theme", "Clair");
        props.setProperty("ui.animations", "true");
        props.setProperty("ui.sounds", "false");
        return props;
    }
}

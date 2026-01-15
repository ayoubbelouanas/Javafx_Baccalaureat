package com.pfm.baccalaureat.model.services;

import com.pfm.baccalaureat.util.Config;
import org.json.JSONArray;
import org.json.JSONObject;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;

public class ApiClient {

    private final HttpClient client = HttpClient.newHttpClient();

    /**
     * Dictionnaire (EN) : utile pour ANIMAL / METIER.
     * On lit l'URL depuis config : api.dictionary.url.en
     */
    public boolean existsInDictionary(String word) {
        try {
            String base = Config.get("api.dictionary.url.en");
            String url = base.replace("{word}", urlEncode(word.toLowerCase()));

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .GET()
                    .build();

            HttpResponse<String> response =
                    client.send(request, HttpResponse.BodyHandlers.ofString());

            return response.statusCode() == 200;

        } catch (Exception e) {
            throw new RuntimeException("API dictionnaire indisponible", e);
        }
    }

    /**
     * Wikidata : recherche une entité et vérifie son type
     * @param query Le terme à rechercher
     * @param expectedType Le type attendu (null = pas de vérification de type)
     * @return true si l'entité existe ET correspond au type attendu
     */
    public boolean existsInWikidata(String query, WikidataType expectedType) {
        try {
            // 1. Recherche de l'entité
            String searchBase = Config.get("api.wikidata.search");
            String searchUrl = searchBase.replace("{query}", urlEncode(query));

            HttpRequest searchRequest = HttpRequest.newBuilder()
                    .uri(URI.create(searchUrl))
                    .GET()
                    .header("User-Agent", "BaccalaureatJavaFX/1.0")
                    .build();

            HttpResponse<String> searchResponse =
                    client.send(searchRequest, HttpResponse.BodyHandlers.ofString());

            if (searchResponse.statusCode() != 200) return false;

            String searchBody = searchResponse.body();
            if (searchBody == null || !searchBody.contains("\"search\":[") || searchBody.contains("\"search\":[]")) {
                return false;
            }

            // 2. Si pas de vérification de type nécessaire, on s'arrête là
            if (expectedType == null || expectedType == WikidataType.ANY) {
                return true;
            }

            // 3. Extraire l'ID de l'entité trouvée
            JSONObject searchJson = new JSONObject(searchBody);
            JSONArray searchResults = searchJson.getJSONArray("search");
            
            if (searchResults.length() == 0) return false;
            
            String entityId = searchResults.getJSONObject(0).getString("id");

            // 4. Récupérer les détails de l'entité pour vérifier son type
            return checkEntityType(entityId, expectedType);

        } catch (Exception e) {
            throw new RuntimeException("API Wikidata indisponible", e);
        }
    }

    /**
     * Vérifie le type d'une entité Wikidata via son ID
     */
    private boolean checkEntityType(String entityId, WikidataType expectedType) {
        try {
            String entityBase = Config.getOrDefault("api.wikidata.entity", 
                "https://www.wikidata.org/wiki/Special:EntityData/{id}.json");
            String entityUrl = entityBase.replace("{id}", entityId);

            HttpRequest entityRequest = HttpRequest.newBuilder()
                    .uri(URI.create(entityUrl))
                    .GET()
                    .header("User-Agent", "BaccalaureatJavaFX/1.0")
                    .build();

            HttpResponse<String> entityResponse =
                    client.send(entityRequest, HttpResponse.BodyHandlers.ofString());

            if (entityResponse.statusCode() != 200) return false;

            JSONObject entityJson = new JSONObject(entityResponse.body());
            JSONObject entity = entityJson.getJSONObject("entities").getJSONObject(entityId);
            
            if (!entity.has("claims")) return false;
            
            JSONObject claims = entity.getJSONObject("claims");
            
            // P31 = "instance of" (nature de l'entité)
            if (!claims.has("P31")) return false;
            
            JSONArray instanceOfArray = claims.getJSONArray("P31");
            
            // Parcourir les valeurs de "instance of"
            for (int i = 0; i < instanceOfArray.length(); i++) {
                JSONObject claim = instanceOfArray.getJSONObject(i);
                if (!claim.has("mainsnak")) continue;
                
                JSONObject mainsnak = claim.getJSONObject("mainsnak");
                if (!mainsnak.has("datavalue")) continue;
                
                JSONObject datavalue = mainsnak.getJSONObject("datavalue");
                if (!datavalue.has("value")) continue;
                
                JSONObject value = datavalue.getJSONObject("value");
                if (!value.has("id")) continue;
                
                String instanceTypeId = value.getString("id");
                
                // Vérifier si le type correspond
                if (matchesExpectedType(instanceTypeId, expectedType)) {
                    return true;
                }
            }
            
            return false;

        } catch (Exception e) {
            System.err.println("Erreur lors de la vérification du type d'entité: " + e.getMessage());
            return false;
        }
    }

    /**
     * Vérifie si un ID Wikidata correspond au type attendu
     */
    private boolean matchesExpectedType(String wikidataId, WikidataType expectedType) {
        switch (expectedType) {
            case COUNTRY:
                // Q6256 = pays, Q3624078 = État souverain, Q7275 = État
                return wikidataId.equals("Q6256") || 
                       wikidataId.equals("Q3624078") || 
                       wikidataId.equals("Q7275");
            
            case CITY:
                // Q515 = ville, Q486972 = établissement humain, Q532 = village
                // Q1549591 = grande ville, Q7930989 = ville-État
                return wikidataId.equals("Q515") || 
                       wikidataId.equals("Q486972") || 
                       wikidataId.equals("Q532") ||
                       wikidataId.equals("Q1549591") ||
                       wikidataId.equals("Q7930989") ||
                       wikidataId.equals("Q1637706"); // Q1637706 = cité
            
            case PERSON_NAME:
                // Q5 = être humain, Q215627 = personne
                return wikidataId.equals("Q5") || 
                       wikidataId.equals("Q215627");
            
            case ANY:
            default:
                return true;
        }
    }

    /**
     * Version simplifiée pour compatibilité avec l'ancien code
     */
    public boolean existsInWikidata(String query) {
        return existsInWikidata(query, WikidataType.ANY);
    }

    /**
     * Récupère la langue configurée
     */
    public String getLanguage() {
        return Config.getOrDefault("validation.language", "FR").toUpperCase();
    }

    private String urlEncode(String s) {
        return URLEncoder.encode(s, StandardCharsets.UTF_8);
    }

    /**
     * Types d'entités Wikidata
     */
    public enum WikidataType {
        ANY,
        COUNTRY,
        CITY,
        PERSON_NAME
    }
}

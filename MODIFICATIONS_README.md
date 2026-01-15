# 🎯 Modifications apportées au projet Baccalauréat JavaFX

## 📋 Résumé des changements

Ce document détaille les modifications apportées pour résoudre les deux problèmes principaux :
1. **Page Settings non fonctionnelle**
2. **Validation incorrecte des catégories** (ex: "Arles" accepté comme pays)

---

## 🔧 1. Correction de la page Settings (100% fonctionnelle)

### Problème identifié
Le `ConfigWriter` essayait d'écrire dans `src/main/resources/config.properties`, qui est empaqueté dans le JAR et donc non modifiable au runtime.

### Solution implémentée

#### A. Nouveau système de configuration externe

**Fichier modifié : `com.pfm.baccalaureat.util.ConfigWriter.java`**
- Création d'un fichier de configuration utilisateur dans : `~/.baccalaureat/config.properties`
- Initialisation automatique avec les valeurs par défaut si le fichier n'existe pas
- Sauvegarde persistante des paramètres utilisateur
- Recharge automatique de la configuration après modification

**Fichier modifié : `com.pfm.baccalaureat.util.Config.java`**
- Système de chargement en cascade :
  1. Charge d'abord les valeurs par défaut depuis `resources/config.properties`
  2. Surcharge avec les valeurs du fichier utilisateur `~/.baccalaureat/config.properties`
- Méthode `reload()` pour rafraîchir la configuration après modification

#### B. Nouveaux paramètres ajoutés à config.properties

```properties
# Configuration du jeu solo
solo.duration=60

# Système de points
score.valid=10
score.unique=20

# Interface utilisateur
ui.theme=Clair
ui.animations=true
ui.sounds=false

# API Wikidata pour vérification du type d'entité
api.wikidata.entity=https://www.wikidata.org/wiki/Special:EntityData/{id}.json
```

### Résultat
✅ Tous les boutons de la page Settings sont maintenant 100% fonctionnels :
- **💾 Sauvegarder** : enregistre les paramètres dans le fichier utilisateur
- **↻ Réinitialiser** : restaure les valeurs par défaut
- **🗑️ Effacer cache** : vide le cache des mots validés
- **⟵ Retour au menu** : retour à l'écran principal
- **ChoiceBox et CheckBox** : tous les contrôles fonctionnent correctement

---

## 🎯 2. Validation stricte des catégories (problème "Arles")

### Problème identifié
Le système acceptait "Arles" comme réponse pour la catégorie "Pays commençant par A", alors que c'est une ville.

### Solution implémentée

#### A. Amélioration de l'API Wikidata

**Fichier modifié : `com.pfm.baccalaureat.model.services.ApiClient.java`**

##### Nouvelle méthode avec vérification de type :
```java
public boolean existsInWikidata(String query, WikidataType expectedType)
```

##### Processus de validation en 2 étapes :

**Étape 1 : Recherche de l'entité**
```
https://www.wikidata.org/w/api.php?action=wbsearchentities&search=Arles&language=fr&format=json&limit=1
```

**Étape 2 : Vérification du type via P31 (instance of)**
```
https://www.wikidata.org/wiki/Special:EntityData/Q48292.json
```

##### Types Wikidata vérifiés :

| Catégorie | IDs Wikidata vérifiés |
|-----------|------------------------|
| **COUNTRY** | Q6256 (pays), Q3624078 (État souverain), Q7275 (État) |
| **CITY** | Q515 (ville), Q486972 (établissement humain), Q532 (village), Q1549591 (grande ville), Q7930989 (ville-État), Q1637706 (cité) |
| **PERSON_NAME** | Q5 (être humain), Q215627 (personne) |

#### B. Validation renforcée dans ValidationService

**Fichier modifié : `com.pfm.baccalaureat.model.services.ValidationService.java`**

##### Nouvelles vérifications par type de catégorie :

```java
// Pour les PAYS
ok = apiClient.existsInWikidata(word.trim(), ApiClient.WikidataType.COUNTRY);
if (!ok) return new ValidationOutcome(false, false, 
    "❌ Ce n'est pas un pays (vérification Wikidata)");

// Pour les VILLES  
ok = apiClient.existsInWikidata(word.trim(), ApiClient.WikidataType.CITY);
if (!ok) return new ValidationOutcome(false, false, 
    "❌ Ce n'est pas une ville (vérification Wikidata)");

// Pour les PRÉNOMS
ok = apiClient.existsInWikidata(word.trim(), ApiClient.WikidataType.PERSON_NAME);
if (!ok) return new ValidationOutcome(false, false, 
    "Prénom non trouvé sur Wikidata");
```

### Exemple de fonctionnement

#### Cas 1 : "Arles" pour la catégorie "Pays commençant par A"
1. ✅ Commence bien par "A"
2. ✅ Passe les vérifications de base (longueur, pas de chiffres)
3. 🔍 Recherche "Arles" sur Wikidata → trouvé (Q48292)
4. 🔍 Récupération des propriétés P31 de Q48292 :
   - Q484170 (commune de France)
   - Q515 (ville)
5. ❌ **REJETÉ** : Aucun des IDs ne correspond à un pays
6. Message : **"❌ Ce n'est pas un pays (vérification Wikidata)"**

#### Cas 2 : "Algérie" pour la catégorie "Pays commençant par A"
1. ✅ Commence bien par "A"
2. ✅ Passe les vérifications de base
3. 🔍 Recherche "Algérie" sur Wikidata → trouvé (Q262)
4. 🔍 Récupération des propriétés P31 de Q262 :
   - Q6256 (pays)
   - Q3624078 (État souverain)
5. ✅ **ACCEPTÉ** : Correspond au type "pays"
6. Message : **"✅ OK (Pays validé sur Wikidata)"**

### Résultat
✅ Le système valide maintenant correctement le TYPE d'entité, pas seulement son existence
✅ "Arles" est rejeté pour la catégorie "Pays"
✅ "Algérie" est accepté pour la catégorie "Pays"
✅ "Arles" est accepté pour la catégorie "Ville"

---

## 📦 Dépendances ajoutées

**Fichier modifié : `pom.xml`**

```xml
<!-- JSON (org.json pour parsing Wikidata) -->
<dependency>
    <groupId>org.json</groupId>
    <artifactId>json</artifactId>
    <version>20240303</version>
</dependency>
```

---

## 🚀 Comment tester les modifications

### 1. Test de la page Settings

```bash
# Compiler le projet
mvn clean compile

# Lancer l'application
mvn javafx:run
```

1. Ouvrir la page **⚙️ Paramètres**
2. Modifier des valeurs (mode de validation, durée, points, etc.)
3. Cliquer sur **💾 Sauvegarder**
4. Vérifier le message : **"✅ Paramètres sauvegardés avec succès !"**
5. Le fichier de configuration est créé dans : `~/.baccalaureat/config.properties`
6. Relancer l'application : les paramètres sont conservés ✅

### 2. Test de la validation des catégories

#### Scénario 1 : Pays commençant par A
- ✅ Essayer "Algérie" → **Accepté** (pays valide)
- ✅ Essayer "Argentine" → **Accepté** (pays valide)
- ❌ Essayer "Arles" → **Rejeté** (c'est une ville)
- ❌ Essayer "Avignon" → **Rejeté** (c'est une ville)

#### Scénario 2 : Ville commençant par A
- ✅ Essayer "Arles" → **Accepté** (ville valide)
- ✅ Essayer "Avignon" → **Accepté** (ville valide)
- ❌ Essayer "Algérie" → **Rejeté** (c'est un pays)

#### Scénario 3 : Mode RELAX vs STRICT

**Mode RELAX** (dans Settings) :
- Accepte les pays/villes sans vérification API
- Plus rapide, pas besoin d'internet
- Idéal pour jouer hors ligne

**Mode STRICT** (recommandé) :
- Vérifie le type exact via Wikidata
- Élimine les confusions (pays/ville)
- Nécessite une connexion internet

---

## 📂 Fichiers modifiés

### Fichiers principaux
1. ✏️ `src/main/java/com/pfm/baccalaureat/util/Config.java` - Système de configuration avec rechargement
2. ✏️ `src/main/java/com/pfm/baccalaureat/util/ConfigWriter.java` - Écriture dans fichier utilisateur
3. ✏️ `src/main/java/com/pfm/baccalaureat/model/services/ApiClient.java` - Validation par type Wikidata
4. ✏️ `src/main/java/com/pfm/baccalaureat/model/services/ValidationService.java` - Logique de validation renforcée
5. ✏️ `src/main/resources/config.properties` - Ajout de nouveaux paramètres
6. ✏️ `pom.xml` - Ajout de la dépendance org.json

### Fichiers inchangés
- ✅ `SettingsController.java` - Fonctionne maintenant correctement avec le nouveau système
- ✅ `settings.fxml` - Tous les contrôles sont fonctionnels
- ✅ Structure de la base de données - Inchangée 

---

## 🎯 Avantages des modifications

### Système de configuration
✅ **Persistant** : Les paramètres survivent aux redémarrages
✅ **Sûr** : Fichier externe, pas de modification du JAR
✅ **Portable** : Fonctionne sur Windows, Linux, macOS
✅ **Réversible** : On peut supprimer `~/.baccalaureat/` pour tout réinitialiser

### Validation des catégories
✅ **Précise** : Vérifie le type exact d'entité (pays vs ville)
✅ **Robuste** : Utilise les données structurées de Wikidata
✅ **Flexible** : Mode RELAX pour jouer sans internet
✅ **Extensible** : Facile d'ajouter d'autres types (animaux, métiers, etc.)

---

## 🐛 Dépannage

### Problème : "Impossible de sauvegarder la configuration"
**Cause** : Permissions insuffisantes sur le dossier home
**Solution** : Vérifier les droits sur `~/.baccalaureat/`

### Problème : "API Wikidata indisponible"
**Cause** : Pas de connexion internet ou Wikidata down
**Solution** : 
- Passer en mode RELAX dans les paramètres
- Vérifier la connexion internet

### Problème : Validation trop stricte / trop laxiste
**Solution** : Ajuster le mode dans Settings
- **RELAX** : Accepte facilement les réponses (offline)
- **STRICT** : Vérifie précisément via API (online)

---

## 📝 Notes techniques

### Performance
- La vérification du type nécessite **2 requêtes HTTP** par mot inconnu :
  1. Recherche de l'entité (rapide)
  2. Récupération des propriétés P31 (moyenne)
- **Solution** : Cache local des mots validés (déjà implémenté)
- Les mots déjà validés sont instantanés (cache SQLite)

### Sécurité
- Le fichier `~/.baccalaureat/config.properties` est en clair
- Pas de données sensibles stockées
- Peut être supprimé sans risque

### Compatibilité
- ✅ Java 17+
- ✅ JavaFX 21
- ✅ Windows, Linux, macOS

---

## 🎉 Conclusion

Les deux problèmes sont maintenant **résolus** :

1. ✅ **Page Settings 100% fonctionnelle** avec sauvegarde persistante
2. ✅ **Validation stricte des catégories** : "Arles" n'est plus accepté comme pays


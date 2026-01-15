# 🎮 Jeu du Baccalauréat - Version 2.0

## ✅ Améliorations Réalisées

### 1. 🌐 Modes Multijoueur (Host & Join)
- ✅ **Mode Host** : Création de serveur TCP fonctionnelle avec logs en temps réel
- ✅ **Mode Join** : Connexion client robuste avec gestion d'erreurs
- ✅ **Communication** : Protocole JSON fiable entre serveur et clients
- ✅ **Thread Management** : Gestion propre des threads avec ExecutorService
- ✅ **Synchronisation** : Envoi et réception des réponses en temps réel
- ✅ **Scores** : Calcul et broadcast des scores à tous les joueurs

### 2. 🎯 Système de Validation Amélioré
#### Nouvelle fonctionnalité : **Vérification de correspondance Catégorie ↔ Type de mot**

Le système vérifie maintenant que le mot entré correspond bien au type de catégorie :

- **Pays** : Pas de chiffres, minimum 3 lettres
- **Ville** : Pas de chiffres, minimum 2 lettres
- **Prénom** (Fille/Garçon) : Pas de chiffres, uniquement des lettres, minimum 2 lettres
- **Animal** : Pas de chiffres, minimum 3 lettres
- **Métier** : Pas de chiffres, minimum 3 lettres
- **Générique** : Minimum 2 lettres

Messages d'erreur clairs :
- ❌ "Un pays ne peut pas contenir de chiffres"
- ❌ "Un prénom contient uniquement des lettres"
- etc.

### 3. 🎨 Interface Utilisateur Redesignée

#### Page d'Accueil
- Gradient coloré (violet/mauve)
- Titre stylisé avec emoji 📝
- Cartes blanches avec ombres élégantes
- Boutons modernisés avec effets hover
- Choix de langue intégré

#### Pages de Jeu
- **Solo** : Interface claire avec timer visible, affichage des scores
- **Multi Host** : Configuration serveur intuitive avec logs
- **Multi Join** : Formulaire de connexion élégant
- **Multi Game** : Interface de jeu synchronisée

#### Design System
- Palette de couleurs cohérente (bleu, vert, rouge)
- Typographie moderne (Segoe UI)
- Ombres et bordures arrondies
- Effets de hover interactifs
- Badges pour lettre et timer

### 4. ⚙️ Page Paramètres Fonctionnelle

Nouvelle page complète avec :

#### Validation
- Mode : RELAX / STRICT
- Langue : FR / EN

#### Multijoueur
- Port par défaut
- Durée par défaut (secondes)

#### Configuration du jeu
- Durée solo
- Points mot valide
- Points mot unique

#### Apparence
- Thème : Clair / Sombre / Bleu
- Animations activées
- Effets sonores

#### Actions
- 💾 Sauvegarder les paramètres
- ↻ Réinitialiser aux valeurs par défaut
- 🗑️ Effacer le cache des mots validés

### 5. 🐛 Corrections de Bugs

- ✅ Ajout de la méthode `clearAll()` dans WordDAO pour effacer le cache
- ✅ Connexion du bouton Paramètres au contrôleur
- ✅ Gestion propre des threads dans le serveur/client
- ✅ Validation des entrées numériques dans Settings
- ✅ Synchronisation des ressources FXML/CSS

### 6. 📁 Structure du Projet

```
baccalaureat-javafx/
├── src/main/
│   ├── java/com/pfm/baccalaureat/
│   │   ├── app/                    # MainApp
│   │   ├── controller/             # 7 contrôleurs (+ SettingsController)
│   │   ├── model/
│   │   │   ├── dao/               # Accès base de données
│   │   │   ├── entities/          # Category, ValidatedWord
│   │   │   └── services/          # Validation, Score, API
│   │   ├── multiplayer/
│   │   │   ├── client/            # GameClient
│   │   │   ├── server/            # GameServer
│   │   │   ├── net/               # LineSocket
│   │   │   └── protocol/          # Messages JSON
│   │   └── util/                  # Config, DB
│   └── resources/
│       ├── fxml/                   # 8 fichiers FXML (+ settings.fxml)
│       └── css/                    # style.css amélioré
└── pom.xml
```

## 🚀 Utilisation

### Mode Solo
1. Cliquer sur "Mode Solo"
2. Remplir les mots pour chaque catégorie
3. Valider avant la fin du timer
4. Voir le score et les détails

### Mode Multijoueur

#### Héberger une partie
1. Cliquer sur "Mode Multijoueur" → "Créer une partie"
2. Configurer le port et la durée
3. Démarrer le serveur
4. Partager votre IP aux autres joueurs

#### Rejoindre une partie
1. Cliquer sur "Mode Multijoueur" → "Rejoindre une partie"
2. Entrer l'IP du serveur, le port et votre pseudo
3. Rejoindre et jouer !

### Paramètres
1. Cliquer sur "Paramètres"
2. Ajuster les réglages selon vos préférences
3. Sauvegarder

## 📊 Technologies Utilisées

- **JavaFX 21** : Interface graphique
- **SQLite** : Base de données locale
- **Gson** : Sérialisation JSON
- **Java 17** : Langage de programmation
- **Maven** : Gestion des dépendances

## 🎓 Points Techniques Notables

1. **Streams & Lambda** : Utilisation extensive dans GameServer et clients
2. **Threading** : ExecutorService pour gestion propre des threads
3. **Protocol JSON** : Communication structurée client/serveur
4. **DAO Pattern** : Abstraction de l'accès aux données
5. **Service Layer** : Logique métier séparée
6. **FXML + CSS** : Séparation présentation/logique
7. **Validation robuste** : Vérification de cohérence catégorie/mot

## 📝 Notes

- Les modes Host et Join sont **pleinement fonctionnels**
- La validation catégorie est **intelligente et contextuelle**
- L'interface est **moderne et intuitive**
- Les paramètres sont **persistants** (config.properties)
- Le code est **bien structuré** et maintenable

---

**Version** : 2.0  
**Mess** : Drari 3ndkom aya question oula modifs bghini nzidha ghoulha liya  
**Créé avec** : JavaFX / TCP Socket

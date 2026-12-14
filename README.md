# ECOCITY – Application Java / JavaFX pour une ville durable

Projet intégré COO + POO (2BI). Application de bureau qui connecte **citoyens** et **agents municipaux**
autour des équipements urbains durables du Grand Tunis : poubelles intelligentes, conteneurs de recyclage,
stations de vélos et bornes de recharge électrique.

## Lancer l'application
Prérequis : JDK 17+ et Maven.

    mvn javafx:run

Sans Maven (JavaFX SDK téléchargé sur gluonhq.com/products/javafx) :

    javac -encoding UTF-8 --module-path <JAVAFX_LIB> --add-modules javafx.controls -d out $(find src/main/java -name "*.java")
    cp src/main/resources/style.css out/
    java --module-path <JAVAFX_LIB> --add-modules javafx.controls -cp out tn.ecocity.ui.MainApp

Dans IntelliJ : ouvrir `pom.xml` comme projet Maven, puis exécuter `tn.ecocity.ui.MainApp`
(ou `mvn javafx:run`).

## Comptes de démonstration
| Profil | E-mail | Mot de passe |
|---|---|---|
| Citoyen | amine@ecocity.tn | 1234 |
| Citoyen | sarra@ecocity.tn | 1234 |
| Agent municipal | agent@ecocity.tn | admin |

Un nouveau citoyen peut aussi s'inscrire depuis l'écran de connexion.

## Innovations
- **Carte interactive en direct** (Canvas JavaFX) : chaque équipement est un point vert / orange / rouge ; clic = détails.
- **Simulation temps réel** (Timeline) : les poubelles se remplissent, les batteries se déchargent, des pannes surviennent ; alertes dans un journal. Chaque famille d'équipements redéfinit `simulerEvolution()` (polymorphisme).
- **Tournée de maintenance optimisée** : plus proche voisin + amélioration 2-opt, affichée sur la carte avec le gain de distance, puis exécutable en un clic.
- **Badges** de gamification pour les citoyens : chaque constante de l'énumération `Badge` porte sa propre condition.

## Écrans JavaFX (6)
1. **Connexion / inscription** (`LoginView`)
2. **Tableau de bord** : KPI, graphique d'utilisation, classement (`DashboardView`)
3. **Équipements** : filtre, recherche, équipement le plus proche, maintenance (`EquipementsView`)
4. **Mes actions** (citoyen) : recyclage, vélo, covoiturage, calcul d'impact en direct (`ActionsView`)
5. **Carte en direct** : carte, simulation, tournée optimisée (`CarteView`)
6. **Signalements** : création par le citoyen, traitement par l'agent (`SignalementsView`)

## Architecture (packages)
- `tn.ecocity.model` : classes métier, interfaces, énumérations
- `tn.ecocity.service` : `EcoCityService` (singleton) + `DonneesDemo`
- `tn.ecocity.ui` : application JavaFX

## Où sont les concepts POO ?
| Concept | Où |
|---|---|
| Encapsulation | attributs `private` + validation dans constructeurs/setters (`EquipementUrbain`, `PointCollecte`, `Utilisateur`...) ; liste d'actions renvoyée en lecture seule (`Citoyen.getActions`) ; mot de passe haché |
| Héritage | `EquipementUrbain → PointCollecte → PoubelleIntelligente / ConteneurRecyclage` ; `EquipementUrbain → StationMobilite → StationVelo / BorneRecharge` ; `ActionEcologique → Trajet → TrajetVelo / Covoiturage` ; `Utilisateur → Citoyen / AgentMunicipal` (3 niveaux) |
| Polymorphisme (suite) | `simulerEvolution()` redéfinie par `PointCollecte`, `PoubelleIntelligente`, `StationMobilite`, `StationVelo`, `BorneRecharge` ; `Simulateur` ne connaît que `EquipementUrbain` |
| Polymorphisme | `@Override` de `getType()`, `getDetails()`, `necessiteMaintenance()`, `calculerCO2Economise()`, `getRole()`... ; listes `List<EquipementUrbain>` et `List<ActionEcologique>` traitées via le type parent (tableaux, statistiques, maintenance globale) |
| Interfaces | `Localisable` (équipement le plus proche), `Maintenable` (maintenance globale), `Mesurable` (calcul de l'impact), `Vue` (écrans JavaFX) |
| JavaFX | package `ui`, feuille de style `style.css` |

## Dépassement des seuils minimaux (équipe de 6)
Classes métier : 20 (min. 6 pour 5 membres, 8 pour 6) · niveaux d'héritage : 3 (min. 3) · interfaces utilisées : 3 + `Vue` (min. 2) · écrans : 6 (min. 3 pour 5 membres, 4 pour 6).

## Travail en équipe avec Git
- Un dépôt partagé, ajouter les deux paires d'enseignantes comme collaboratrices.
- Une branche par fonctionnalité, **chaque membre commit avec son propre compte**, messages explicites
  (`feat(model): ajout de StationVelo`), ne jamais réécrire l'historique (`push --force` interdit).

## Pistes d'extension
Persistance (fichiers JSON/CSV ou base SQLite via JDBC), carte interactive, export PDF des statistiques.

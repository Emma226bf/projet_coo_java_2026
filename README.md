# Gestion d'un parking payant

Application de bureau en Java (Swing) avec une base de données SQLite.
Projet du groupe 5, Licence 3 Réseaux et Systèmes Informatiques, IST, année académique 2026-2027.

L'application enregistre les entrées et les sorties des véhicules, calcule le montant à payer et gère les abonnés, les places et les tarifs.

## Lancer l'application

Il faut avoir Java 17 ou une version plus récente, Visual Studio Code et l'extension « Extension Pack for Java ».

1. Télécharger le projet :
   ```
   git clone https://github.com/Emma226bf/projet_coo_java_2026.git
   ```
2. Dans Visual Studio Code, ouvrir le dossier `projet_coo_java_2026` (le dossier du projet lui-même, et non le dossier qui le contient).
3. Attendre que l'extension Java ait fini de charger le projet.
4. Ouvrir `src/presentation/Accueil.java` et cliquer sur **Run**.

La base de données `BaseDeDonnées/parkingdb.db` contient déjà les tarifs, les places et les comptes de test, ainsi que quelques essais : des entrées et des sorties du 31 décembre 2026, une voiture et une moto encore garées, et deux abonnés.
Si besoin, `src/donnees/DonneesTest.java` permet de remettre les tarifs, les places et les comptes.

Avec IntelliJ IDEA : marquer seulement le dossier `src` comme « Sources Root », puis ajouter `BaseDeDonnées/sqlite-jdbc-3.55.0.0.jar` comme bibliothèque.

## Se connecter

| Rôle | Numéro | Mot de passe |
|---|---|---|
| Agent | `agent1` | `1234` |
| Responsable | `chef1` | `1234` |

L'application ouvre l'accueil qui correspond au rôle. Pour changer de compte, il faut fermer l'application et la relancer.

## Ce que peut faire l'agent

| Onglet | Actions |
|---|---|
| Entrée | Saisir l'immatriculation, choisir le type et une place libre, puis enregistrer l'entrée. Un numéro de ticket est créé. |
| Sortie | Rechercher le véhicule par ticket ou par immatriculation, voir la durée et le montant, puis valider la sortie. La place est libérée. |
| Abonnement | Voir, rechercher, ajouter, modifier et renouveler les abonnements. |

## Ce que peut faire le responsable

| Onglet | Actions |
|---|---|
| Stats | Voir l'état des places, le taux d'occupation, les abonnés valides et les recettes du jour ou du mois. |
| Historique | Rechercher tous les passages d'un véhicule avec son immatriculation. |
| Places | Rechercher, ajouter, modifier et supprimer une place. |
| Tarifs | Voir et modifier le prix de l'heure et de l'abonnement. |

## Le lien entre l'agent et le responsable

Les deux rôles utilisent la même base de données. Ce que l'un enregistre, l'autre le retrouve de son côté.

| Action | Résultat |
|---|---|
| L'agent enregistre une entrée | Le responsable voit la place occupée et le passage dans l'historique |
| L'agent valide une sortie | Le montant s'ajoute aux recettes et la place redevient libre |
| L'agent ajoute un abonnement | L'abonné est compté dans les statistiques et le montant s'ajoute aux recettes |
| Le responsable ajoute une place | L'agent peut la choisir à l'entrée |
| Le responsable change un tarif | Le nouveau prix est utilisé pour les sorties et les abonnements suivants |

**Exemple à essayer :** se connecter avec `agent1`, enregistrer l'entrée puis la sortie d'une voiture, et relancer l'application avec `chef1`. Les 200 FCFA s'ajoutent aux recettes du jour dans l'onglet Stats.

## Règles appliquées

| Type | Prix par heure | Abonnement d'un mois |
|---|---|---|
| Moto | 100 FCFA | 10 000 FCFA |
| Voiture | 200 FCFA | 25 000 FCFA |
| Camion | 400 FCFA | 60 000 FCFA |

- Toute heure commencée est due, avec une heure au minimum.
- Un véhicule avec un abonnement valide ne paie pas à la sortie.
- Une place n'accepte qu'un type de véhicule et ne reçoit qu'un véhicule à la fois.
- Le sujet ne donne pas le prix de l'abonnement d'un camion : le groupe l'a fixé à 60 000 FCFA.

## Organisation du projet

| Dossier | Contenu |
|---|---|
| `src/presentation` | Les écrans |
| `src/metier` | Les classes et les règles du parking |
| `src/donnees` | La lecture et l'écriture dans la base |
| `src/requettes` | La vérification du compte à la connexion |
| `BaseDeDonnées` | La base SQLite et le pilote JDBC |
| `Diagrammes` | Le diagramme de cas d'utilisation et le diagramme de classes |

## Membres du groupe 5

- IDOGO Emmanuel Azhoulougou
- KOURAOGO Ibrahim
- DABRE Abdoul Kabirou
- TAPSOBA Wend-toé Jonathan
- BAKIS Anaïs Jennyfer

# ResaLab — MVP console (Java POO)

Réservation de salles et de matériel informatique, en Java pur (aucune bibliothèque).

## Lancer
```
javac -encoding UTF-8 -d out src/resalab/*.java
java -cp out resalab.Main          # application console
java -cp out resalab.TestResaLab   # tests (OK / ERREUR)
```

## Par où commencer ?
Lire les fichiers dans cet ordre, du plus simple au plus complet :
1. `Utilisateur` : une classe simple (attributs, constructeur, getters).
2. `Ressource`, puis `Salle` et `Materiel` : l'héritage.
3. `Reservation` : relie un utilisateur et une ressource.
4. `StockageReservations`, puis `StockageTableau` : l'interface et son implémentation.
5. `GestionReservations` : les règles.
6. `Main` : le menu.

## Où voir chaque notion du cours ?
| Notion | Où regarder |
| --- | --- |
| Encapsulation (`private` + getters) | `Utilisateur` |
| Attribut `static` | `compteur` dans `Ressource` |
| Constante `static final` | les rôles dans `Utilisateur` |
| Classe abstraite | `Ressource` |
| Héritage, `super(...)` | `Salle`, `Materiel` |
| Redéfinition (`@Override`) | `afficher()` dans `Salle` et `Materiel` |
| Surcharge | les 2 constructeurs de `Salle`, les 2 `rechercher()` |
| Interface | `StockageReservations` |
| Polymorphisme | `afficherRessources()` dans `GestionReservations` |
| `instanceof` et cast | `chercherErreur()` dans `GestionReservations` |
| Tableau + compteur | `StockageTableau` |

## Classes
| Classe | Rôle |
| --- | --- |
| `Utilisateur` | nom, email, rôle (ETUDIANT / ENSEIGNANT / ADMIN en constantes) |
| `Ressource` (abstraite) | id auto (`static`), nom, localisation, active ; `estReservablePar()` et `afficher()` abstraites |
| `Salle` extends Ressource | capacité, type ; 2 constructeurs ; un étudiant ne réserve pas un AMPHI |
| `Materiel` extends Ressource | catégorie, n° de série ; non réservable si en panne |
| `Reservation` | créneau (jour + heures entières), effectif, statut ; `chevauche()` |
| `StockageReservations` (interface) | ajouter / trouver / lister / taille |
| `StockageTableau` | implémentation avec `Reservation[100]` + compteur `nb` |
| `GestionReservations` | règles métier, réserver / valider / refuser / annuler, `rechercher()` surchargée |
| `Main` | menu console (`Scanner` + `switch`), données de démo |

## Règles métier
- Créneau entre 8h et 18h, 4h maximum, début < fin ; jour au format AAAA-MM-JJ.
- Pas de chevauchement avec une réservation EN_ATTENTE ou VALIDEE sur la même ressource.
- Salle : effectif <= capacité. Matériel en panne : refusé.
- Étudiant → EN_ATTENTE (l'admin valide ou refuse). Enseignant / admin → VALIDEE directement.
- Seul le demandeur ou un admin peut annuler.

Notions hors programme volontairement évitées : enum, ArrayList, exceptions, java.time.

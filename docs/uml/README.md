# ResaLab — Diagrammes UML (conception)

Ces diagrammes sont faits **pendant la conception, avant le code**, à partir du cahier des charges (`Cahier des charges — ResaLab (Java + UML).pdf`). Ils citent les besoins **BF-xx** et les règles **RG-xx**. C'est ensuite le code Java qui doit suivre ces diagrammes.

| # | Diagramme | Scénario du cahier des charges |
| --- | --- | --- |
| 1 | [Cas d'utilisation](#1-diagramme-de-cas-dutilisation) | tous les besoins BF-01 à BF-45 |
| 2 | [Séquence — un étudiant réserve une salle](#2-séquence-1--un-étudiant-réserve-une-salle) | 5.1 |
| 3 | [Séquence — réservation répétée d'un enseignant](#3-séquence-2--un-enseignant-réserve-une-salle-sur-plusieurs-semaines) | 5.2 |
| 4 | [Séquence — emprunt et retour de matériel](#4-séquence-3--un-étudiant-emprunte-puis-rend-du-matériel) | 5.3 |
| 5 | [Séquence — statistiques d'occupation](#5-séquence-4--ladministrateur-suit-loccupation) | 5.4 |
| 6 | [Diagramme de classes](#6-diagramme-de-classes) | toute l'application |
| 7 | [sd Authentification](#7-sd-authentification) | BF-01, référencé (`ref`) par les séquences 1 à 4 |
| 8 | [sd Vérifier disponibilité et règles](#8-sd-vérifier-disponibilité-et-règles) | le cas «include», référencé (`ref`) par les séquences 1 à 3 |

## Les fragments `ref`

Un fragment **`ref`** remplace une suite de messages par un renvoi vers un autre diagramme de séquence (`sd`). On l'utilise pour les interactions qui reviennent dans plusieurs scénarios :

- **`ref Authentification`** : au début de chaque séquence, l'acteur se connecte. Le détail est dans *sd Authentification*.
- **`ref Vérifier disponibilité et règles`** : avant d'enregistrer une demande, le système vérifie les règles. C'est le cas d'utilisation inclus («include») du diagramme de cas d'utilisation. Le détail est dans *sd Vérifier disponibilité et règles*.

## Les participants des séquences

| Participant | Rôle |
| --- | --- |
| Acteurs (Étudiant, Enseignant, Technicien, Administrateur) | les utilisateurs du cahier des charges |
| `:Interface` | l'écran par lequel l'acteur dialogue avec le système (console ou web, ce n'est pas décidé à ce stade) |
| `:GestionReservations` | le contrôleur : il reçoit les demandes et applique les règles de gestion |
| `:Reservation`, `:Emprunt`, `:Salle`, `:Materiel`, `:Ressource`, `:Utilisateur` | les objets métier du diagramme de classes |

---

## 1. Diagramme de cas d'utilisation

![Diagramme de cas d'utilisation](img/01-cas-utilisation.png)

- Les quatre acteurs **héritent** d'Utilisateur (flèche à triangle vide). Ils ont donc tous accès aux 5 cas communs.
- **«include»** : chaque demande (salle ou matériel, étudiant ou enseignant) passe **obligatoirement** par « Vérifier disponibilité et règles ».
- **«extend»** : la réservation répétée (BF-21) est une option de la réservation d'un cours / TP (BF-20).

## 2. Séquence 1 — un étudiant réserve une salle

![Séquence 1](img/02-sequence-reserver-salle.png)

## 3. Séquence 2 — un enseignant réserve une salle sur plusieurs semaines

![Séquence 2](img/03-sequence-reservation-repetee.png)

## 4. Séquence 3 — un étudiant emprunte puis rend du matériel

![Séquence 3](img/04-sequence-emprunt-materiel.png)

## 5. Séquence 4 — l'administrateur suit l'occupation

![Séquence 4](img/05-sequence-statistiques.png)

## 6. Diagramme de classes

![Diagramme de classes](img/06-diagramme-classes.png)

- `GestionReservations` est le **contrôleur** : il gère les utilisateurs, les ressources, les réservations et les notifications.
- `Ressource` est **abstraite** : une ressource est soit une `Salle`, soit un `Materiel`.
- `Emprunt` est une `Reservation` de matériel, avec en plus une date de retour prévue, une date de retour effective et l'état au retour.
- Les statuts, les rôles, les types de salle et les états du matériel sont des **énumérations**.

## 7. sd Authentification

![sd Authentification](img/07-sd-authentification.png)

## 8. sd Vérifier disponibilité et règles

![sd Vérifier disponibilité et règles](img/08-sd-verifier-regles.png)

---

## Passer de la conception au code

La version console déjà commencée dans `ResaLab/src/resalab` doit maintenant suivre ces diagrammes. Choix d'implémentation déjà faits (ils ne changent pas la conception) :

- `:Interface` est réalisée par la classe `Main` (menu console avec `Scanner`).
- Les réservations sont rangées dans un `StockageTableau`, derrière l'interface Java `StockageReservations`.
- Les énumérations sont codées avec des constantes `static final String`, comme vu en cours.

Écarts entre la conception et le code actuel :

| Classe | À ajouter ou modifier dans le code | Pour |
| --- | --- | --- |
| `GestionReservations` | heure de fin à **19 h** (le code met 18 h) | RG-02 |
| `GestionReservations` | la limite de 4 h ne concerne que les **étudiants** | RG-04 |
| `GestionReservations` | limites par étudiant : 2 réservations actives, 1 emprunt actif ; suspension | RG-05, RG-10 |
| `GestionReservations` | `connecter()`, `reserverRepetee()`, `demanderEmprunt()`, `enregistrerSortie()`, `enregistrerRetour()`, `listerRetards()`, `refuserDemandesExpirees()`, `calculerOccupation()`, `consulterHistorique()`, `notifier()` ; `refuser()` avec un motif | BF-01, BF-21, BF-11, BF-31 à BF-34, RG-12, BF-44, BF-43, BF-12, BF-42 |
| `Utilisateur` | rôle technicien, `motDePasse`, `actif`, `nbRetards`, `finSuspension` | BF-01, BF-40, RG-10, BF-45 |
| `Salle` | `nbPostes`, `videoprojecteur` | 2.1 du cahier |
| `Materiel` | `etat` (DISPONIBLE, PRETE, EN_PANNE, EN_MAINTENANCE) au lieu du booléen `enPanne` | BF-33, RG-08 |
| `Reservation` | statuts `EN_COURS`, `TERMINEE`, `EN_RETARD` ; `motif`, `motifRefus` | statuts du cahier, BF-42 |
| **`Emprunt`** (nouvelle) | hérite de `Reservation` | BF-11, BF-31, BF-32, RG-09 |
| **`Notification`** (nouvelle) | message envoyé à un utilisateur | BF-12, RG-08 |

---

## Modifier les diagrammes

```
docs/uml/
├── README.md
├── build.sh         régénère toutes les images
├── img/             PNG (pour le rapport) et SVG
└── src/
    ├── 01-cas-utilisation.py   dessine le diagramme de cas d'utilisation
    ├── 02 à 08 *.mmd           diagrammes Mermaid (séquences, classes, sd)
    └── refs.py                 transforme les blocs « critical § » en fragments ref
```

Mermaid ne connaît pas le fragment `ref`. Dans les `.mmd`, il est écrit comme ceci, puis `refs.py` le redessine en vrai `ref` UML :

```
critical §Authentification
    Note over E,G: ¤voir sd Authentification
end
```

Pour régénérer les images (il faut `python3`, `@mermaid-js/mermaid-cli` et `librsvg`) :

```bash
./docs/uml/build.sh
```

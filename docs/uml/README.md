# ResaLab — Diagrammes UML

Ces diagrammes suivent le cahier des charges (`Cahier des charges — ResaLab (Java + UML).pdf`) : les besoins **BF-xx** et les règles **RG-xx** y sont cités.

| # | Diagramme | Scénario du cahier des charges |
| --- | --- | --- |
| 1 | [Cas d'utilisation](#1-diagramme-de-cas-dutilisation) | tous les besoins BF-01 à BF-45 |
| 2 | [Séquence — un étudiant réserve une salle](#2-séquence--un-étudiant-réserve-une-salle) | 5.1 |
| 3 | [Séquence — réservation répétée d'un enseignant](#3-séquence--un-enseignant-réserve-une-salle-sur-plusieurs-semaines) | 5.2 |
| 4 | [Séquence — emprunt et retour de matériel](#4-séquence--un-étudiant-emprunte-puis-rend-du-matériel) | 5.3 |
| 5 | [Séquence — statistiques d'occupation](#5-séquence--ladministrateur-suit-loccupation) | 5.4 |
| 6 | [Diagramme de classes](#6-diagramme-de-classes) | toute l'application |

## Organisation du dossier

```
docs/uml/
├── README.md        ce fichier
├── img/             les diagrammes en image (PNG pour le rapport, SVG pour l'écran)
└── src/             les sources à modifier
    ├── 01-cas-utilisation.py     génère img/01-cas-utilisation.svg
    └── 02 à 06 *.mmd             diagrammes Mermaid (séquence et classes)
```

**Modifier un diagramme Mermaid :** ouvrir le fichier `.mmd`, coller son contenu sur [mermaid.live](https://mermaid.live), modifier, puis exporter en PNG ou SVG. GitHub affiche aussi le Mermaid directement dans un fichier `.md`.

**Régénérer les images en local** (avec `@mermaid-js/mermaid-cli` et `librsvg`) :

```bash
cd docs/uml
python3 src/01-cas-utilisation.py img/01-cas-utilisation.svg
rsvg-convert -z 1.5 img/01-cas-utilisation.svg -o img/01-cas-utilisation.png
for f in src/*.mmd; do
  b=$(basename "$f" .mmd)
  mmdc -i "$f" -o "img/$b.svg" -b white
  mmdc -i "$f" -o "img/$b.png" -b white -s 2
done
```

---

## 1. Diagramme de cas d'utilisation

![Diagramme de cas d'utilisation](img/01-cas-utilisation.png)

- Les quatre acteurs **héritent** d'Utilisateur (flèche à triangle vide). Ils ont donc tous accès aux 5 cas communs.
- **«include»** : chaque demande (salle ou matériel, étudiant ou enseignant) passe **obligatoirement** par « Vérifier disponibilité et règles ».
- **«extend»** : la réservation répétée (BF-21) est une option de la réservation d'un cours / TP (BF-20).

## 2. Séquence — un étudiant réserve une salle

![Séquence 1](img/02-sequence-reserver-salle.png)

Source : [`src/02-sequence-reserver-salle.mmd`](src/02-sequence-reserver-salle.mmd)

## 3. Séquence — un enseignant réserve une salle sur plusieurs semaines

![Séquence 2](img/03-sequence-reservation-repetee.png)

Source : [`src/03-sequence-reservation-repetee.mmd`](src/03-sequence-reservation-repetee.mmd)

## 4. Séquence — un étudiant emprunte puis rend du matériel

![Séquence 3](img/04-sequence-emprunt-materiel.png)

Source : [`src/04-sequence-emprunt-materiel.mmd`](src/04-sequence-emprunt-materiel.mmd)

## 5. Séquence — l'administrateur suit l'occupation

![Séquence 4](img/05-sequence-statistiques.png)

Source : [`src/05-sequence-statistiques.mmd`](src/05-sequence-statistiques.mmd)

## 6. Diagramme de classes

![Diagramme de classes](img/06-diagramme-classes.png)

Source : [`src/06-diagramme-classes.mmd`](src/06-diagramme-classes.mmd)

Le diagramme reprend les classes déjà codées dans `ResaLab/src/resalab` (mêmes noms, mêmes attributs, mêmes choix du cours : constantes `static final` à la place des `enum`, tableaux + compteur à la place des `ArrayList`). Il ajoute ce que le cahier des charges demande et que le code n'a pas encore.

### Ce qu'il reste à coder pour suivre le diagramme

| Classe | À ajouter ou modifier | Pour |
| --- | --- | --- |
| `GestionReservations` | `HEURE_MAX` passe de 18 à **19** | RG-02 |
| `GestionReservations` | la limite de 4 h ne s'applique qu'aux **étudiants** (aujourd'hui : à tout le monde) | RG-04 |
| `GestionReservations` | limites par étudiant : 2 réservations actives, 1 matériel emprunté | RG-05 |
| `GestionReservations` | `reserverRepetee()`, `demanderEmprunt()`, `enregistrerSortie()`, `enregistrerRetour()`, `listerRetards()`, `refuserDemandesExpirees()`, `afficherOccupation()`, `afficherHistorique()`, `notifier()` ; `refuser()` reçoit un motif | BF-21, BF-11, BF-31 à BF-34, RG-12, BF-44, BF-43, BF-12, BF-42 |
| `Utilisateur` | rôle `TECHNICIEN`, `motDePasse`, `actif`, `nbRetards`, `finSuspension` et leurs méthodes | BF-01, BF-40, RG-10, BF-45 |
| `Salle` | `nbPostes`, `videoprojecteur` | 2.1 du cahier |
| `Materiel` | `etat` (DISPONIBLE, PRETE, EN_PANNE, EN_MAINTENANCE) remplace le booléen `enPanne` | BF-33, RG-08 |
| `Reservation` | statuts `EN_COURS` et `TERMINEE`, attributs `motif` et `motifRefus` | statuts du cahier, BF-42 |
| **`Emprunt`** (nouvelle) | hérite de `Reservation` : date de retour prévue / effective, état au retour, technicien, statut `EN_RETARD` | BF-11, BF-31, BF-32, RG-09 |
| **`Notification`** (nouvelle) | message envoyé à un utilisateur dans l'application | BF-12, RG-08 |

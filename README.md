# Carrefour

Un carrefour vu du dessus. Des voitures, des bus et des camions arrivent des quatre côtés, font la queue au feu rouge, puis traversent au vert.

## Lancement

Pour lancer l'application, exécuter la commande suivante :

```
mvn javafx:run
```

Pendant la simulation, les touches suivantes sont disponibles :

| Touche | Action |
| --- | --- |
| Espace | Met en pause ou relance |
| Échap | Quitte |

## Tests

Pour lancer les tests, exécuter la commande suivante :

```
mvn test
```

## Classes

### Package `model`

- `Intersection` : Le carrefour complet. Il crée les quatre voies, fait jouer un tour (feux, puis véhicules voie par voie, puis arrivées) et calcule les statistiques.
- `Lane` : Une voie, c'est-à-dire une rangée de cases numérotées dans le sens de la marche. Elle garde ses véhicules dans l'ordre, calcule les cases libres devant chacun et retire ceux qui sont sortis.
- `Vehicle` : Un véhicule, avec son type, la position de son avant, sa vitesse et le tour de son arrivée. Il applique les quatre étapes de la conduite.
- `VehicleType` : Enum des trois types (longueur, vitesse maximale, part des arrivées), avec le tirage au hasard d'un type.
- `TrafficLights` : Les feux. Ils comptent les tours et passent à la phase suivante quand la phase en cours est finie.
- `Phase` : Enum des six phases, avec leur durée, la couleur de chaque route et la phase qui suit.
- `LightColor` : Enum des trois couleurs, chacune sait si elle autorise à s'engager dans le croisement.
- `Road` : Les deux routes, horizontale et verticale.
- `Cell` : Une case de la grille (colonne, ligne).

### Package `view`

- `Main` : Ouvre la fenêtre en plein écran, gère le clavier et joue 3 tours par seconde.
- `IntersectionRenderer` : Dessine l'herbe, les voies, les lignes d'arrêt, les feux et les véhicules sur un `Canvas`.
- `InfoPanel` : Le panneau de droite avec la légende et les statistiques.

## Choix de conception

### Séparation entre le model et la view

Le model ne dépend pas de JavaFX. Les couleurs à l'écran sont choisies dans la view, à partir du type de véhicule et de la couleur du feu.

### Une seule classe pour les quatre voies

Une voie ne connaît que des numéros de case : 0 est la première case, et l'avant d'un véhicule avance de sa vitesse à chaque tour. La place de chaque case sur la grille est calculée par `Lane.cellAt` à partir de la case de départ et du sens. Les quatre voies sont donc la même classe, avec des paramètres différents. On roule à droite : Vers l'est sur la rangée du bas, vers le sud sur la colonne de gauche.

### Pas de tests de type

Il n'y a ni `instanceof`, ni `switch`, ni `if` sur le type d'un véhicule ou la couleur d'un feu. Les caractéristiques d'un type sont des données de `VehicleType`, l'autorisation de passer est une donnée de `LightColor`, et l'ordre des phases est porté par `Phase.next()`.

### Arrêt au feu et croisement

Pour savoir où un véhicule doit s'arrêter, `Lane` cherche le premier obstacle : Le véhicule de devant, ou la fin de la case d'arrêt si le véhicule ne l'a pas encore dépassée et n'a pas le droit d'entrer. Ce droit est calculé par `Intersection` pour chaque voie : Feu vert et aucun véhicule de l'autre route dans le croisement.

### Constantes

Les nombres du sujet sont écrits une seule fois : Dans les enums `VehicleType` et `Phase`, et dans des constantes nommées (probabilité de freinage dans `Vehicle`, probabilité d'arrivée dans `Intersection`, taille du croisement dans `Lane`, taille des cases et vitesse d'affichage dans `Main`).

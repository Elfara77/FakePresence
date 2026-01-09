# FakePresence

Application Java pour éviter l'écran de veille en bougeant légèrement la souris périodiquement.

## Description

Cette application affiche une interface graphique modale qui permet de :
- Activer/désactiver le mouvement automatique de la souris
- Voir le statut actuel (Actif/Inactif)
- La souris bouge automatiquement toutes les 60 secondes de 1 pixel pour éviter l'écran de veille

## Prérequis

- Java 8 ou supérieur
- Maven 3.x

## Compilation

Pour compiler le projet et créer le JAR exécutable :

```bash
mvn clean package
```

Le JAR exécutable sera créé dans le dossier `target/` sous le nom `FakePresence-1.0.0.jar`.

## Exécution

Pour exécuter l'application :

```bash
java -jar target/FakePresence-1.0.0.jar
```

Ou directement :

```bash
java -jar target/FakePresence-1.0.0.jar
```

## Utilisation

1. Lancez l'application
2. Une fenêtre modale s'affiche avec le statut actuel
3. Cliquez sur "Activer" pour démarrer le mouvement automatique de la souris
4. Cliquez sur "Désactiver" pour arrêter
5. Fermez la fenêtre pour quitter l'application

## Configuration

Vous pouvez modifier les paramètres suivants dans le code source (`FakePresence.java`) :
- `MOVE_INTERVAL_SECONDS` : Intervalle entre chaque mouvement (par défaut : 60 secondes)
- `MOVE_PIXELS` : Nombre de pixels de déplacement (par défaut : 1 pixel)

## Notes

- L'application utilise la classe `Robot` de Java pour contrôler la souris
- Le mouvement est très subtil (1 pixel) pour ne pas être gênant
- L'application doit rester ouverte pour fonctionner

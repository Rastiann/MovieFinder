# 🎬 MovieFull

## Qui sommes-nous ?

**MovieFull** est un projet porté par des passionnés de cinéma, avec un objectif simple : créer une application permettant de **trouver des films via différents critères de recherche** et d'accéder à toutes leurs informations — cast, crew, note, genres, et bien plus.

---

## Pourquoi MovieFull ?

> Simplifier et centraliser la recherche de films via une interface conviviale — pensée pour les vrais fans de cinéma.

Fini de jongler entre plusieurs sites. MovieFull regroupe tout en un seul endroit.

---

## Démarrer l'application

1. Ouvrir le dossier **MovieFull** dans **Android Studio**
2. Lancer la `SearchActivity` sur un émulateur ou sur votre téléphone

---

## Présentation de l'application

L'application est composée de **3 activités** :

---

### SearchActivity

Écran de recherche permettant de filtrer les films selon :

- Titre
- Année de sortie
- Genre
- Studio
- Réalisateur
- Acteur
- Nombre de résultats souhaités

Deux boutons sont disponibles :
- **Rechercher** — lance la recherche
- **Reset** — réinitialise tous les champs

![Logo FishFull](./images/searchactivity.png)


---

###  ListMoviesActivity

Affiche la liste des films correspondant à la recherche.

- **Tri** disponible par : Popularité / Note / Date / Titre
- Affichage du **poster**, de la **date de sortie** et de la **note**
- **Pagination** : 20 films par page, avec navigation page suivante / précédente

![Logo FishFull](./images/pages.png)

- Cliquer sur un film pour accéder à ses détails

![Logo FishFull](./images/listingactivity.png)

---

### MovieActivity

Page de détail d'un film, avec :

- Poster et affiche
- Titre, date de sortie, note, genres
- Synopsis
- Liste des **acteurs principaux** avec leurs personnages
- Liste des **studios**
- Principaux membres du **crew**

![Logo FishFull](./images/movieactivity.png)


---

## Points techniques

### Passage de données
| Source | Destination | Donnée transmise |
|---|---|---|
| `SearchActivity` | `ListMoviesActivity` | Objet `Search` (tous les critères) |
| `ListMoviesActivity` | `MovieActivity` | `movieId` |

---

### Modèle de données

- Les modèles utilisés par les écrans sont dans le package **`modele`**
- Les modèles correspondant aux réponses d'API sont dans **`myRepo`** — ils servent uniquement de passerelles

---

### Architecture

- **Un ViewModel par écran**
- Un **`SearchState`** commun à tous les ViewModels pour gérer les états :
    - ⏳ Chargement
    - ✅ Succès
    - ❌ Erreur

---

### Aspects avancés

Fonctionnalités non couvertes par les tutoriels, implémentées dans ce projet :

- **Gestion des locales** — support EN / FR
- **Tri, filtrage et pagination** des résultats dans le listing
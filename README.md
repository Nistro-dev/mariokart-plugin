# MarioKart Plugin

Plugin Minecraft pour créer et gérer des pistes de course Mario Kart.

## Fonctionnalités

### Commandes Joueur
- `/track list` - Lister les pistes publiques
- `/track info <nom>` - Voir les infos d'une piste
- `/track gui` - Interface de consultation des pistes

### Commandes Admin
- `/track admin create <nom>` - Créer une nouvelle piste
- `/track admin save` - Sauvegarder la piste en cours
- `/track admin cancel` - Annuler la création en cours
- `/track admin status` - Voir le statut de la piste en cours
- `/track admin delete <nom>` - Supprimer une piste
- `/track admin edit <nom>` - Éditer une piste existante
- `/track admin gui` - Interface de gestion des pistes
- `/track admin cleanup` - Nettoyer les hologrammes
- `/track admin cleanupall` - Nettoyer TOUS les hologrammes

## Installation

1. Compiler le plugin avec Gradle
2. Placer le JAR dans le dossier plugins du serveur
3. Configurer la base de données MySQL
4. Redémarrer le serveur

## Configuration

Le plugin utilise une base de données MySQL avec les paramètres suivants :
- Base de données : `mc_mariokart`
- Utilisateur : `mc_mariokart`
- Mot de passe : `F9sNCl79T1KzriYV`

## Structure

- `commands/` - Commandes du plugin
- `gui/` - Interfaces graphiques
- `listeners/` - Écouteurs d'événements
- `managers/` - Gestionnaires de fonctionnalités
- `models/` - Modèles de données
- `utils/` - Utilitaires

## Permissions

- `mariokart.admin` - Accès aux commandes d'administration

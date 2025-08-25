# Guide pour pousser vers GitHub

## Étapes à suivre :

1. **Créer un repo sur GitHub :**
   - Aller sur https://github.com
   - Cliquer sur "New repository"
   - Nommer le repo (ex: "mariokart-plugin")
   - Ne pas initialiser avec README (déjà présent)
   - Cliquer sur "Create repository"

2. **Ajouter le remote :**
   ```bash
   git remote add origin https://github.com/VOTRE_USERNAME/mariokart-plugin.git
   ```

3. **Pousser le code :**
   ```bash
   git branch -M main
   git push -u origin main
   ```

## Alternative avec GitHub CLI :

Si vous avez GitHub CLI installé :
```bash
gh repo create mariokart-plugin --public --source=. --remote=origin --push
```

## Structure du repo :

Le repo contient :
- ✅ Code source sans commentaires
- ✅ .gitignore configuré
- ✅ README.md avec documentation
- ✅ build.gradle pour la compilation
- ✅ Configuration MySQL
- ✅ Commandes admin et joueur séparées
- ✅ GUI pour les deux types d'utilisateurs

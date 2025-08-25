@echo off
echo ========================================
echo Compilation et déploiement du plugin Mario Kart
echo ========================================
echo.
call "%USERPROFILE%\.gradle\gradle-8.5\bin\gradle.bat" buildAndDeploy
echo.
echo ========================================
echo Terminé ! Plugin déployé sur le serveur.
echo ========================================

# Clear Lag (Fabric)

Mod Minecraft **Fabric Loader 0.17.2** qui réduit le lag serveur en supprimant régulièrement :

- les `ItemEntity` (objets au sol)
- les `ExperienceOrbEntity` (orbes d'XP)

## Fonctionnalités

- Nettoyage automatique toutes les 10 minutes
- Message d'avertissement 60 secondes avant
- Commande admin `/clearlag` pour nettoyer immédiatement

## Configuration actuelle

Les valeurs sont codées en dur dans `ClearLagMod.java` :

- `CLEAR_INTERVAL_TICKS = 12000` (10 minutes)
- `WARNING_TICKS_BEFORE_CLEAR = 1200` (60 secondes)

## Build

```bash
./gradlew build
```

Le `.jar` est généré dans `build/libs/`.

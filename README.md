# IndoGo - Application de Réservation de Vol avec Impression de Billets

Application Android pour la réservation de vols avec support d'impression ESC/POS sur imprimante Gainsha GA-E200I.

## Fonctionnalités

- ✈️ Liste des vols disponibles avec détails (horaires, prix, compagnies aériennes)
- 🎫 Visualisation des billets électroniques
- 🖨️ **Impression de billets sur imprimante Gainsha GA-E200I via Bluetooth**
- 📱 Design responsive (portrait et paysage)
- 🎨 Interface utilisateur moderne et intuitive

## Configuration de l'Imprimante

### Imprimante Supportée
- **Modèle**: Gainsha GA-E200I
- **Protocole**: ESC/POS
- **Connexion**: Bluetooth

### Instructions de Configuration

1. **Allumez l'imprimante Gainsha GA-E200I**

2. **Activez le Bluetooth sur votre appareil Android**
   - Paramètres → Bluetooth → Activé

3. **Appairez l'imprimante avec votre appareil**
   - Recherchez "Gainsha" ou "GA-E200I" dans les appareils Bluetooth disponibles
   - Appuyez pour appairer (le code PIN par défaut est généralement 0000 ou 1234)

4. **Lancez l'application IndoGo**
   - L'application demandera les permissions Bluetooth nécessaires
   - Acceptez les permissions

5. **Sélectionnez un vol et affichez le billet**

6. **Appuyez sur "Imprimer le Ticket"**
   - L'application se connectera automatiquement à l'imprimante Gainsha
   - Le billet sera imprimé avec tous les détails du vol

## Caractéristiques de l'Impression

Le ticket imprimé comprend :
- Logo et nom de la compagnie aérienne
- Date du vol
- Route (aéroports de départ et d'arrivée)
- Durée du vol
- Informations du passager
- Type de vol (Economy, Business, etc.)
- Code du vol
- Détails d'embarquement (heure, porte, terminal, siège)
- Horaires de départ et d'arrivée
- Prix total
- Code promo (si disponible)

## Configuration Requise

- **Android**: Version 7.0 (API 24) ou supérieure
- **Bluetooth**: Obligatoire pour l'impression
- **Permissions**:
  - `BLUETOOTH`
  - `BLUETOOTH_ADMIN`
  - `BLUETOOTH_CONNECT` (Android 12+)
  - `BLUETOOTH_SCAN` (Android 12+)

## Installation

1. Ouvrez le projet dans Android Studio
2. Synchronisez les dépendances Gradle
3. Connectez votre appareil Android ou utilisez un émulateur
4. Compilez et exécutez l'application

```bash
./gradlew assembleDebug
```

## Structure du Projet

```
app/
├── src/main/
│   ├── java/com/example/indogo/
│   │   ├── MainActivity.kt          # Écran principal avec liste des vols
│   │   ├── TicketActivity.kt        # Écran du billet avec impression
│   │   ├── Flight.kt                # Modèle de données
│   │   ├── FlightAdapter.kt         # Adaptateur RecyclerView
│   │   └── printer/
│   │       ├── EscPosPrinter.kt     # Gestionnaire ESC/POS
│   │       └── TicketPrinter.kt     # Impression de billets
│   └── res/
│       ├── layout/                  # Fichiers de mise en page
│       └── drawable/                # Ressources graphiques
└── build.gradle.kts
```

## Technologies Utilisées

- **Kotlin**: Langage de programmation principal
- **Material Design**: Interface utilisateur
- **RecyclerView**: Affichage de la liste des vols
- **Coroutines**: Opérations asynchrones
- **Bluetooth API**: Communication avec l'imprimante
- **ESC/POS**: Protocole d'impression thermique

## Dépannage

### L'imprimante ne se connecte pas
1. Vérifiez que l'imprimante est allumée
2. Vérifiez que le Bluetooth est activé sur votre appareil
3. Assurez-vous que l'imprimante est appariée
4. Vérifiez que l'imprimante n'est pas déjà connectée à un autre appareil

### Le ticket ne s'imprime pas
1. Vérifiez qu'il y a du papier dans l'imprimante
2. Redémarrez l'imprimante
3. Réappairez l'imprimante avec votre appareil
4. Vérifiez que les permissions Bluetooth sont accordées

### Erreur de permission
1. Allez dans Paramètres → Applications → IndoGo → Permissions
2. Activez toutes les permissions Bluetooth

## Support

Pour toute question ou problème, veuillez créer une issue sur le dépôt GitHub.

## Licence

Ce projet est développé pour un usage éducatif et commercial.

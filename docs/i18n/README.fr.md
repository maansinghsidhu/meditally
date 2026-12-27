# MediTally — Application d\'Audit de Factures Médicales et EOB (`com.northfield.meditally`)

**MediTally** est une application Android hors ligne de haute qualité développée par **Northfield Software LTD** pour rapprocher les factures détaillées d'hôpitaux, de cliniques et de dentistes avec les déclarations d'explication des prestations (EOB).

## Fonctionnalités Clés
- **Moteur de Rapprochement et d'Arithmétique EOB Hors Ligne :** Utilise des calculs mathématiques exacts en centimes entiers (`Facturé - Remise du Régime - Payé par le Régime == Quote-part Patient`) pour détecter instantanément les surfacturations sans accès Internet.
- **Détecteur de CPT/CDT Dupliqués et de Dégroupage NCCI :** Signale les codes de procédure en double exacts à la même date, les excès d'unités pour une seule consultation, les paires groupées de style NCCI (`80053`/`80048`, `93000`/`93005`, `D0210`/`D0274`, etc.) et les anomalies de facturation de solde hors réseau de la loi No Surprises Act.
- **Cascade EOB Interactive sur Canvas Compose :** Touchez les colonnes et glissez pour marquer les lignes afin de voir les économies contestées s'animer en direct.
- **Correspondance CPT/HCPCS/CDT Hors Ligne et Vérificateur de Paires NCCI :** Recherchez plus de 30 codes courants d'hôpitaux, d'urgences, de laboratoires, d'imagerie et dentaires en langage clair.
- **Superpouvoirs Natifs Android :** Récepteur de PDF et d'images Partager / Ouvrir avec (`PdfRenderer` + OCR local ML Kit), notifications riches avec actions `Marquer comme Contesté` et `Reporter 7d` pour les délais de facturation de 30 jours, et un widget d'écran d'accueil Jetpack Glance.
- **MediTally Pro (Google Play Billing v8) :** Débloque l'extraction multimodale de factures et d'EOB via Gemini 2.5 Flash avec Firebase AI Logic, des dossiers de litige PDF personnalisés pour les prestataires et la connexion Google optionnelle + synchronisation de coffre familial Cloud Firestore cloisonnée par locataire.

## Architecture et Build
- **ID de Paquet :** `com.northfield.meditally`
- **SDK :** `compileSdk = 36`, `targetSdk = 36`, `minSdk = 26`, JDK 17
- **Pile Technologique :** Kotlin, Jetpack Compose Material 3, Room, DataStore, WorkManager, Glance, CameraX, ML Kit, Play Billing `8.0.0`, Firebase AI Logic (`gemini-2.5-flash`).

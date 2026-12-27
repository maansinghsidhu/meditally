# Politique de Confidentialité de MediTally

**Développeur :** Northfield Software LTD (Maani Singh)  
**Adresse :** 89 Queens Head Road, Birmingham, Royaume-Uni  
**E-mail de Support :** maanindersinghsidhu@gmail.com  
**Politique en Ligne :** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#meditally

## 1. Confidentialité de la Facturation Médicale et Dentaire en Mode Local-First
MediTally effectue la vérification arithmétique des factures détaillées, la détection des CPT/CDT en dupliqués, les contrôles de dégroupage de style NCCI et l'extraction OCR sur l'appareil de manière totalement hors ligne sur votre appareil Android. Vos réclamations, lignes de facturation et PDF de portails numérisés restent stockés dans la base de données Room locale par défaut.

## 2. Synchronisation Cloud Optionnelle, Facturation et Firebase AI Logic (Pro)
- **Zéro Connexion Forcée :** Vous n'avez jamais besoin de compte pour auditer des factures d'hôpital ou des EOB.
- **Google Play Billing :** Les abonnements et achats à vie sont traités directement par la bibliothèque de facturation Google Play ; MediTally stocke uniquement l'état local des droits sans collecter de données de carte bancaire.
- **Connexion Google Optionnelle :** Si vous activez la synchronisation du coffre cloud familial, l'authentification utilise Google Credential Manager lié à votre locataire privé (`meditally-dfpmb`) et synchronise uniquement vos enregistrements de réclamations vers votre chemin Firestore propre à l'utilisateur (`/users/{uid}/...`).
- **Analyse Optionnelle avec Gemini 2.5 Flash :** Lorsque vous appuyez explicitement sur Analyser la facture en mode Pro, le texte de réclamation sélectionné ou les données d'image de facture sont transmis via Firebase AI Logic (`gemini-2.5-flash`) uniquement pour retourner votre résumé CPT structuré et le brouillon de lettre de litige.

## 3. Zéro Traceur Publicitaire Tiers
MediTally ne contient aucun SDK publicitaire, aucune analyse comportementale tierce et ne vend ni ne partage jamais d'informations personnelles de santé ou de facturation.

## 4. Exportation et Suppression des Données
Vous pouvez exporter vos données à tout moment sous forme de CSV, JSON ou PDF, supprimer définitivement des réclamations du coffre de litiges, ou supprimer votre compte Cloud Vault et vos enregistrements Firestore directement dans le coffre de litiges (« Supprimer les données cloud »). Vous pouvez également demander la suppression des enregistrements cloud en envoyant un e-mail à `maanindersinghsidhu@gmail.com`.

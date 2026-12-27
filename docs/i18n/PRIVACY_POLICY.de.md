# MediTally Datenschutzerklärung

**Entwickler:** Northfield Software LTD (Maani Singh)  
**Adresse:** 89 Queens Head Road, Birmingham, UK  
**Support-E-Mail:** maanindersinghsidhu@gmail.com  
**Online-Richtlinie:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#meditally

## 1. Lokaler Datenschutz für medizinische & zahnärztliche Abrechnungen
MediTally führt die arithmetische Rechnungsprüfung, die Erkennung duplizierter CPT/CDT-Codes, NCCI-Entbündelungsprüfungen und die OCR-Extraktion vollständig offline auf Ihrem Android-Gerät durch. Ihre Ansprüche, Positionen und gescannten Portal-PDFs verbleiben standardmäßig im lokalen Room-Speicher.

## 2. Optionale Cloud-Synchronisierung, Abrechnung & Firebase AI Logic (Pro)
- **Kein erzwungener Login:** Sie benötigen niemals ein Konto, um Krankenhausrechnungen oder EOBs zu prüfen.
- **Google Play Billing:** Abonnements und lebenslange Käufe werden direkt über die Google Play Billing Library abgewickelt; MediTally speichert lediglich den lokalen Berechtigungsstatus, ohne Zahlungskartendaten zu erfassen.
- **Optionale Google-Anmeldung:** Wenn Sie sich für die Synchronisierung des Cloud-Tresors für Familien entscheiden, verwendet die Authentifizierung den Google Credential Manager, der an Ihren privaten Mandanten (`meditally-dfpmb`) gebunden ist, und synchronisiert nur Ihre Anspruchsdatensätze mit Ihrem benutzerbezogenen Firestore-Pfad (`/users/{uid}/...`).
- **Optionale Gemini 2.5 Flash-Analyse:** Wenn Sie im Pro-Modus ausdrücklich auf „Rechnung analysieren“ tippen, werden ausgewählte Anspruchstexte oder Rechnungsbilddaten über Firebase AI Logic (`gemini-2.5-flash`) übertragen, ausschließlich um Ihre strukturierte CPT-Zusammenfassung und den Entwurf des Widerspruchsschreibens zu erstellen.

## 3. Keine Werbe-Tracker von Drittanbietern
MediTally enthält keine Werbe-SDKs, keine Verhaltensanalysen von Drittanbietern und verkauft oder teilt niemals persönliche Gesundheits- oder Abrechnungsinformationen.

## 4. Datenexport & Löschung
Sie können Ihre Daten jederzeit als CSV, JSON oder PDF exportieren, Ansprüche dauerhaft aus dem Widerspruchs-Tresor löschen oder Ihr Cloud-Tresor-Konto und Ihre Firestore-Datensätze direkt im Widerspruchs-Tresor („Cloud-Daten löschen“) löschen. Sie können die Löschung von Clouddatensätzen auch per E-Mail an `maanindersinghsidhu@gmail.com` anfordern.

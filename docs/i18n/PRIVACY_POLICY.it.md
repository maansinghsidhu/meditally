# Informativa sulla Privacy di MediTally

**Sviluppatore:** Northfield Software LTD (Maani Singh)  
**Indirizzo:** 89 Queens Head Road, Birmingham, Regno Unito  
**E-mail di Supporto:** maanindersinghsidhu@gmail.com  
**Informativa Online:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#meditally

## 1. Privacy della Fatturazione Medica e Dentistica Local-First
MediTally esegue la verifica aritmetica delle fatture dettagliate, il rilevamento di CPT/CDT duplicati, i controlli di disaggregazione in stile NCCI e l'estrazione OCR sul dispositivo in modo completamente offline sul tuo Android. I tuoi reclami, le voci di riga e i PDF dei portali scansionati rimangono memorizzati nell'archiviazione locale Room per impostazione predefinita.

## 2. Sincronizzazione Cloud Opzionale, Fatturazione e Firebase AI Logic (Pro)
- **Zero Accesso Obbligatorio:** Non hai mai bisogno di un account per fare l'audit di fatture ospedaliere o EOB.
- **Google Play Billing:** Gli abbonamenti e gli acquisti a vita sono elaborati direttamente dalla libreria di fatturazione di Google Play; MediTally memorizza solo lo stato locale dei diritti senza raccogliere dati di carte di pagamento.
- **Accesso Google Opzionale:** Se scegli la sincronizzazione del caveau cloud familiare, l'autenticazione utilizza Google Credential Manager associato al tuo tenant privato (`meditally-dfpmb`) e sincronizza solo i tuoi record di reclamo sul percorso Firestore di tua proprietà (`/users/{uid}/...`).
- **Analisi Opzionale con Gemini 2.5 Flash:** Quando tocchi esplicitamente Analizza Fattura in modalità Pro, il testo del reclamo selezionato o i dati delle immagini della fattura vengono trasmessi tramite Firebase AI Logic (`gemini-2.5-flash`) esclusivamente per restituire il riepilogo CPT strutturato e la bozza della lettera di contestazione.

## 3. Zero Tracker Pubblicitari di Terze Parti
MediTally non contiene SDK pubblicitari, nessuna analisi comportamentale di terze parti e non vende né condivide mai informazioni personali di salute o fatturazione.

## 4. Esportazione ed Eliminazione dei Dati
Puoi esportare i tuoi dati in qualsiasi momento come CSV, JSON o PDF, eliminare definitivamente i reclami dal Caveau Controversie o eliminare il tuo account Cloud Vault e i record Firestore direttamente all'interno del Caveau Controversie ("Elimina Dati Cloud"). Puoi anche richiedere l'eliminazione dei record cloud inviando un'e-mail a `maanindersinghsidhu@gmail.com`.

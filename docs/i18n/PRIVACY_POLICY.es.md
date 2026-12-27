# MediTally — Política de Privacidad

**Desarrollador:** Northfield Software LTD (Maani Singh)  
**Dirección:** 89 Queens Head Road, Birmingham, Reino Unido  
**Correo de Soporte:** maanindersinghsidhu@gmail.com  
**Política en Línea:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#meditally

## 1. Privacidad de Facturación Médica y Dental Local-First
MediTally realiza verificación aritmética de facturas detalladas, detección de CPT/CDT duplicados, controles de desglose estilo NCCI y extracción OCR en el dispositivo de forma totalmente offline en tu dispositivo Android. Tus reclamaciones, elementos de línea y PDFs de portales escaneados permanecen en el almacenamiento Room local por defecto.

## 2. Sincronización en la Nube Opcional, Facturación y Firebase AI Logic (Pro)
- **Cero Inicio de Sesión Forzoso:** Nunca necesitas una cuenta para auditar facturas hospitalarias o EOBs.
- **Google Play Billing:** Las suscripciones y compras de por vida son procesadas directamente por la Biblioteca de Facturación de Google Play; MediTally almacena únicamente el estado de derecho local sin recopilar datos de tarjetas de pago.
- **Inicio de Sesión Opcional con Google:** Si decides activar la sincronización de la Bóveda Cloud Familiar, la autenticación utiliza Google Credential Manager vinculado a tu inquilino privado (`meditally-dfpmb`) y sincroniza únicamente tus registros de reclamaciones a tu ruta de Firestore propiedad del usuario (`/users/{uid}/...`).
- **Análisis Opcional con Gemini 2.5 Flash:** Cuando tocas explícitamente Analizar Factura en modo Pro, el texto de reclamación seleccionado o los datos de imagen de la factura se transmiten a través de Firebase AI Logic (`gemini-2.5-flash`) exclusivamente para devolver tu resumen de CPT estructurado y el borrador de la carta de disputa.

## 3. Cero Rastreadores Publicitarios de Terceros
MediTally no contiene SDKs publicitarios, cero análisis de comportamiento de terceros y nunca vende ni comparte información personal de salud o facturación.

## 4. Exportación y Eliminación de Datos
Puedes exportar tus datos en cualquier momento como CSV, JSON o PDF, eliminar reclamaciones permanentemente de la Bóveda de Disputas o eliminar tu cuenta de Cloud Vault y registros de Firestore directamente dentro de la Bóveda de Disputas ("Eliminar Datos en la Nube"). También puedes solicitar la eliminación de registros en la nube enviando un correo a `maanindersinghsidhu@gmail.com`.

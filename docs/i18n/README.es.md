# MediTally — Auditoría de Facturas Médicas y EOB (`com.northfield.meditally`)

**MediTally** es una aplicación de Android fuera de línea y de alta artesanía desarrollada por **Northfield Software LTD** para conciliar facturas detalladas de hospitales, clínicas y dentistas con las explicaciones de beneficios (EOB).

## Capacidades Principales
- **Motor de Reconciliación y Aritmética EOB Offline:** Utiliza matemáticas exactas de centavos enteros (`Facturado - Ajuste Contractual - Pagado por el Plan == Responsabilidad del Paciente`) para detectar sobrecargos instantáneamente sin conexión a internet.
- **Detector de CPT/CDT Duplicados y Desglose NCCI:** Detecta códigos de procedimiento duplicados exactos en la misma fecha, excesos de unidades por encuentro único, pares empaquetados estilo NCCI (`80053`/`80048`, `93000`/`93005`, `D0210`/`D0274`, etc.) y anomalías de facturación de saldo fuera de red de la Ley No Surprises Act.
- **Cascada EOB Interactiva en Canvas Compose:** Toca columnas y desliza para marcar elementos de línea y ver los ahorros disputados animarse en vivo.
- **Cruce CPT/HCPCS/CDT Offline y Verificador de Pares NCCI:** Busca más de 30 códigos comunes de hospitales, urgencias, laboratorios, imágenes y dentales en lenguaje sencillo.
- **Superpoderes Nativos de Android:** Receptor de PDF e imágenes Compartir / Abrir con (`PdfRenderer` + OCR local de ML Kit), notificaciones enriquecidas con acciones `Marcar como Discutido` y `Posponer 7d` para ventanas de facturación de 30 días, y un widget de pantalla de inicio Jetpack Glance.
- **MediTally Pro (Google Play Billing v8):** Desbloquea la extracción multimodal de facturas y EOB con Gemini 2.5 Flash mediante Firebase AI Logic, paquetes PDF profesionales de disputa a proveedores e inicio de sesión opcional con Google + sincronización de bóveda familiar en Cloud Firestore con ámbito de inquilino.

## Arquitectura y Compilación
- **ID de Paquete:** `com.northfield.meditally`
- **SDK:** `compileSdk = 36`, `targetSdk = 36`, `minSdk = 26`, JDK 17
- **Pila Tecnológica:** Kotlin, Jetpack Compose Material 3, Room, DataStore, WorkManager, Glance, CameraX, ML Kit, Play Billing `8.0.0`, Firebase AI Logic (`gemini-2.5-flash`).

# MediTally — Aplicativo de Auditoria de Faturas Médicas e EOB (`com.northfield.meditally`)

**MediTally** é um aplicativo Android offline de alta qualidade desenvolvido pela **Northfield Software LTD** para reconciliar faturas detalhadas de hospitais, clínicas e dentistas com declarações de Explicação de Benefícios (EOB).

## Principais Recursos
- **Mecanismo Offline de Aritmética e Reconciliação EOB:** Utiliza matemática exata de centavos inteiros (`Faturado - Desconto do Plano - Pago pelo Plano == Responsabilidade do Paciente`) para detectar cobranças excessivas instantaneamente sem acesso à internet.
- **Detector de CPT/CDT Duplicados e Desmembramento NCCI:** Identifica códigos de procedimento duplicados exatos na mesma data, excessos de unidades por atendimento único, pares empacotados no estilo NCCI (`80053`/`80048`, `93000`/`93005`, `D0210`/`D0274`, etc.) e anomalias de faturamento de saldo fora da rede da Lei No Surprises Act.
- **Cascata EOB Interativa no Canvas Compose:** Toque nas colunas e deslize para sinalizar itens de linha para ver as economias disputadas animadas ao vivo.
- **Cruzamento CPT/HCPCS/CDT Offline e Verificador de Pares NCCI:** Pesquise mais de 30 códigos comuns de hospitais, pronto-socorro, laboratórios, exames de imagem e odontológicos em linguagem simples.
- **Superpoderes Nativos do Android:** Receptor de PDF e imagens Compartilhar / Abrir com (`PdfRenderer` + OCR local do ML Kit), Notificações Ricas com ações `Marcar como Discutido` e `Adiar 7d` para janelas de faturamento de 30 dias, e um widget de tela inicial Jetpack Glance.
- **MediTally Pro (Google Play Billing v8):** Desbloqueia a extração multimodal de faturas e EOB via Gemini 2.5 Flash com Firebase AI Logic, pacotes em PDF profissionais de disputa para provedores e login opcional com o Google + sincronização de cofre familiar no Cloud Firestore com escopo de locatário.

## Arquitetura e Compilação
- **ID do Pacote:** `com.northfield.meditally`
- **SDK:** `compileSdk = 36`, `targetSdk = 36`, `minSdk = 26`, JDK 17
- **Pilha Tecnológica:** Kotlin, Jetpack Compose Material 3, Room, DataStore, WorkManager, Glance, CameraX, ML Kit, Play Billing `8.0.0`, Firebase AI Logic (`gemini-2.5-flash`).

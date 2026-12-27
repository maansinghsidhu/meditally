# MediTally — Política de Privacidade

**Desenvolvedor:** Northfield Software LTD (Maani Singh)  
**Endereço:** 89 Queens Head Road, Birmingham, Reino Unido  
**E-mail de Suporte:** maanindersinghsidhu@gmail.com  
**Política Online:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#meditally

## 1. Privacidade de Faturamento Médico e Odontológico Local-First
O MediTally realiza verificação aritmética de faturas detalhadas, detecção de CPT/CDT duplicados, verificações de desmembramento no estilo NCCI e extração OCR no próprio dispositivo de forma totalmente offline em seu Android. Suas reclamações, itens de linha e PDFs de portais escaneados permanecem no armazenamento Room local por padrão.

## 2. Sincronização em Nuvem Opcional, Faturamento e Firebase AI Logic (Pro)
- **Zero Login Obrigatório:** Você nunca precisa de uma conta para auditar faturas hospitalares ou EOBs.
- **Google Play Billing:** Assinaturas e compras vitalícias são processadas diretamente pela Biblioteca de Faturamento do Google Play; o MediTally armazena apenas o status de direito local sem coletar dados de cartões de pagamento.
- **Login Opcional com o Google:** Se você optar pela Sincronização do Cofre em Nuvem Familiar, a autenticação utiliza o Google Credential Manager vinculado ao seu locatário privado (`meditally-dfpmb`) e sincroniza apenas os seus registros de reclamações para o seu caminho no Firestore pertencente ao usuário (`/users/{uid}/...`).
- **Análise Opcional com Gemini 2.5 Flash:** Quando você toca explicitamente em Analisar Fatura no modo Pro, o texto da reclamação selecionado ou os dados de imagem da fatura são transmitidos via Firebase AI Logic (`gemini-2.5-flash`) exclusivamente para retornar seu resumo CPT estruturado e o rascunho da carta de disputa.

## 3. Zero Rastreadores de Anúncios de Terceiros
O MediTally não contém SDKs de publicidade, zero análises comportamentais de terceiros e nunca vende ou compartilha informações pessoais de saúde ou faturamento.

## 4. Exportação e Exclusão de Dados
Você pode exportar seus dados a qualquer momento como CSV, JSON ou PDF, excluir reclamações permanentemente do Cofre de Disputas ou excluir sua conta do Cloud Vault e registros do Firestore diretamente no Cofre de Disputas ("Excluir Dados na Nuvem"). Você também pode solicitar a exclusão de registros na nuvem enviando um e-mail para `maanindersinghsidhu@gmail.com`.

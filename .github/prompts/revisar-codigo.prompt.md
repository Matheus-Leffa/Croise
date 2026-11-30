---
name: revisar-codigo
description: Revisa código do CROISÉ em busca de bugs, riscos, problemas de segurança e aderência à arquitetura.
---

# Revisão de código CROISÉ

Revise o código ou alteração indicada:

${input:escopo:Informe os arquivos, funcionalidade ou diff que deseja revisar}

Antes da revisão:
1. Consulte `.github/copilot-instructions.md`.
2. Consulte os documentos relevantes em `/docs`.
3. Considere o contexto e os padrões já adotados no repositório.

Priorize a identificação de:
- Bugs e comportamentos incorretos.
- Falhas de segurança e autorização.
- Problemas de CSRF, sessão, cookies ou CORS.
- Violação das regras de negócio.
- Problemas de integridade de dados.
- Falhas de tratamento de erros.
- Ausência ou insuficiência de testes.
- Problemas de acessibilidade e responsividade, quando aplicável.
- Complexidade desnecessária.

Apresente os achados por severidade, indicando arquivo/trecho, impacto e correção sugerida. Não altere arquivos durante a revisão, a menos que eu solicite explicitamente.

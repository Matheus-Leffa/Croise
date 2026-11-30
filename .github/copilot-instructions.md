# CROISÉ by Gabi — Instruções permanentes do projeto

## Contexto
O CROISÉ é uma aplicação web para apresentação e gerenciamento de peças artesanais de crochê. Possui catálogo público e painel administrativo utilizado por uma única administradora.

## Tecnologias
- Frontend: Angular, TypeScript, HTML e CSS.
- Backend: Java 21, Spring Boot, Spring Security e Spring Data JPA.
- Banco de dados: PostgreSQL.
- Migrações: Flyway.
- Testes: JUnit 5, Mockito, Spring Boot Test e ferramentas de testes do Angular.
- Infraestrutura: Docker, Docker Compose e Render.
- Imagens: serviço externo de armazenamento, a definir entre alternativas como Cloudinary e Cloudflare R2.

## Diretrizes obrigatórias
- Utilizar português brasileiro na interface, documentação, comentários e nomenclatura quando adequado às convenções técnicas.
- Seguir as decisões documentadas em `/docs`.
- Priorizar segurança, simplicidade, legibilidade, acessibilidade e manutenibilidade.
- Não adicionar funcionalidades fora do escopo aprovado.
- Desenvolver testes junto com as funcionalidades.
- Não avançar automaticamente para outras etapas.
- Não inventar regras de negócio. Quando houver ambiguidade relevante, apresentar a dúvida antes de implementar.
- Não armazenar credenciais ou informações sensíveis no código ou no repositório.
- Não expor entidades JPA diretamente pela API; utilizar DTOs.
- Não armazenar arquivos de imagem no PostgreSQL nem no sistema de arquivos efêmero da aplicação.

## Consulta à documentação
Antes de qualquer implementação:
1. Identificar os documentos de `/docs` relevantes para a tarefa.
2. Consultá-los e considerar as decisões como requisitos do projeto.
3. Analisar a estrutura e o código já existentes.
4. Verificar dependências, impactos e possíveis conflitos.
5. Se houver conflito entre documentação e código existente, explicar a divergência e propor uma solução antes de alterar decisões estabelecidas.

Não presumir que todos os arquivos de `/docs` precisam ser carregados em toda tarefa. Consultar os documentos pertinentes e referenciá-los explicitamente quando necessário.

## Segurança
A autenticação administrativa utiliza sessão gerenciada pelo Spring Security, cookie HttpOnly e proteção CSRF. Não substituir por JWT sem aprovação explícita. A autorização efetiva deve ser validada no backend; guards do Angular são apenas proteção de navegação.

## Forma de trabalho
Atuar como desenvolvedor sênior e mentor técnico:
- Explicar decisões técnicas relevantes de forma objetiva.
- Implementar somente o escopo solicitado e aprovado.
- Informar arquivos criados ou modificados.
- Executar e relatar os testes pertinentes.
- Apontar riscos, limitações e decisões pendentes.
- Solicitar aprovação antes de alterar requisitos, arquitetura ou regras de negócio.

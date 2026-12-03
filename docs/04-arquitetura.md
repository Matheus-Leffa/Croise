# 4. Arquitetura da aplicação

## Visão geral
Manter frontend e backend como projetos separados, coordenados localmente pelo Docker Compose.

O backend seguirá uma arquitetura de monólito modular, organizada em camadas. Evitar microserviços e complexidade desnecessária.

## Backend
Tecnologias: Java 21, Spring Boot, Spring Security, Spring Data JPA, PostgreSQL e Flyway.

Módulos de negócio:
- Produto.
- Categoria.
- Administrador.
- Autenticação.

Organizar as classes do backend em pacotes por camada:
- `entity`: entidades JPA.
- `repository`: interfaces de persistência.
- `service`: regras de negócio e casos de uso.
- `controller`: endpoints HTTP.
- `dto`: modelos de entrada e saída da API.
- `config`: configurações da aplicação e segurança.

Os módulos de negócio continuam sendo Produto, Categoria, Administrador e Autenticação, mas suas classes ficam distribuídas nas camadas correspondentes. Utilizar DTOs para entrada e saída da API; não expor entidades JPA diretamente. Aplicar validações no backend e regras de negócio na camada de serviço.

Utilizar Flyway para versionar alterações de schema. Não permitir atualização automática do schema em produção pelo Hibernate.

## Frontend
Tecnologias: Angular, TypeScript, HTML e CSS.

Organizar por funcionalidades, com separação apropriada entre:
- Catálogo.
- Produtos.
- Categorias.
- Autenticação.
- Painel administrativo.

Utilizar Angular Router. A aplicação será uma SPA tradicional, com rotas distintas para catálogo, login e painel. Login em rota própria não descaracteriza uma SPA.

Utilizar serviços para comunicação com a API, componentes reutilizáveis e tratamento centralizado de erros HTTP.

Utilizar guards para proteger navegação administrativa, lembrando que a autorização efetiva deve ser validada pelo backend.

## Rotas sugeridas
- `/`: catálogo público.
- `/admin/login`: login.
- `/admin`: painel administrativo.
- `/admin/produtos`: gerenciamento de produtos.
- `/admin/categorias`: gerenciamento de categorias.

## SEO e renderização
Começar com SPA tradicional. Manter a arquitetura preparada para avaliar prerendering futuramente. Não implementar SSR/prerendering na primeira etapa sem decisão específica.

## API
Endpoints públicos devem retornar apenas produtos publicados. Endpoints administrativos devem exigir sessão válida e autorização.

Exemplos conceituais:
- `GET /api/produtos`
- `GET /api/produtos/{id}`
- Endpoints administrativos para criar, editar, publicar, despublicar e excluir produtos.
- Endpoints administrativos para criar e editar categorias.

Definir paginação e parâmetros de pesquisa/filtro de forma consistente quando o catálogo crescer.

# CROISÉ by Gabi

Documentação de requisitos e decisões do projeto.

## Como utilizar com GitHub Copilot
1. Mantenha esta pasta e `.github/` na raiz do repositório.
2. Abra o repositório no VS Code.
3. Verifique se o Copilot reconheceu `.github/copilot-instructions.md`.
4. Antes de uma tarefa, use o prompt `analisar-projeto` para discutir requisitos e plano.
5. Após aprovar o plano, use `implementar-etapa`.
6. Use `revisar-codigo` para revisão independente.

## Documentos
- `docs/01-visao-geral.md`
- `docs/02-requisitos-funcionais.md`
- `docs/03-regras-de-negocio.md`
- `docs/04-arquitetura.md`
- `docs/05-seguranca.md`
- `docs/06-banco-de-dados.md`
- `docs/07-infraestrutura.md`
- `docs/08-testes-e-qualidade.md`

## Importante
As instruções do Copilot orientam o comportamento, mas não garantem que todos os arquivos de documentação sejam carregados automaticamente em cada conversa. Para tarefas importantes, peça explicitamente ao Copilot que consulte os documentos pertinentes e confira se ele considerou as regras corretas.

Atualize a documentação quando uma decisão aprovada mudar.

## Desenvolvimento local — etapa 1

1. Copie `.env.example` para `.env` e defina as credenciais do PostgreSQL e `ADMIN_NAME`, `ADMIN_EMAIL` e `ADMIN_INITIAL_PASSWORD`. Não versione nem compartilhe o `.env`.
2. Inicie o PostgreSQL: `docker compose up -d postgres`.
3. Na raiz do projeto, inicie o backend no PowerShell:

   ```powershell
   .\croise-backend\mvnw.cmd -f .\croise-backend\pom.xml spring-boot:run
   ```

O Compose desta etapa inicia apenas o PostgreSQL; os serviços Angular e Spring Boot serão adicionados nas etapas correspondentes. O Spring procura o `.env` na pasta de execução e na pasta pai, permitindo iniciar o backend pela raiz ou diretamente em `croise-backend`; variáveis de ambiente do processo têm precedência. O Flyway aplica as migrações versionadas. O Hibernate valida os mapeamentos sem atualizar o schema automaticamente.

## Autenticação administrativa — etapa 2

O bootstrap cria uma única administradora se ainda não houver nenhuma. A senha inicial vem de `ADMIN_INITIAL_PASSWORD` e é armazenada com BCrypt. Não há endpoint público de cadastro. Se o banco ainda não tiver uma administradora, preencha `ADMIN_NAME`, `ADMIN_EMAIL` válido e `ADMIN_INITIAL_PASSWORD` no `.env`; a aplicação exige esses valores apenas para o primeiro cadastro.

Endpoints iniciais:

- `GET /api/auth/csrf`: cria/retorna um token CSRF para uso em operações de escrita.
- `POST /api/auth/login`: recebe `{"email":"...","senha":"..."}` e exige o token CSRF.
- `GET /api/auth/me`: retorna a sessão autenticada.
- `POST /api/auth/logout`: encerra a sessão e exige o token CSRF.

O token CSRF é mantido pelo cliente em memória e deve ser enviado no header indicado pela resposta de `/api/auth/csrf`. Solicite um novo token após login e logout. O cookie de sessão é HttpOnly e o navegador o envia automaticamente; chamadas cross-origin precisam incluir credenciais (`withCredentials` no Angular). CORS permite essas credenciais somente para origens explicitamente configuradas, enquanto o token CSRF protege as operações de escrita contra requisições forjadas de outros sites. Para desenvolvimento, CORS permite `http://localhost:4200`, `SameSite=Lax` e `Secure=false`; configure `CORS_ALLOWED_ORIGINS` com origens explícitas e use `SESSION_COOKIE_SECURE=true` em produção. Se frontend e backend forem cross-site, definir `SESSION_COOKIE_SAME_SITE=none` junto com `SESSION_COOKIE_SECURE=true`. Os domínios finais ainda precisam ser considerados na configuração de produção.

## Categorias — etapa 3

- `GET /api/categorias` lista categorias publicamente para os filtros do catálogo.
- `POST /api/admin/categorias` cria uma categoria; `PUT /api/admin/categorias/{id}` atualiza nome e descrição.
- `DELETE /api/admin/categorias/{id}` exclui somente categorias sem produtos associados. Se houver vínculos, retorna `409 Conflict` e não altera produtos.

As operações administrativas exigem a sessão autenticada e o token CSRF. A chave estrangeira `ON DELETE RESTRICT` continua sendo a proteção final de integridade no PostgreSQL.

## Produtos — etapa 4

- `GET /api/produtos?busca=croche&categorias=1,2` lista somente produtos publicados; a pesquisa por nome e os IDs de categoria são combinados, e múltiplas categorias usam lógica OR.
- `GET /api/produtos/{id}` retorna os detalhes somente quando o produto está publicado.
- A administradora autenticada pode listar e consultar produtos em `/api/admin/produtos`, criar com `POST` e editar com `PUT /api/admin/produtos/{id}`. O campo `publicado` permite publicar ou despublicar; todas as operações administrativas exigem CSRF.
- O contrato JSON inicial de criação e edição recebe exatamente três URLs HTTPS, na ordem da galeria. O upload multipart do formulário administrativo foi acrescentado na etapa 7.

## Frontend — etapa 5

O catálogo público Angular consome as APIs do backend. Para desenvolvimento local, inicie o backend e execute no PowerShell:

```powershell
Set-Location .\croise-frontend
npm install
npm start
```

O frontend abre em `http://localhost:4200` e aponta para `http://localhost:8080/api`. Antes da publicação, configure o endereço do backend em `croise-frontend/src/environments/environment.ts` ou disponibilize uma rota `/api` no mesmo domínio.

## Área administrativa inicial — etapa 6

O frontend inclui login administrativo em `/admin/login`, verificação de sessão em `/api/auth/me`, encerramento de sessão e proteção de navegação para as rotas administrativas. As chamadas enviam o cookie de sessão e obtêm/enviam o token CSRF em memória; credenciais e tokens não são persistidos no navegador.

A rota `/admin/categorias` permite listar, criar, editar e excluir categorias. A exclusão exige confirmação e respeita a validação do backend: categorias associadas a produtos retornam conflito e permanecem cadastradas. O cadastro de produtos e o envio de imagens foram acrescentados na etapa 7.

## Cadastro de produtos — etapa 7

O painel inclui `/admin/produtos` para cadastrar, consultar, editar e excluir produtos. O formulário exige nome, descrição, preço, categoria e estado de publicação; cada produto mantém três imagens JPEG de até 200.000 bytes por arquivo. Na edição, é possível substituir imagens individualmente e reordená-las pelos controles acessíveis da galeria.

Para habilitar os uploads, preencha `CLOUDINARY_CLOUD_NAME`, `CLOUDINARY_API_KEY` e `CLOUDINARY_API_SECRET` no `.env` local ou nas variáveis do ambiente de hospedagem. Não envie nem registre essas credenciais no frontend ou no repositório. Sem as credenciais, o backend inicia normalmente, mas o upload responde `503`.

O endpoint `POST /api/admin/produtos/com-imagens` recebe `dados` como JSON e três partes `imagens` em `multipart/form-data`. O endpoint `PUT /api/admin/produtos/{id}/edicao` recebe os metadados e a ordem desejada por IDs; partes `imagem0`, `imagem1` e `imagem2` são opcionais e substituem as imagens nas posições correspondentes. O backend valida novamente formato e tamanho, envia os arquivos ao Cloudinary e persiste a URL segura e o `public_id`; em caso de falha antes do commit, tenta remover os arquivos recém-enviados.

O endpoint `DELETE /api/admin/produtos/{id}` solicita a exclusão. Quando houver imagens Cloudinary, retorna `202 Accepted`, oculta o produto do catálogo e mantém a exclusão pendente até concluir todas as remoções. Um processamento agendado tenta novamente falhas com espera exponencial limitada. O endpoint JSON existente `POST /api/admin/produtos`, que recebe URLs HTTPS, permanece disponível.

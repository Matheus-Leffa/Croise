# 5. Segurança e autenticação

## Modelo de acesso
Existe uma única administradora. Visitantes podem consultar o catálogo público sem autenticação.

Não implementar cadastro público de usuários ou múltiplas contas administrativas.

## Autenticação por sessão
Utilizar Spring Security com autenticação baseada em sessão e cookie HttpOnly. Não utilizar JWT nesta arquitetura inicial.

Requisitos:
- Sessão gerenciada pelo backend.
- Cookie de sessão com `HttpOnly`.
- Configurar `Secure` em produção.
- Configurar `SameSite` de acordo com a arquitetura de hospedagem.
- Invalidar a sessão no logout.
- Não armazenar credenciais nem identificadores de sessão em `localStorage` ou `sessionStorage`.
- Proteger todos os endpoints administrativos no backend.

Os guards do Angular são apenas controles de navegação e não substituem a autorização no servidor.

## Proteção CSRF
A proteção CSRF é obrigatória desde a configuração inicial do Spring Security.

Requisitos:
- Utilizar a proteção CSRF do Spring Security.
- Proteger operações que alteram dados.
- Implementar no Angular o envio do token CSRF nas requisições que exigem proteção.
- Não desabilitar CSRF para contornar problemas de integração.
- Testar requisições sem sessão, sem token CSRF e com token válido.
- Explicar a relação entre cookies, CSRF e CORS.

## CORS e cookies
Configurar CORS de forma restritiva, permitindo somente origens necessárias. Configurar credenciais quando a arquitetura exigir envio de cookies entre origens. Não combinar credenciais com origem curinga (`*`).

Escolher `SameSite` e demais atributos de cookie considerando os domínios reais de frontend e backend em desenvolvimento e produção. Documentar a configuração final.

## Criação inicial da administradora
Criar mecanismo seguro e idempotente de inicialização:
1. Receber nome, e-mail e senha inicial por variáveis de ambiente ou mecanismo seguro equivalente.
2. Verificar se já existe administradora.
3. Criar somente se ainda não existir.
4. Armazenar senha com BCrypt.
5. Não disponibilizar endpoint público de cadastro.
6. Não incluir credenciais padrão no código nem no repositório.

Definir como as variáveis serão fornecidas em ambiente local e na Render, sem registrá-las em arquivos versionados.

## Boas práticas adicionais
- Validar entradas no backend.
- Não retornar detalhes internos de exceções ao cliente.
- Não registrar senhas, cookies, tokens ou dados sensíveis nos logs.
- Proteger uploads de imagem por tipo, tamanho e validação.
- Manter dependências atualizadas e revisar configurações de produção.

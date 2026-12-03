# 6. Banco de dados e persistência

## Tecnologia
PostgreSQL com Spring Data JPA e Flyway.

## Entidades iniciais

### Administrador
- `id`
- `nome`
- `email`
- `senha`
- `criado_em`

A senha deve conter somente hash BCrypt. Garantir unicidade do e-mail. Como há uma única administradora, o mecanismo de inicialização não deve criar outra conta se já existir uma.

### Categoria
- `id`
- `nome`
- `descricao`

### Produto
- `id`
- `nome`
- `descricao`
- `preco`
- `publicado`
- `categoria_id`
- `criado_em`
- `atualizado_em`

### ImagemProduto
Avaliar entidade específica para organizar as três fotografias:
- `id`
- `produto_id`
- `url`
- `cloudinary_public_id` (opcional, para identificar o arquivo no provedor externo)
- `ordem`

Garantir que cada produto tenha exatamente três imagens cadastradas quando estiver disponível/publicado no catálogo. Definir como essa regra será validada no fluxo de cadastro e edição.

## Relacionamentos e integridade
- Um produto pertence a uma única categoria.
- Uma categoria pode estar associada a vários produtos.
- Um produto possui três imagens.
- A exclusão de categoria deve ser restrita enquanto houver produtos associados.
- A exclusão permanente de produto deve tratar também os arquivos no serviço externo.

## Migrações
Criar e manter migrations Flyway versionadas. Não usar atualização automática do schema em produção.

## Tipos e restrições
- Usar `NUMERIC`/`DECIMAL` para preço.
- Definir `NOT NULL`, `UNIQUE`, chaves estrangeiras e demais restrições conforme as regras.
- Definir índices úteis para pesquisa por nome, publicação e categoria conforme a estratégia de consulta.
- Considerar timestamps de criação e atualização.

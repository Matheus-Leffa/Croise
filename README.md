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

1. Copie `.env.example` para `.env` e defina `DB_PASSWORD` com uma senha local.
2. Inicie o PostgreSQL: `docker compose up -d postgres`.
3. Configure `DB_USERNAME` e `DB_PASSWORD` no ambiente do processo que iniciar o backend. Por padrão, o backend usa `jdbc:postgresql://localhost:5432/croise`; substitua `DB_URL` se alterar a porta ou o banco.
4. No PowerShell, inicie o backend com:

   ```powershell
   $env:DB_USERNAME = "croise_app"
   $env:DB_PASSWORD = "a-mesma-senha-definida-no-.env"
   .\croise-backend\mvnw.cmd -f .\croise-backend\pom.xml spring-boot:run
   ```

O Compose desta etapa inicia apenas o PostgreSQL; os serviços Angular e Spring Boot serão adicionados nas etapas correspondentes. O Flyway aplica as migrações versionadas. O Hibernate está configurado para validar os mapeamentos quando as entidades forem adicionadas, sem atualizar o schema automaticamente.

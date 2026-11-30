# 8. Testes, qualidade e responsividade

## Testes de backend
Desenvolver testes junto com cada funcionalidade:
- Testes unitários com JUnit 5 e Mockito.
- Testes de integração com Spring Boot Test.
- Testes de endpoints.
- Testes de autenticação e autorização.
- Testes CSRF.
- Testes das regras de publicação e despublicação.
- Testes de pesquisa e filtros.
- Testes de integridade de categoria.
- Testes de falhas/retentativas no armazenamento externo.

## Testes de frontend
- Testes de componentes.
- Testes de serviços.
- Testes de filtros e query parameters.
- Testes de navegação e guards.
- Testes de estados de carregamento e erro.
- Testes da galeria/modal e acessibilidade relevante.

## Responsividade
Referências de largura:
- Smartphones: até 767px.
- Tablets: 768px a 1023px.
- Notebooks/desktops: 1280px a 1439px.
- Telas acima de 1439px.

Não tratar essas faixas como limites rígidos. Garantir boa experiência em larguras intermediárias.

## Qualidade
Não considerar uma funcionalidade concluída sem executar os testes pertinentes. Informar quais testes foram executados e seus resultados. Evitar adicionar dependências sem necessidade.

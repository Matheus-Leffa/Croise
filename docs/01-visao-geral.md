# 1. Visão geral — CROISÉ by Gabi

## Objetivo
Desenvolver uma aplicação web para apresentar peças artesanais de crochê que podem ser confeccionadas sob encomenda. A aplicação terá um catálogo público e um painel administrativo para manutenção do catálogo.

O projeto deve ser adequado para publicação real, com segurança, baixo custo operacional e possibilidade de evolução.

## Público e perfis
- Visitante: consulta o catálogo, pesquisa e filtra produtos e visualiza detalhes.
- Administradora: existe somente uma conta administrativa; pode gerenciar produtos e categorias.

Não haverá cadastro público de clientes nem múltiplas contas administrativas.

## Natureza do catálogo
Os produtos representam modelos/referências de peças que podem ser confeccionadas sob encomenda. O catálogo não representa estoque disponível.

Não fazem parte do escopo:
- Controle de estoque ou quantidade disponível.
- Carrinho de compras.
- Checkout ou processamento de pedidos.
- Pagamentos.
- Cálculo ou gestão de frete.

## Tecnologias
- Frontend: Angular, TypeScript, HTML e CSS.
- Backend: Java 21 e Spring Boot.
- Persistência: PostgreSQL e Spring Data JPA.
- Segurança: Spring Security.
- Migrações: Flyway.
- Testes: JUnit 5, Mockito, Spring Boot Test e testes Angular.
- Ambiente: Docker e Docker Compose.
- Hospedagem inicial: Render.
- Imagens: serviço externo de armazenamento.

## Idioma
Utilizar português brasileiro na interface, documentação, comentários, mensagens e nomenclatura quando adequado. Respeitar convenções técnicas consolidadas das linguagens e frameworks.

## Identidade visual
A marca deve transmitir elegância, delicadeza, sofisticação, minimalismo e valorização do trabalho artesanal.

Paleta de cores:
- 70%: `#F9F2E8` — creme.
- 20%: `#60623D` — verde oliva.
- 10%: `#E29E9F` — rosa.

Dar destaque às fotografias dos produtos e manter boa legibilidade.

Referência visual: https://brunaulbrichstore.com.br/
Usar como inspiração de organização e apresentação, sem reproduzir exatamente o site.

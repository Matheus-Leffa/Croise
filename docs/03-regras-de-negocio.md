# 3. Regras de negócio

## Produtos sob encomenda
O catálogo apresenta modelos de peças que podem ser confeccionadas sob encomenda. Não representa estoque disponível.

Não implementar controle de estoque, quantidade disponível, carrinho, checkout, pagamento, pedidos ou frete.

## Preço
Cada produto possui um preço de referência editável pela administradora. Utilizar `BigDecimal` no Java e `NUMERIC`/`DECIMAL` no PostgreSQL. Não utilizar `float` ou `double` para valores monetários.

No modal de detalhes, apresentar:
> Valor de referência. O preço pode variar conforme o tamanho e as características solicitadas.

## Imagens
Cada produto terá três fotografias JPEG, com até 200.000 bytes por arquivo. O sistema deve permitir cadastrar, substituir individualmente e reordenar as imagens, preservando a ordem da galeria.

## Publicação
Produtos publicados são visíveis no catálogo público. Produtos despublicados permanecem cadastrados, mas ficam invisíveis ao público. Do lado da administradora, um produto despublicado deve ter um efeito mais opaco que sinalize o estado atual do produto.

A regra de visibilidade deve ser aplicada no backend, não apenas no Angular.

## Exclusão permanente de produto e imagens
Quando um produto for excluído permanentemente:
1. Identificar as imagens associadas.
2. Marcar o produto como exclusão pendente e ocultá-lo do catálogo público.
3. Registrar os `public_id` para remoção no serviço externo.
4. Remover os registros das imagens e o produto do banco somente após confirmar a remoção de todos os arquivos.
5. Em falhas de comunicação, manter a pendência e reagendar tentativas com intervalo crescente.
6. Informar à administradora se a exclusão foi concluída ou está pendente.

O banco de dados e o armazenamento externo não compartilham uma transação atômica. Não presumir atomicidade entre os sistemas. Projetar uma estratégia resiliente, por exemplo, estado de exclusão pendente, registro de falhas e processo de retentativa, evitando arquivos órfãos e inconsistências.

A implementação processa as pendências em lote a cada 60 segundos e usa espera exponencial limitada entre tentativas. A estratégia concreta deve ser coberta por testes antes de ser considerada concluída.

## Categorias
Cada produto deve estar associado a exatamente uma categoria.

Uma categoria só pode ser excluída quando não houver produtos associados. Se houver vínculos, impedir a exclusão e informar que os produtos precisam ser reclassificados primeiro.

Não excluir produtos automaticamente nem deixar referências inválidas. Aplicar validação no serviço/backend e restrição de integridade no banco, como `ON DELETE RESTRICT` ou equivalente.

## Pesquisa e filtros
A pesquisa por nome e os filtros de categoria devem poder ser combinados.

Exemplo:
`/?busca=croche&categorias=1,2`

A seleção de várias categorias usa IDs numéricos separados por vírgula e lógica OR: um produto é retornado se pertencer a qualquer categoria selecionada. A pesquisa textual combinada com categorias deve restringir o conjunto de resultados.

Atualizar os query parameters ao alterar pesquisa/filtros. Preservar estado ao recarregar a página, permitir compartilhar a URL e respeitar o histórico de navegação.

Definir um formato único e consistente para os parâmetros entre Angular e backend. Pode-se usar lista separada por vírgulas ou parâmetros repetidos, mas a escolha deve ser documentada.

A filtragem deve ocorrer no backend/PostgreSQL, não apenas no navegador. Produtos despublicados nunca devem aparecer nos resultados públicos.

## Administradora única
O sistema terá somente uma administradora. Não implementar cadastro público, gestão de múltiplos administradores ou fluxo de clientes autenticados.

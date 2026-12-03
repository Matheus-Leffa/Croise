# 2. Requisitos funcionais

## 2.1 Catálogo público

A página inicial apresenta:

1. Cabeçalho.
2. Navegação/filtros por categoria.
3. Faixa horizontal com mensagem em movimento contínuo, controle acessível de pausa e apresentação estática para quem prefere movimento reduzido.
4. Carrossel com duas ou três imagens de destaque.
5. Grade de produtos.
6. Rodapé com informações sobre a marca e contato.

### Cabeçalho

- Campo de pesquisa à esquerda.
- Marca CROISÉ centralizada.
- Acesso administrativo à direita.

### Categorias

Exibir categorias cadastradas pela administradora, por exemplo Tops, Saias e Vestidos. Os filtros são toggles: clicar ativa; clicar novamente desativa. Mais de uma categoria pode ficar selecionada ao mesmo tempo.

Quando várias categorias forem selecionadas, retornar produtos pertencentes a qualquer uma delas (OR).

### Cards de produto

Cada card deve conter exclusivamente:

- Fotografia principal.
- Nome da peça.
- Preço de referência.
- Ação para visualizar detalhes.

Não exibir descrição, galeria ou outras informações adicionais no card. A ação abre o modal de detalhes.

Priorizar quatro a cinco cards por linha em notebooks quando a largura permitir, sem sacrificar responsividade.

### Modal de detalhes

Apresentar:

- Galeria com três fotografias.
- Nome da peça.
- Descrição.
- Preço de referência.
- Categoria.
- Aviso: “Valor de referência. O preço pode variar conforme o tamanho e as características solicitadas.”

A galeria deve exibir uma imagem principal e três miniaturas selecionáveis. Ao selecionar uma miniatura, atualizar a imagem principal sem fechar o modal ou navegar para outra rota. Em dispositivos móveis, avaliar navegação por gestos.

O modal deve ter botão de fechar, fechar com Escape, comportamento adequado de foco, semântica acessível e layout adaptado a telas pequenas.

Não criar página individual para cada produto nesta primeira versão.

### Rodapé

Incluir seções “Sobre” e “Entre em contato”. A integração com WhatsApp e o conteúdo definitivo de contato serão definidos no final do projeto.

## 2.2 Painel administrativo

Rotas sugeridas:

- `/admin/login`: login.
- `/admin`: painel.
- `/admin/produtos`: gerenciamento de produtos.
- `/admin/categorias`: gerenciamento de categorias.

O painel deve permitir:

- Cadastrar produtos.
- Enviar exatamente três fotografias JPEG por produto, por seleção de arquivos ou arrastar e soltar, com limite de 200.000 bytes por imagem.
- Editar nome, descrição, preço, categoria e estado de publicação.
- Substituir fotografias individualmente e reordenar a galeria.
- Publicar e despublicar produtos.
- Excluir produtos permanentemente, com confirmação e indicação de exclusão pendente quando a remoção das imagens externas precisar de retentativa.
- Criar e editar categorias.

Apenas a administradora autenticada pode executar operações administrativas.

## 2.3 Estados dos produtos

- **Publicado:** aparece no catálogo público.
- **Despublicado:** permanece no banco de dados e no painel, mas não aparece no catálogo público.
- **Excluído:** removido permanentemente do banco de dados, com remoção correspondente das imagens no serviço externo.

A exclusão permanente deve exigir confirmação explícita. Enquanto a remoção das imagens externas estiver pendente, o produto não deve aparecer no catálogo público.

O backend deve garantir que produtos despublicados nunca sejam retornados pelos endpoints públicos, independentemente dos filtros ou parâmetros recebidos.

## 2.4 Categorias

Cada produto pertence obrigatoriamente a uma única categoria.

A administradora pode criar e editar categorias. Uma categoria somente pode ser excluída quando não houver nenhum produto associado a ela. Não excluir nem reclassificar produtos automaticamente.

O backend deve validar essa regra e o banco deve preservar a integridade referencial.

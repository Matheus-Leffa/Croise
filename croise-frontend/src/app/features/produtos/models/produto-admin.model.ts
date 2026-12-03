export interface ImagemAdminResponse {
  id: number;
  url: string;
  ordem: number;
}

export interface ProdutoAdminResponse {
  id: number;
  nome: string;
  descricao: string;
  preco: number;
  categoriaId: number;
  categoriaNome: string;
  publicado: boolean;
  exclusaoPendente: boolean;
  imagens: ImagemAdminResponse[];
}

export interface ProdutoCadastroRequest {
  nome: string;
  descricao: string;
  preco: number;
  categoriaId: number;
  publicado: boolean;
}

export interface ProdutoEdicaoRequest extends ProdutoCadastroRequest {
  ordemImagens: number[];
}

export interface ProdutoExclusaoResponse {
  id: number;
  pendente: boolean;
  mensagem: string;
}

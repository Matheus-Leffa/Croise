export interface ProdutoAdminResponse {
  id: number;
  nome: string;
  descricao: string;
  preco: number;
  categoriaId: number;
  categoriaNome: string;
  publicado: boolean;
  imagens: string[];
}

export interface ProdutoCadastroRequest {
  nome: string;
  descricao: string;
  preco: number;
  categoriaId: number;
  publicado: boolean;
}

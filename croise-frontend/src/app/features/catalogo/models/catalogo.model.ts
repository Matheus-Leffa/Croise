export interface CategoriaResponse {
  id: number;
  nome: string;
  descricao: string | null;
}

export interface ProdutoResumoResponse {
  id: number;
  nome: string;
  preco: number;
  imagemPrincipalUrl: string;
}

export interface ProdutoDetalheResponse {
  id: number;
  nome: string;
  descricao: string;
  preco: number;
  categoriaId: number;
  categoriaNome: string;
  imagens: string[];
}

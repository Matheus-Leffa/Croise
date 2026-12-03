export interface SessaoAdministradora {
  autenticado: boolean;
  email: string;
  nome: string;
}

export interface CsrfTokenResponse {
  headerName: string;
  token: string;
}

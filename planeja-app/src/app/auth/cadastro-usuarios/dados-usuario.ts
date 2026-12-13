export type ModoFormulario = 'LOGIN' | 'CADASTRO';

export interface CadastroUsuarioForm {
  nome: string;
  login: string;
  senha: string;
}

export interface LoginForm {
  login: string;
  senha: string;
}

export interface AuthResponse {
  token: string;
  tipo: string;
  expiraEm: number;
  nomeUsuario: string;
}

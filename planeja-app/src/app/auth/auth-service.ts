import { inject, Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { AuthResponse, CadastroUsuarioForm, LoginForm } from './cadastro-usuarios/dados-usuario';
import { Observable, tap } from 'rxjs';
import { Router } from '@angular/router';
import { jwtDecode } from 'jwt-decode';
import {environmentProd} from '../../environments/environment-prod';

interface JwtPayload {
  exp: number;
  nome: string;
}

@Injectable({
  providedIn: 'root',
})
export class AuthService {
  private readonly token_key = 'token_sessao';
  private readonly nome_usuario_key = 'nome_usuario_sessao';
  private apiUrl = environmentProd.apiUrl;
  private http = inject(HttpClient);
  private logoutTimer?: ReturnType<typeof setTimeout>;
  private router = inject(Router);

  cadastrar(dados: CadastroUsuarioForm): Observable<AuthResponse> {
    const endpoint = `${this.apiUrl}/auth/signup`;
    return this.http
      .post<AuthResponse>(endpoint, dados)
      .pipe(tap((response) => this.salvarSessao(response)));
  }

  logar(dados: LoginForm): Observable<AuthResponse> {
    const endpoint = `${this.apiUrl}/auth/signin`;

    return this.http
      .post<AuthResponse>(endpoint, dados)
      .pipe(tap((response) => this.salvarSessao(response)));
  }

  salvarSessao(response: AuthResponse) {
    const token = response.token;
    const nome = response.nomeUsuario;

    localStorage.setItem(this.token_key, token);
    localStorage.setItem(this.nome_usuario_key, nome);

    this.agendarLogoutPorExpiracao();
  }

  iniciarSessaoSalva() {
    if (this.isTokenExpirado()) {
      this.logout(false);
      return;
    }

    this.agendarLogoutPorExpiracao();
  }

  getToken(): string | null {
    return localStorage.getItem(this.token_key);
  }

  getNomeUsuario(): string | null {
    return localStorage.getItem(this.nome_usuario_key);
  }

  isAutenticado(): boolean {
    if (!this.getToken()) {
      return false;
    }

    return !this.isTokenExpirado();
  }

  isTokenExpirado(): boolean {
    const exp = this.getTokenExpiration();
    if (!exp) {
      return false;
    }
    const expiracaoEmMilissegundos = exp * 1000;
    return Date.now() >= expiracaoEmMilissegundos;
  }

  logout(redirecionar = true) {
    localStorage.removeItem(this.token_key);
    localStorage.removeItem(this.nome_usuario_key);

    if (this.logoutTimer) {
      clearTimeout(this.logoutTimer);
    }

    if (redirecionar) {
      this.router.navigate(['/login']);
    }
  }

  getTokenExpiration(): number | null {
    const token = this.getToken();
    if (!token) {
      return null;
    }

    try {
      const payload = jwtDecode<JwtPayload>(token);
      if (!payload.exp) {
        return null;
      }
      return payload.exp;
    } catch {
      return null;
    }
  }

  agendarLogoutPorExpiracao() {
    const exp = this.getTokenExpiration();
    if (!exp) {
      return;
    }

    if (this.logoutTimer) {
      clearTimeout(this.logoutTimer);
    }

    const expiracaoEmMilissegundos = exp * 1000;
    const tempoRestanteParaExpirar = expiracaoEmMilissegundos - Date.now();

    this.logoutTimer = setTimeout(() => this.logout(true), tempoRestanteParaExpirar);
  }
}

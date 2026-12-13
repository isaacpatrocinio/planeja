import { Component, inject, input } from '@angular/core';
import {AuthService} from '../../../auth/auth-service';

@Component({
  selector: 'app-header',
  imports: [],
  templateUrl: './header.html',
  styleUrl: './header.scss',
})
export class Header {
  titulo = input.required<string>();
  authService = inject(AuthService);
  nomeUsuario = this.authService.getNomeUsuario();
}

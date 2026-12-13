import { Component, inject, OnInit } from '@angular/core';
import {
  FormControl,
  FormGroup,
  FormsModule,
  ReactiveFormsModule,
  Validators,
} from '@angular/forms';
import { AuthService } from '../auth-service';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';
import { ToastrService } from '@iqx-limited/ngx-toastr';
import { CadastroUsuarioForm, LoginForm, ModoFormulario } from './dados-usuario';

interface UsuarioForm {
  nome: FormControl<string>;
  login: FormControl<string>;
  senha: FormControl<string>;
}

@Component({
  selector: 'app-cadastro-usuarios',
  imports: [FormsModule, ReactiveFormsModule, CommonModule],
  templateUrl: './cadastro-usuarios.html',
  styleUrl: './cadastro-usuarios.scss',
})
export class CadastroUsuarios implements OnInit {
  form!: FormGroup<UsuarioForm>;
  modo: ModoFormulario = 'LOGIN';
  service = inject(AuthService);
  router = inject(Router);
  toast = inject(ToastrService);

  ngOnInit() {
    this.form = new FormGroup<UsuarioForm>({
      nome: new FormControl<string>('', { nonNullable: true }),
      login: new FormControl<string>('', { nonNullable: true, validators: Validators.required }),
      senha: new FormControl<string>('', {
        nonNullable: true,
        validators: [Validators.required, Validators.minLength(6)],
      }),
    });

    if (this.service.isAutenticado()) {
      this.router.navigate(['/paginas']);
    }
  }

  get senhaTamanho(): number {
    const tamanho = this.form.controls.senha.value?.length ?? 0;
    return Math.min(tamanho, 6)
  }

  alterarModo(modo: ModoFormulario) {
    this.modo = modo;

    if (modo === 'CADASTRO') {
      this.form.controls.nome.setValidators(Validators.required);
    } else {
      this.form.controls.nome.clearValidators();
    }
    this.form.controls.nome.updateValueAndValidity();
  }

  handleSubmit() {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      this.toast.error('Verifique os dados informados.');
      return;
    }

    if (this.modo === 'CADASTRO') {
      const dados = this.form.value as CadastroUsuarioForm;
      this.service.cadastrar(dados).subscribe({
        next: () => {
          this.onAuthSuccess();
          this.toast.success('Cadastrado com sucesso.');
        },
        error: (error) => {
          this.onAuthError(error);
        },
      });
      return;
    }

    const dadosLogin = this.form.value as LoginForm;
    this.service.logar(dadosLogin).subscribe({
      next: () => {
        this.onAuthSuccess();
        this.toast.success('Autenticado com sucesso.');
      },
      error: (error) => {
        this.onAuthError(error);
      },
    });
  }

  onAuthSuccess() {
    this.router.navigate(['/paginas']);
  }

  onAuthError(response: any) {
    if (response.status === 401) {
      this.toast.error('Login ou senha inválidos.');
      return;
    }

    if (response.status === 422) {
      this.toast.error('Verifique os dados informados.');
      return;
    }

    this.toast.error('Ocorreu um erro ao autenticar.');
  }
}

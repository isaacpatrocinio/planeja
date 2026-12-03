import { Component, inject, OnInit } from '@angular/core';
import { DadosLancamentoForm, TipoLancamento } from '../dados-lancamento';
import { FormControl, FormGroup, Validators, ɵInternalFormsSharedModule, ReactiveFormsModule } from '@angular/forms';
import { ToastrService } from '@iqx-limited/ngx-toastr';
import { LancamentoService } from '../lancamento-service';
import { DetalhesCartao } from '../../cartoes/dados-cartao';
import { DetalhesCategoria } from '../../categorias/dados-categoria';
import { forkJoin } from 'rxjs';
import { Header } from '../../common/components/header/header';
import { CommonModule } from '@angular/common';
import { NgxMaskDirective } from 'ngx-mask';
import { ValidationResponse } from '../../common/validation/validation-error-model';
import { RouterLink } from '@angular/router';

interface CadastroLancamentoForm {
  categoriaId: FormControl<string>;
  descricao: FormControl<string>;
  data: FormControl<string>;
  valor: FormControl<string>;
  tipo: FormControl<TipoLancamento | ''>;
  cartaoId: FormControl<string>;
}

@Component({
  selector: 'app-cadastro-lancamento',
  imports: [Header, ɵInternalFormsSharedModule, ReactiveFormsModule, CommonModule, NgxMaskDirective, RouterLink],
  templateUrl: './cadastro-lancamento.html',
  styleUrl: './cadastro-lancamento.scss',
})
export class CadastroLancamento implements OnInit {

  form!: FormGroup<CadastroLancamentoForm>;
  toast = inject(ToastrService);
  service = inject(LancamentoService);
  categoriasAtivas: DetalhesCategoria[] = [];
  cartoesAtivos: DetalhesCartao[] = [];

  isFormInvalid(): boolean {
    if (this.form.invalid) {
      this.toast.error('Erro de validação, verifique os valores informados.')
      this.form.markAllAsTouched()
      return true
    }
    return false
  }

  isDespesa(): boolean {
    return this.form.controls.tipo.value === 'DESPESA'
  }

  handleSubmit() {
    if (this.isFormInvalid()) return

    const dados = this.form.value as DadosLancamentoForm
    this.service.criar(dados)
      .subscribe({
        next: () => {
          this.toast.success('Lançamento cadastrado com sucesso!')
          this.form.reset()
        },
        error: (error) => {

        }
      })

  }

  handleTipoChange(): void {
    if (!this.isDespesa()) {
      this.form.controls.cartaoId.setValue('')
      this.form.controls.cartaoId.setErrors(null)
    }
  }

  inicializarDropdowns(): void {
    forkJoin({
      categorias: this.service.listarCategoriasDisponiveis(),
      cartoes: this.service.listarCartoesDisponiveis()
    }).subscribe({
      next: (resultado) => {
        this.categoriasAtivas = resultado.categorias
        this.cartoesAtivos = resultado.cartoes
      },
      error: () => {
        this.toast.error('Erro ao carregar categorias/cartões.')
      }
    })
  }

  private aplicarErroValidacaoApi(response: ValidationResponse): void {
    response
      .camposInvalidos
      .forEach(c => {
        const control = this.form.get(c.campo)
        if (control) {
          control.setErrors(
            { apiError: c.erro }
          )
          control.markAsTouched()
        }
      })
  }

  private onApiError(response: any): void {
    if (response.status === 422) {
      this.aplicarErroValidacaoApi(response.error)
      this.toast.error('Erro de validação. Verifique os campos informados.')
      return
    }
    this.toast.error('Ocorreu um erro a processar a requisição.')
  }

  ngOnInit(): void {
    this.form = new FormGroup<CadastroLancamentoForm>({
      categoriaId: new FormControl<string>('', { nonNullable: true, validators: Validators.required }),
      descricao: new FormControl<string>('', { nonNullable: true, validators: Validators.required }),
      data: new FormControl<string>('', { nonNullable: true, validators: Validators.required }),
      valor: new FormControl<string>('', { nonNullable: true, validators: [Validators.required, Validators.min(1)] }),
      tipo: new FormControl<TipoLancamento | ''>('', { nonNullable: true, validators: Validators.required }),
      cartaoId: new FormControl<string>('', { nonNullable: true })
    });

    this.inicializarDropdowns();
  }
}
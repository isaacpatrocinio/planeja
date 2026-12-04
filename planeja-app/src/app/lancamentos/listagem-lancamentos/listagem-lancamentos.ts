import { Component, HostListener, inject, OnInit } from '@angular/core';
import { Header } from '../../common/components/header/header';
import { DetalhesLancamento, FiltroLancamento, TipoLancamento } from '../dados-lancamento';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { LancamentoService } from '../lancamento-service';
import { ToastrService } from '@iqx-limited/ngx-toastr';
import { Observable } from 'rxjs';
import { PageResult } from '../../common/pagination/page-result';
import { DetalhesCategoria } from '../../categorias/dados-categoria';

interface FiltrosForm {
  mes: FormControl<string>;
  tipo: FormControl<TipoLancamento | ''>;
  categoriaId: FormControl<string>;
}

@Component({
  selector: 'app-listagem-lancamentos',
  imports: [Header, CommonModule, RouterLink, ReactiveFormsModule],
  templateUrl: './listagem-lancamentos.html',
  styleUrl: './listagem-lancamentos.scss',
})
export class ListagemLancamentos implements OnInit {
  service = inject(LancamentoService)
  toast = inject(ToastrService)

  listagem$!: Observable<PageResult<DetalhesLancamento>>
  categorias: DetalhesCategoria[] = []
  paginaAtual = 0
  tamanhoPagina = 5

  form!: FormGroup

  ngOnInit(): void {
    this.form = new FormGroup<FiltrosForm>({
      mes: new FormControl<string>('', { nonNullable: true }),
      tipo: new FormControl<TipoLancamento | ''>('', { nonNullable: true }),
      categoriaId: new FormControl<string>('', { nonNullable: true })
    });

    this.listarLancamentos()
    this.listarCategoriasFiltro()
  }

  listarLancamentos(): void {
    const mes = this.form.get('mes')?.value
    const tipo = this.form.get('tipo')?.value
    const categoriaId = this.form.get('categoriaId')?.value
    this.listagem$ = this.service.listar({
      page: this.paginaAtual,
      size: this.tamanhoPagina,
      mes: mes || undefined,
      tipo: tipo || undefined,
      categoriaId: categoriaId || undefined
    })
  }

  listarCategoriasFiltro() {
    this.service.listarCategoriasParaFiltrar()
      .subscribe({
        next: (resultado: DetalhesCategoria[]) => {
          this.categorias = resultado
        },
        error: () => {
          this.toast.error("Erro ao carregar categorias para filtragem.")
        }
      })
  }

  aplicarFiltros(): void {
    this.paginaAtual = 0
    this.listarLancamentos()
  }

  limparFiltros() {
    this.form.reset()
  }

  deletar(id: string) {
    this.service
      .deletarLancamento(id)
      .subscribe({
        next: () => {
          this.toast.success("Registro deletado com sucesso!")
          this.listarLancamentos()
        },
        error: () => {
          this.toast.error("Ocorreu um erro ao deletar o registro.")

        }
      })
  }

  navegar(pagina: number): void {
    this.paginaAtual = pagina
    this.listarLancamentos()
  }

  navegarProximo(listagem: PageResult<DetalhesLancamento>): void {
    if (!listagem.last) {
      this.navegar(listagem.number + 1)
    }
  }

  navegarAnterior(listagem: PageResult<DetalhesLancamento>): void {
    if (!listagem.first) {
      this.navegar(listagem.number - 1)
    }
  }

  paginas(totalPages: number): number[] {
    return Array.from(
      { length: totalPages },
      (value, index) => index
    )
  }

  registroInicial(listagem: PageResult<DetalhesLancamento>) {
    if (listagem.totalElements === 0) return 0

    return (listagem.number * listagem.size) + 1
  }

  registroFinal(listagem: PageResult<DetalhesLancamento>) {
    if (listagem.totalElements === 0) return 0

    return (Math.min((listagem.number + 1) * listagem.size, listagem.totalElements))
  }

  // // //
  lancamentoParaExcluir: DetalhesLancamento | null = null
  excluindo = false

  abrirConfirmacao(lancamento: DetalhesLancamento): void {
    this.lancamentoParaExcluir = lancamento
  }

  @HostListener('document:keydown.escape')
  cancelarExclusao(): void {
    if (this.excluindo) return
    this.lancamentoParaExcluir = null
  }

  confirmarExclusao(): void {
    if (!this.lancamentoParaExcluir) return

    this.excluindo = true
    this.service
      .deletarLancamento(this.lancamentoParaExcluir.id)
      .subscribe({
        next: () => {
          this.toast.success("Registro deletado com sucesso!")
          this.fecharModal()
          this.listarLancamentos()
        },
        error: () => {
          this.toast.error("Ocorreu um erro ao deletar o registro.")
          this.fecharModal()
        }
      })
  }

  private fecharModal(): void {
    this.excluindo = false
    this.lancamentoParaExcluir = null
  }
}
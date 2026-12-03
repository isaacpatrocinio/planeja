export type TipoLancamento = 'RECEITA' | 'DESPESA';

export interface DadosLancamentoForm {
    categoriaId: string;
    descricao: string;
    tipo: TipoLancamento;
    data: string;
    valor: string;
    cartaoId?: string | null;
}

export interface DetalhesLancamento {
    id: string;
    descricao: string;
    categoriaId: string;
    categoriaNome: string;
    cartaoId?: string | null;
    cartaoNome?: string;
    tipo: TipoLancamento;
    data: Date;
    valor: number;
}

export class FiltroLancamento {
    mes!: string;
    tipo!: TipoLancamento;
    categoriaId!: string;
    page!: number;
    size!: number;
}
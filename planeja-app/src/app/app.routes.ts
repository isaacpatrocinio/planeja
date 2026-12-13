import { Routes } from '@angular/router';
import { CadastroCartao } from './cartoes/cadastro-cartao/cadastro-cartao';
import { ListagemCartoes } from './cartoes/listagem-cartoes/listagem-cartoes';
import { CadastroCategoria } from './categorias/cadastro-categoria/cadastro-categoria';
import { Template } from './template/template';
import { ListagemCategorias } from './categorias/listagem-categorias/listagem-categorias';
import { CadastroLancamento } from './lancamentos/cadastro-lancamento/cadastro-lancamento';
import { ListagemLancamentos } from './lancamentos/listagem-lancamentos/listagem-lancamentos';
import { DashboardPage } from './dashboard/dashboard-page/dashboard-page';
import { CadastroUsuarios } from './auth/cadastro-usuarios/cadastro-usuarios';
import { authGuard } from './auth/auth-guard';

export const routes: Routes = [
  {
    path: 'login',
    component: CadastroUsuarios,
  },
  {
    path: '',
    redirectTo: 'login',
    pathMatch: 'full',
  },
  {
    path: 'paginas',
    component: Template,
    canActivate: [authGuard],
    children: [
      {
        path: '',
        redirectTo: 'dashboard',
        pathMatch: 'full',
      },
      {
        path: 'dashboard',
        component: DashboardPage,
      },
      {
        path: 'cadastro-cartoes',
        component: CadastroCartao,
      },
      {
        path: 'listagem-cartoes',
        component: ListagemCartoes,
      },
      {
        path: 'cadastro-categorias',
        component: CadastroCategoria,
      },
      {
        path: 'listagem-categorias',
        component: ListagemCategorias,
      },
      {
        path: 'cadastro-lancamentos',
        component: CadastroLancamento,
      },
      {
        path: 'listagem-lancamentos',
        component: ListagemLancamentos,
      },
    ],
  },
  {path: '**', redirectTo: 'login'}
];

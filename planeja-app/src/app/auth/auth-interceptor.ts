import { HttpInterceptorFn } from '@angular/common/http';
import { AuthService } from './auth-service';
import { inject } from '@angular/core';
import { catchError, EMPTY, throwError } from 'rxjs';

export const authInterceptor: HttpInterceptorFn = (request, next) => {
  const authService = inject(AuthService);
  const isRequisicaoDeAutenticacao =
    request.url.includes('/auth/signin') || request.url.includes('/auth/signup');

  if (!isRequisicaoDeAutenticacao && authService.isTokenExpirado()) {
    authService.logout(true);
    return EMPTY;
  }

  const token = authService.getToken();
  const requestModificada =
    !isRequisicaoDeAutenticacao && token
      ? request.clone({ setHeaders: { Authorization: `Bearer ${token}` } })
      : request;

  return next(requestModificada).pipe(
    catchError((erro) => {
      if (erro.status === 401 && !isRequisicaoDeAutenticacao) {
        authService.logout(true);
        return EMPTY;
      }

      return throwError(() => erro);
    }),
  );
};

import { HttpInterceptorFn, HttpErrorResponse } from '@angular/common/http';
import { inject } from '@angular/core';
import { Router } from '@angular/router';
import { catchError, throwError } from 'rxjs';

export const errorInterceptor: HttpInterceptorFn = (req, next) => {
  const router = inject(Router);

  return next(req).pipe(
    catchError((error: HttpErrorResponse) => {
      let errorMessage = 'Error desconocido';

      if (error.error instanceof ErrorEvent) {
        // Error del lado del cliente
        errorMessage = `Error: ${error.error.message}`;
      } else {
        // Error del lado del servidor
        if (error.error?.message) {
          errorMessage = error.error.message;
        } else if (error.status === 0) {
          errorMessage = 'No se puede conectar al servidor. Verifica tu conexión.';
        } else if (error.status === 401) {
          errorMessage = 'No autorizado. Por favor inicia sesión nuevamente.';
          localStorage.removeItem('userId');
          router.navigate(['/login']);
        } else if (error.status === 404) {
          errorMessage = 'Recurso no encontrado.';
        } else if (error.status >= 500) {
          errorMessage = 'Error del servidor. Intenta más tarde.';
        } else {
          errorMessage = `Error ${error.status}: ${error.statusText}`;
        }
      }

      console.error('HTTP Error:', errorMessage);
      return throwError(() => new Error(errorMessage));
    })
  );
};

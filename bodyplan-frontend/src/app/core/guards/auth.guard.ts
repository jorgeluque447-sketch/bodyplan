import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService } from '../auth/auth.service';

export const authGuard: CanActivateFn = () => {
  const auth = inject(AuthService);
  const router = inject(Router);

  if (auth.estaAutenticado) return true;

  router.navigate(['/login']);
  return false;
};

export function rolGuard(rolesPermitidos: string[]): CanActivateFn {
  return () => {
    const auth = inject(AuthService);
    const router = inject(Router);

    if (!auth.estaAutenticado) {
      router.navigate(['/login']);
      return false;
    }
    if (!rolesPermitidos.includes(auth.perfil!)) {
      router.navigate([auth.rutaSegunPerfil(auth.perfil!)]);
      return false;
    }
    return true;
  };
}
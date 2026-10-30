import { Routes } from '@angular/router';
import { Login } from './features/auth/login/login';
import { AdminLayout } from './layouts/admin-layout/admin-layout';
import { Panel } from './features/admin/panel/panel';
import { Coaches } from './features/admin/coaches/coaches';
import { Clientes } from './features/admin/clientes/clientes';
import { Ejercicios } from './features/admin/ejercicios/ejercicios';
import { Membresias } from './features/admin/membresias/membresias';
import { Reportes } from './features/admin/reportes/reportes';
import { CoachLayout } from './layouts/coach-layout/coach-layout';
import { MisClientes } from './features/coach/mis-clientes/mis-clientes';
import { rolGuard } from './core/guards/auth.guard';
import { Evolucion } from './features/coach/evolucion/evolucion';
import { Rutinas } from './features/coach/rutinas/rutinas';
import { RegistrarMediciones } from './features/coach/registrar-mediciones/registrar-mediciones';
import { Desempeno } from './features/coach/desempeno/desempeno';
import { ClienteLayout } from './layouts/cliente-layout/cliente-layout';
import { Inicio } from './features/cliente/inicio/inicio';
import { RutinaPlan } from './features/cliente/rutina-plan/rutina-plan';
import { Progreso } from './features/cliente/progreso/progreso';
import { Membresia } from './features/cliente/membresia/membresia';

export const routes: Routes = [
  { path: 'login', component: Login },

  {
    path: 'admin',
    component: AdminLayout,
    canActivate: [rolGuard(['ADMINISTRADOR'])],
    children: [
      { path: '', redirectTo: 'panel', pathMatch: 'full' },
      { path: 'panel', component: Panel },
      { path: 'reportes', component: Reportes },
      { path: 'coaches', component: Coaches },
      { path: 'clientes', component: Clientes },
      { path: 'ejercicios', component: Ejercicios },
      { path: 'membresias', component: Membresias }
    ]
  },

  {
    path: 'coach',
    component: CoachLayout,
    canActivate: [rolGuard(['ENTRENADOR'])],
    children: [
      { path: '', redirectTo: 'mis-clientes', pathMatch: 'full' },
      { path: 'mis-clientes', component: MisClientes },
      { path: 'evolucion', component: Evolucion },
      { path: 'rutinas', component: Rutinas },
      { path: 'mediciones', component: RegistrarMediciones },
      { path: 'desempeno', component: Desempeno },
      
    ]
  },
      
  {
    path: 'cliente',
    component: ClienteLayout,
    canActivate: [rolGuard(['CLIENTE'])],
    children: [
      { path: '', redirectTo: 'inicio', pathMatch: 'full' },
      { path: 'inicio', component: Inicio },
      { path: 'rutina', component: RutinaPlan },
      { path: 'progreso', component: Progreso },
      { path: 'membresia', component: Membresia },
    ]
  },
  
  { path: '', redirectTo: 'login', pathMatch: 'full' },
 
];
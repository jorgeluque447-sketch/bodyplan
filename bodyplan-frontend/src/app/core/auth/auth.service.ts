import { Injectable, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Router } from '@angular/router';
import { Observable, tap } from 'rxjs';
import { environment } from '../../../environments/environment';
import { LoginRequest, LoginResponse, RegistroRequest } from '../models/auth.model';

const CLAVE_STORAGE = 'bodyplan_sesion';

@Injectable({ providedIn: 'root' })
export class AuthService {
  // signal: Angular re-renderiza automáticamente lo que dependa de este valor
  sesion = signal<LoginResponse | null>(this.leerStorage());

  constructor(private http: HttpClient, private router: Router) {}

  login(datos: LoginRequest): Observable<LoginResponse> {
    return this.http
      .post<LoginResponse>(`${environment.apiUrl}/auth/login`, datos)
      .pipe(tap((resp) => this.guardarSesion(resp)));
  }

  registro(datos: RegistroRequest): Observable<LoginResponse> {
    return this.http
      .post<LoginResponse>(`${environment.apiUrl}/auth/registro`, datos)
      .pipe(tap((resp) => this.guardarSesion(resp)));
  }

  logout(): void {
    localStorage.removeItem(CLAVE_STORAGE);
    this.sesion.set(null);
    this.router.navigate(['/login']);
  }

  get token(): string | null {
    return this.sesion()?.token ?? null;
  }

  get perfil(): string | null {
    return this.sesion()?.perfil ?? null;
  }

  get estaAutenticado(): boolean {
    return this.sesion() !== null;
  }
    
  get idUsuario(): number | null {
    const token = this.token;
    if (!token) return null;
    const payload = JSON.parse(atob(token.split('.')[1]));
    return Number(payload.sub);
  }

  rutaSegunPerfil(perfil: string): string {
    switch (perfil) {
      case 'ADMINISTRADOR': return '/admin';
      case 'ENTRENADOR': return '/coach';
      case 'CLIENTE': return '/cliente';
      default: return '/login';
    }

  }

  private guardarSesion(resp: LoginResponse): void {
    localStorage.setItem(CLAVE_STORAGE, JSON.stringify(resp));
    this.sesion.set(resp);
  }

  private leerStorage(): LoginResponse | null {
    const texto = localStorage.getItem(CLAVE_STORAGE);
    return texto ? JSON.parse(texto) : null;
  }
}
import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { EjercicioRequest, EjercicioResponse } from '../models/ejercicio.model';
import { PaginaResponse } from '../models/coach.model';

@Injectable({ providedIn: 'root' })
export class EjercicioService {
  private base = `${environment.apiUrl}/ejercicios`;

  constructor(private http: HttpClient) {}

  listar(buscar: string, pagina: number): Observable<PaginaResponse<EjercicioResponse>> {
    const params: Record<string, string> = { pagina: String(pagina) };
    if (buscar) params['buscar'] = buscar;
    return this.http.get<PaginaResponse<EjercicioResponse>>(this.base, { params });
  }

  obtener(id: number): Observable<EjercicioResponse> {
    return this.http.get<EjercicioResponse>(`${this.base}/${id}`);
  }

  crear(datos: EjercicioRequest): Observable<EjercicioResponse> {
    return this.http.post<EjercicioResponse>(this.base, datos);
  }

  actualizar(id: number, datos: EjercicioRequest): Observable<EjercicioResponse> {
    return this.http.put<EjercicioResponse>(`${this.base}/${id}`, datos);
  }

  subirFoto(id: number, archivo: File): Observable<EjercicioResponse> {
    const formData = new FormData();
    formData.append('foto', archivo);
    return this.http.post<EjercicioResponse>(`${this.base}/${id}/foto`, formData);
  }

  eliminar(id: number): Observable<void> {
    return this.http.delete<void>(`${this.base}/${id}`);
  }

  urlCompleta(fotoUrl: string | null): string {
    if (!fotoUrl) return '';
    return `${environment.apiUrl.replace('/api', '')}${fotoUrl}`;
  }
}
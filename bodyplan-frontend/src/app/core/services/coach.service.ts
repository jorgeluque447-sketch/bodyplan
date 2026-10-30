import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import {
  CoachRequest,
  CoachActualizarRequest,
  CoachResponse,
  PaginaResponse
} from '../models/coach.model';

@Injectable({ providedIn: 'root' })
export class CoachService {
  private base = `${environment.apiUrl}/coaches`;

  constructor(private http: HttpClient) {}

    listarTodosActivos(): Observable<PaginaResponse<CoachResponse>> {
    return this.http.get<PaginaResponse<CoachResponse>>(this.base, { params: { pagina: '0' } });
  }
  
  listar(buscar: string, pagina: number): Observable<PaginaResponse<CoachResponse>> {
    const params: Record<string, string> = { pagina: String(pagina) };
    if (buscar) params['buscar'] = buscar;
    return this.http.get<PaginaResponse<CoachResponse>>(this.base, { params });
      
   }

  obtener(id: number): Observable<CoachResponse> {
    return this.http.get<CoachResponse>(`${this.base}/${id}`);
  }

  crear(datos: CoachRequest): Observable<CoachResponse> {
    return this.http.post<CoachResponse>(this.base, datos);
  }

  actualizar(id: number, datos: CoachActualizarRequest): Observable<CoachResponse> {
    return this.http.put<CoachResponse>(`${this.base}/${id}`, datos);
  }

  cambiarEstado(id: number, activo: boolean): Observable<CoachResponse> {
    return this.http.patch<CoachResponse>(`${this.base}/${id}/estado`, { activo });
  }
}
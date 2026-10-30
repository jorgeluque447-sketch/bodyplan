import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import {
  ClienteRequest,
  ClienteActualizarRequest,
  ClienteResponse,
  AsignarCoachRequest,
  PlanPersonalizadoRequest
} from '../models/cliente.model';
import { PaginaResponse } from '../models/coach.model';

@Injectable({ providedIn: 'root' })
export class ClienteService {
  private base = `${environment.apiUrl}/clientes`;

  constructor(private http: HttpClient) {}

  listar(buscar: string, pagina: number): Observable<PaginaResponse<ClienteResponse>> {
    const params: Record<string, string> = { pagina: String(pagina) };
    if (buscar) params['buscar'] = buscar;
    return this.http.get<PaginaResponse<ClienteResponse>>(this.base, { params });
  }

  obtener(id: number): Observable<ClienteResponse> {
    return this.http.get<ClienteResponse>(`${this.base}/${id}`);
  }

  crear(datos: ClienteRequest): Observable<ClienteResponse> {
    return this.http.post<ClienteResponse>(this.base, datos);
  }

  actualizar(id: number, datos: ClienteActualizarRequest): Observable<ClienteResponse> {
    return this.http.put<ClienteResponse>(`${this.base}/${id}`, datos);
  }

  cambiarEstado(id: number, activo: boolean): Observable<ClienteResponse> {
    return this.http.patch<ClienteResponse>(`${this.base}/${id}/estado`, { activo });
  }

  asignarCoach(id: number, idCoach: number): Observable<ClienteResponse> {
    const body: AsignarCoachRequest = { idCoach };
    return this.http.put<ClienteResponse>(`${this.base}/${id}/coach`, body);
  }
  misClientes(): Observable<PaginaResponse<ClienteResponse>> {
    return this.http.get<PaginaResponse<ClienteResponse>>(`${this.base}/mis-clientes`);
  }

  actualizarPlan(id: number, datos: PlanPersonalizadoRequest): Observable<ClienteResponse> {
    return this.http.put<ClienteResponse>(`${this.base}/${id}/plan`, datos);
  }

  miPerfil(id: number): Observable<ClienteResponse> {
    return this.http.get<ClienteResponse>(`${this.base}/${id}/mi-perfil`);
  }
}
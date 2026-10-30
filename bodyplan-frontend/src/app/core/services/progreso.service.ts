import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { MedicionResponse, SesionResponse } from '../models/progreso.model';

export interface MedicionRequest {
  peso: number;
  cintura: number | null;
  pecho: number | null;
  brazo: number | null;
  observaciones: string | null;
}

@Injectable({ providedIn: 'root' })
export class ProgresoService {
  constructor(private http: HttpClient) {}

  misMediciones(idCliente: number): Observable<MedicionResponse[]> {
    return this.http.get<MedicionResponse[]>(`${environment.apiUrl}/clientes/${idCliente}/mediciones`);
  }

  registrarMedicion(idCliente: number, datos: MedicionRequest): Observable<MedicionResponse> {
    return this.http.post<MedicionResponse>(`${environment.apiUrl}/clientes/${idCliente}/mediciones`, datos);
  }

  subirFotoMedicion(idMedicion: number, archivo: File): Observable<MedicionResponse> {
    const formData = new FormData();
    formData.append('foto', archivo);
    return this.http.post<MedicionResponse>(`${environment.apiUrl}/mediciones/${idMedicion}/foto`, formData);
  }

  urlCompleta(fotoUrl: string | null): string {
    if (!fotoUrl) return '';
    return `${environment.apiUrl.replace('/api', '')}${fotoUrl}`;
  }
  registrarSesion(idCliente: number, completada: boolean): Observable<void> {
    return this.http.post<void>(`${environment.apiUrl}/clientes/${idCliente}/sesiones`, { completada });
  }

  misSesiones(idCliente: number): Observable<SesionResponse[]> {
    return this.http.get<SesionResponse[]>(`${environment.apiUrl}/clientes/${idCliente}/sesiones`);
  }
}
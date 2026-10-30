import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { PlanResponse, RegistrarPagoRequest, MembresiaResponse, IngresoMesResponse } from '../models/membresia.model';

@Injectable({ providedIn: 'root' })
export class MembresiaService {
  constructor(private http: HttpClient) {}

  listarPlanes(): Observable<PlanResponse[]> {
    return this.http.get<PlanResponse[]>(`${environment.apiUrl}/planes`);
  }

  registrarPago(idCliente: number, datos: RegistrarPagoRequest): Observable<MembresiaResponse> {
    return this.http.post<MembresiaResponse>(
      `${environment.apiUrl}/clientes/${idCliente}/membresia`,
      datos
    );
  }

  listarDetalle(): Observable<MembresiaResponse[]> {
    return this.http.get<MembresiaResponse[]>(`${environment.apiUrl}/membresias`);
  }
    miMembresia(idCliente: number): Observable<MembresiaResponse> {
    return this.http.get<MembresiaResponse>(`${environment.apiUrl}/clientes/${idCliente}/membresia`);
  }
    ingresosPorMes(): Observable<IngresoMesResponse[]> {
    return this.http.get<IngresoMesResponse[]>(`${environment.apiUrl}/membresias/ingresos-por-mes`);
  } 
}
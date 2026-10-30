import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { RutinaRequest, RutinaResponse, AsignarRutinaRequest, RutinaClienteResponse } from '../models/rutina.model';

@Injectable({ providedIn: 'root' })
export class RutinaService {
  constructor(private http: HttpClient) {}

  misRutinas(): Observable<RutinaResponse[]> {
    return this.http.get<RutinaResponse[]>(`${environment.apiUrl}/rutinas/mias`);
  }

  crear(datos: RutinaRequest): Observable<RutinaResponse> {
    return this.http.post<RutinaResponse>(`${environment.apiUrl}/rutinas`, datos);
  }

  asignarACliente(idCliente: number, idRutina: number): Observable<void> {
    const body: AsignarRutinaRequest = { idRutina };
    return this.http.put<void>(`${environment.apiUrl}/clientes/${idCliente}/rutina`, body);
  }
    rutinaDeCliente(idCliente: number): Observable<RutinaClienteResponse> {
    return this.http.get<RutinaClienteResponse>(`${environment.apiUrl}/clientes/${idCliente}/rutina`);
  }
}
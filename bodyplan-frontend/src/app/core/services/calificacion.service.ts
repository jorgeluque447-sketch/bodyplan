import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';

export interface CalificacionRequest { puntaje: number; comentario: string | null; }

@Injectable({ providedIn: 'root' })
export class CalificacionService {
  constructor(private http: HttpClient) {}

  calificar(idCliente: number, datos: CalificacionRequest): Observable<unknown> {
    return this.http.post(`${environment.apiUrl}/clientes/${idCliente}/calificar-coach`, datos);
  }
}
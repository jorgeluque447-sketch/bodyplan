import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { PanelCoachResponse } from '../models/panel-coach.model';
import { AltaMesResponse } from '../models/reporte.model';

@Injectable({ providedIn: 'root' })
export class PanelCoachService {
  constructor(private http: HttpClient) {}

  miPanel(): Observable<PanelCoachResponse> {
    return this.http.get<PanelCoachResponse>(`${environment.apiUrl}/coaches/mi-panel`);
  }

   clientesAtendidosPorMes(): Observable<AltaMesResponse[]> {
    return this.http.get<AltaMesResponse[]>(`${environment.apiUrl}/coaches/clientes-atendidos-por-mes`);
  }
}
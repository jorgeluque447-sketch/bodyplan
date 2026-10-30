import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { PanelAdminResponse, ReporteCoachResponse } from '../models/reporte.model';

@Injectable({ providedIn: 'root' })
export class ReporteService {
  constructor(private http: HttpClient) {}

  reporteCoaches(): Observable<ReporteCoachResponse[]> {
    return this.http.get<ReporteCoachResponse[]>(`${environment.apiUrl}/reportes/coaches`);
  }
    panelAdmin(): Observable<PanelAdminResponse> {
    return this.http.get<PanelAdminResponse>(`${environment.apiUrl}/reportes/panel-admin`);
  }
}
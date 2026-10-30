import { Component, OnInit, signal } from '@angular/core';
import { AuthService } from '../../../core/auth/auth.service';
import { ReporteService } from '../../../core/services/reporte.service';
import { ReporteCoachResponse } from '../../../core/models/reporte.model';

@Component({
  selector: 'app-desempeno',
  standalone: true,
  imports: [],
  templateUrl: './desempeno.html',
  styleUrl: './desempeno.scss'
})
export class Desempeno implements OnInit {
  miReporte = signal<ReporteCoachResponse | null>(null);
  cargando = signal(true);
  noHayDatos = signal(false);

  constructor(private auth: AuthService, private reporteService: ReporteService) {}

  ngOnInit(): void {
    this.reporteService.reporteCoaches().subscribe({
      next: (lista) => {
        const miId = this.auth.idUsuario;
        const encontrado = lista.find((r) => r.idCoach === miId);
        if (encontrado) {
          this.miReporte.set(encontrado);
        } else {
          this.noHayDatos.set(true);
        }
        this.cargando.set(false);
      },
      error: () => {
        this.cargando.set(false);
        this.noHayDatos.set(true);
      }
    });
  }

  claseDe(puntaje: number): string {
    if (puntaje >= 80) return 'ok';
    if (puntaje >= 65) return 'warn';
    return 'bad';
  }

  textoResumen(puntaje: number): string {
    if (puntaje >= 80) return 'Muy buen mes';
    if (puntaje >= 65) return 'Puedes mejorar';
    return 'Necesita atención';
  }
}
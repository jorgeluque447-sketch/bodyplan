import { Component, OnInit, signal } from '@angular/core';
import { ReporteService } from '../../../core/services/reporte.service';
import { ReporteCoachResponse } from '../../../core/models/reporte.model';
import { DecimalPipe } from '@angular/common';

@Component({
  selector: 'app-reportes',
  standalone: true,
  imports: [DecimalPipe],
  templateUrl: './reportes.html',
  styleUrl: './reportes.scss'
})
export class Reportes implements OnInit {
  coaches = signal<ReporteCoachResponse[]>([]);
  cargando = signal(false);

  constructor(private reporteService: ReporteService) {}

  ngOnInit(): void {
    this.cargando.set(true);
    this.reporteService.reporteCoaches().subscribe({
      next: (resp) => {
        this.coaches.set(resp);
        this.cargando.set(false);
      },
      error: () => this.cargando.set(false)
    });
  }

  claseDe(puntaje: number): string {
    if (puntaje >= 80) return 'g';
    if (puntaje >= 65) return 'y';
    return 'r';
  }

  maxPuntaje(): number {
    const valores = this.coaches().map((c) => c.puntaje);
    return valores.length ? Math.max(...valores) : 1;
  }
}
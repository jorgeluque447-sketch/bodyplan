import { Component, EventEmitter, OnInit, Output, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RutinaService } from '../../../../core/services/rutina.service';
import { EjercicioService } from '../../../../core/services/ejercicio.service';
import { EjercicioResponse } from '../../../../core/models/ejercicio.model';
import { EjercicioEnRutinaRequest } from '../../../../core/models/rutina.model';

interface FilaEjercicio {
  idEjercicio: number | null;
  series: number | null;
  repeticiones: string;
  descansoSegundos: number;
}

@Component({
  selector: 'app-nueva-rutina',
  standalone: true,
  imports: [FormsModule],
  templateUrl: './nueva-rutina.html',
  styleUrl: './nueva-rutina.scss'
})
export class NuevaRutina implements OnInit {
  @Output() cerrado = new EventEmitter<boolean>();

  nombre = '';
  filas: FilaEjercicio[] = [this.filaVacia()];

  ejerciciosDisponibles = signal<EjercicioResponse[]>([]);
  guardando = signal(false);
  error = signal<string | null>(null);

  constructor(private rutinaService: RutinaService, private ejercicioService: EjercicioService) {}

  ngOnInit(): void {
    this.ejercicioService.listar('', 0).subscribe((resp) => {
      this.ejerciciosDisponibles.set(resp.contenido);
    });
  }

  private filaVacia(): FilaEjercicio {
    return { idEjercicio: null, series: null, repeticiones: '', descansoSegundos: 60 };
  }

  agregarFila(): void {
    this.filas.push(this.filaVacia());
  }

  quitarFila(indice: number): void {
    this.filas.splice(indice, 1);
    if (this.filas.length === 0) this.filas.push(this.filaVacia());
  }

  get esValido(): boolean {
    if (!this.nombre.trim()) return false;
    return this.filas.every((f) => f.idEjercicio !== null && f.series && f.repeticiones.trim());
  }

  guardar(): void {
    if (!this.esValido) return;
    this.error.set(null);
    this.guardando.set(true);

    const ejercicios: EjercicioEnRutinaRequest[] = this.filas.map((f) => ({
      idEjercicio: f.idEjercicio!,
      series: f.series!,
      repeticiones: f.repeticiones.trim(),
      descansoSegundos: f.descansoSegundos
    }));

    this.rutinaService.crear({ nombre: this.nombre.trim(), ejercicios }).subscribe({
      next: () => {
        this.guardando.set(false);
        this.cerrado.emit(true);
      },
      error: (err) => {
        this.guardando.set(false);
        this.error.set(err.error?.mensaje ?? 'No se pudo crear la rutina');
      }
    });
  }

  cancelar(): void {
    this.cerrado.emit(false);
  }
}
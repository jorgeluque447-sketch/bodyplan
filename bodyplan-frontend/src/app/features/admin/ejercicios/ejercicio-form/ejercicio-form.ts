import { Component, EventEmitter, Input, Output, OnChanges, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { EjercicioService } from '../../../../core/services/ejercicio.service';
import { EjercicioResponse } from '../../../../core/models/ejercicio.model';
import { MensajeError } from '../../../../core/models/comunes.model';

@Component({
  selector: 'app-ejercicio-form',
  standalone: true,
  imports: [FormsModule],
  templateUrl: './ejercicio-form.html',
  styleUrl: './ejercicio-form.scss'
})
export class EjercicioForm implements OnChanges {
  @Input() ejercicio: EjercicioResponse | null = null;
  @Output() cerrado = new EventEmitter<boolean>();

  nombre = '';
  grupoMuscular = '';
  descripcion = '';
  comoHacerlo = '';

  archivoSeleccionado: File | null = null;
  previsualizacion = signal<string | null>(null);

  guardando = signal(false);
  subiendoFoto = signal(false);
  error = signal<string | null>(null);
  erroresCampo = signal<Record<string, string>>({});

  constructor(public ejercicioService: EjercicioService) {}

  ngOnChanges(): void {
    if (this.ejercicio) {
      this.nombre = this.ejercicio.nombre;
      this.grupoMuscular = this.ejercicio.grupoMuscular;
      this.descripcion = this.ejercicio.descripcion;
      this.comoHacerlo = this.ejercicio.comoHacerlo;
    }
  }

  get modoEdicion(): boolean {
    return this.ejercicio !== null;
  }

  onArchivoElegido(evento: Event): void {
    const input = evento.target as HTMLInputElement;
    const archivo = input.files?.[0] ?? null;
    this.archivoSeleccionado = archivo;

    if (archivo) {
      const lector = new FileReader();
      lector.onload = () => this.previsualizacion.set(lector.result as string);
      lector.readAsDataURL(archivo);
    } else {
      this.previsualizacion.set(null);
    }
  }

  guardar(): void {
    this.error.set(null);
    this.erroresCampo.set({});
    this.guardando.set(true);

    const datos = {
      nombre: this.nombre,
      grupoMuscular: this.grupoMuscular,
      descripcion: this.descripcion,
      comoHacerlo: this.comoHacerlo
    };

    const peticion = this.modoEdicion
      ? this.ejercicioService.actualizar(this.ejercicio!.id, datos)
      : this.ejercicioService.crear(datos);

    peticion.subscribe({
      next: (resp) => this.despuesDeGuardar(resp.id),
      error: (err) => this.manejarError(err)
    });
  }

  private despuesDeGuardar(id: number): void {
    if (!this.archivoSeleccionado) {
      this.guardando.set(false);
      this.cerrado.emit(true);
      return;
    }

    this.subiendoFoto.set(true);
    this.ejercicioService.subirFoto(id, this.archivoSeleccionado).subscribe({
      next: () => {
        this.guardando.set(false);
        this.subiendoFoto.set(false);
        this.cerrado.emit(true);
      },
      error: (err) => this.manejarError(err)
    });
  }

  private manejarError(err: any): void {
    this.guardando.set(false);
    this.subiendoFoto.set(false);
    const cuerpo: MensajeError = err.error ?? {};
    this.error.set(cuerpo.mensaje ?? 'No se pudo guardar');
    this.erroresCampo.set(cuerpo.campos ?? {});
  }

  cancelar(): void {
    this.cerrado.emit(false);
  }
}
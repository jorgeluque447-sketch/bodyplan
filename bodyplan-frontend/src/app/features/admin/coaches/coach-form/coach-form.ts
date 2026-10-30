import { Component, EventEmitter, Input, Output, OnChanges, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { CoachService } from '../../../../core/services/coach.service';
import { CoachResponse } from '../../../../core/models/coach.model';
import { MensajeError } from '../../../../core/models/comunes.model';

@Component({
  selector: 'app-coach-form',
  standalone: true,
  imports: [FormsModule],
  templateUrl: './coach-form.html',
  styleUrl: './coach-form.scss'
})
export class CoachForm implements OnChanges {
  @Input() coach: CoachResponse | null = null; // null = modo crear, con valor = modo editar
  @Output() cerrado = new EventEmitter<boolean>(); // emite true si hubo que refrescar la lista

  nombre = '';
  apePaterno = '';
  apeMaterno = '';
  dni = '';
  telefono = '';
  correo = '';
  password = '';
  sueldo: number | null = null;
  especialidad = '';
  horario = '';

  guardando = signal(false);
  error = signal<string | null>(null);
  erroresCampo = signal<Record<string, string>>({});

  constructor(private coachService: CoachService) {}

  ngOnChanges(): void {
    if (this.coach) {
      this.nombre = this.coach.nombre;
      this.apePaterno = this.coach.apePaterno;
      this.apeMaterno = this.coach.apeMaterno;
      this.dni = this.coach.dni;
      this.telefono = this.coach.telefono;
      this.correo = this.coach.correo;
      this.sueldo = this.coach.sueldo;
      this.especialidad = this.coach.especialidad;
      this.horario = this.coach.horario;
    }
  }

  get modoEdicion(): boolean {
    return this.coach !== null;
  }

  guardar(): void {
    this.error.set(null);
    this.erroresCampo.set({});
    this.guardando.set(true);

    const datosBase = {
      nombre: this.nombre,
      apePaterno: this.apePaterno,
      apeMaterno: this.apeMaterno,
      dni: this.dni,
      telefono: this.telefono,
      correo: this.correo,
      sueldo: this.sueldo!,
      especialidad: this.especialidad,
      horario: this.horario
    };

    const peticion = this.modoEdicion
      ? this.coachService.actualizar(this.coach!.id, datosBase)
      : this.coachService.crear({ ...datosBase, password: this.password });

    peticion.subscribe({
      next: () => {
        this.guardando.set(false);
        this.cerrado.emit(true);
      },
      error: (err) => {
        this.guardando.set(false);
        const cuerpo: MensajeError = err.error ?? {};
        this.error.set(cuerpo.mensaje ?? 'No se pudo guardar');
        this.erroresCampo.set(cuerpo.campos ?? {});
      }
    });
  }

  cancelar(): void {
    this.cerrado.emit(false);
  }
}
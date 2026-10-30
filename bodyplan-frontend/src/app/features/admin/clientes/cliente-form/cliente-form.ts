import { Component, EventEmitter, Input, Output, OnChanges, OnInit, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ClienteService } from '../../../../core/services/cliente.service';
import { CoachService } from '../../../../core/services/coach.service';
import { ClienteResponse } from '../../../../core/models/cliente.model';
import { CoachResponse } from '../../../../core/models/coach.model';
import { MensajeError } from '../../../../core/models/comunes.model';

@Component({
  selector: 'app-cliente-form',
  standalone: true,
  imports: [FormsModule],
  templateUrl: './cliente-form.html',
  styleUrl: './cliente-form.scss'
})
export class ClienteForm implements OnInit, OnChanges {
  @Input() cliente: ClienteResponse | null = null;
  @Output() cerrado = new EventEmitter<boolean>();

  nombre = '';
  apePaterno = '';
  apeMaterno = '';
  dni = '';
  telefono = '';
  correo = '';
  password = '';
  objetivo = '';
  idCoach: number | null = null;

  coachesDisponibles = signal<CoachResponse[]>([]);
  guardando = signal(false);
  error = signal<string | null>(null);
  erroresCampo = signal<Record<string, string>>({});

  constructor(private clienteService: ClienteService, private coachService: CoachService) {}

  ngOnInit(): void {
    this.coachService.listarTodosActivos().subscribe((resp) => {
      this.coachesDisponibles.set(resp.contenido.filter((c) => c.activo));
    });
  }

  ngOnChanges(): void {
    if (this.cliente) {
      this.nombre = this.cliente.nombre;
      this.apePaterno = this.cliente.apePaterno;
      this.apeMaterno = this.cliente.apeMaterno;
      this.dni = this.cliente.dni;
      this.telefono = this.cliente.telefono;
      this.correo = this.cliente.correo;
      this.objetivo = this.cliente.objetivo ?? '';
      this.idCoach = this.cliente.idCoach;
    }
  }

  get modoEdicion(): boolean {
    return this.cliente !== null;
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
      objetivo: this.objetivo || null
    };

    const peticion = this.modoEdicion
      ? this.clienteService.actualizar(this.cliente!.id, datosBase)
      : this.clienteService.crear({
          ...datosBase,
          password: this.password,
          idCoach: this.idCoach
        });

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
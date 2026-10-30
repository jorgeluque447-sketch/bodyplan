import { Component, EventEmitter, Input, Output, OnInit, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ClienteService } from '../../../../core/services/cliente.service';
import { CoachService } from '../../../../core/services/coach.service';
import { ClienteResponse } from '../../../../core/models/cliente.model';
import { CoachResponse } from '../../../../core/models/coach.model';

@Component({
  selector: 'app-asignar-coach',
  standalone: true,
  imports: [FormsModule],
  templateUrl: './asignar-coach.html',
  styleUrl: './asignar-coach.scss'
})
export class AsignarCoach implements OnInit {
  @Input({ required: true }) cliente!: ClienteResponse;
  @Output() cerrado = new EventEmitter<boolean>();

  coachesDisponibles = signal<CoachResponse[]>([]);
  idCoachSeleccionado: number | null = null;
  motivo = '';
  guardando = signal(false);
  error = signal<string | null>(null);

  constructor(private clienteService: ClienteService, private coachService: CoachService) {}

  ngOnInit(): void {
    this.idCoachSeleccionado = this.cliente.idCoach;
    this.coachService.listarTodosActivos().subscribe((resp) => {
      this.coachesDisponibles.set(resp.contenido.filter((c) => c.activo));
    });
  }

  guardar(): void {
    if (!this.idCoachSeleccionado) return;
    this.error.set(null);
    this.guardando.set(true);

    this.clienteService.asignarCoach(this.cliente.id, this.idCoachSeleccionado).subscribe({
      next: () => {
        this.guardando.set(false);
        this.cerrado.emit(true);
      },
      error: (err) => {
        this.guardando.set(false);
        this.error.set(err.error?.mensaje ?? 'No se pudo reasignar');
      }
    });
  }

  cancelar(): void {
    this.cerrado.emit(false);
  }
}
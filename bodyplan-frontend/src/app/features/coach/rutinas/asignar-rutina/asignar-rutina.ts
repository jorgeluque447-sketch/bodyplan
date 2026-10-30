import { Component, EventEmitter, Input, Output, OnInit, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RutinaService } from '../../../../core/services/rutina.service';
import { ClienteService } from '../../../../core/services/cliente.service';
import { RutinaResponse } from '../../../../core/models/rutina.model';
import { ClienteResponse } from '../../../../core/models/cliente.model';

@Component({
  selector: 'app-asignar-rutina',
  standalone: true,
  imports: [FormsModule],
  templateUrl: './asignar-rutina.html',
  styleUrl: './asignar-rutina.scss'
})
export class AsignarRutina implements OnInit {
  @Input({ required: true }) rutina!: RutinaResponse;
  @Output() cerrado = new EventEmitter<boolean>();

  clientes = signal<ClienteResponse[]>([]);
  idClienteSeleccionado: number | null = null;
  guardando = signal(false);
  error = signal<string | null>(null);

  constructor(private rutinaService: RutinaService, private clienteService: ClienteService) {}

  ngOnInit(): void {
    this.clienteService.misClientes().subscribe((resp) => this.clientes.set(resp.contenido));
  }

  guardar(): void {
    if (!this.idClienteSeleccionado) return;
    this.error.set(null);
    this.guardando.set(true);

    this.rutinaService.asignarACliente(this.idClienteSeleccionado, this.rutina.id).subscribe({
      next: () => {
        this.guardando.set(false);
        this.cerrado.emit(true);
      },
      error: (err) => {
        this.guardando.set(false);
        this.error.set(err.error?.mensaje ?? 'No se pudo asignar');
      }
    });
  }

  cancelar(): void {
    this.cerrado.emit(false);
  }
}
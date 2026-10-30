import { Component, EventEmitter, Input, Output, OnInit, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { MembresiaService } from '../../../../core/services/membresia.service';
import { ClienteService } from '../../../../core/services/cliente.service';
import { PlanResponse } from '../../../../core/models/membresia.model';
import { ClienteResponse } from '../../../../core/models/cliente.model';

@Component({
  selector: 'app-registrar-pago',
  standalone: true,
  imports: [FormsModule],
  templateUrl: './registrar-pago.html',
  styleUrl: './registrar-pago.scss'
})
export class RegistrarPago implements OnInit {
  @Output() cerrado = new EventEmitter<boolean>();

  clientes = signal<ClienteResponse[]>([]);
  planes = signal<PlanResponse[]>([]);

  idCliente: number | null = null;
  idPlan: number | null = null;
  medioPago: 'EFECTIVO' | 'TARJETA' | 'TRANSFERENCIA' | 'MERCADO_PAGO' = 'EFECTIVO';

  guardando = signal(false);
  error = signal<string | null>(null);

  constructor(private membresiaService: MembresiaService, private clienteService: ClienteService) {}

  ngOnInit(): void {
    this.clienteService.listar('', 0).subscribe((resp) => this.clientes.set(resp.contenido));
    this.membresiaService.listarPlanes().subscribe((planes) => this.planes.set(planes));
  }

  guardar(): void {
    if (!this.idCliente || !this.idPlan) return;
    this.error.set(null);
    this.guardando.set(true);

    this.membresiaService.registrarPago(this.idCliente, {
      idPlan: this.idPlan,
      medioPago: this.medioPago
    }).subscribe({
      next: () => {
        this.guardando.set(false);
        this.cerrado.emit(true);
      },
      error: (err) => {
        this.guardando.set(false);
        this.error.set(err.error?.mensaje ?? 'No se pudo registrar el pago');
      }
    });
  }

  cancelar(): void {
    this.cerrado.emit(false);
  }
}
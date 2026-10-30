import { Component, OnInit, signal, computed } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ClienteService } from '../../../core/services/cliente.service';
import { ProgresoService } from '../../../core/services/progreso.service';
import { ClienteResponse } from '../../../core/models/cliente.model';
import { MedicionResponse } from '../../../core/models/progreso.model';

@Component({
  selector: 'app-evolucion',
  standalone: true,
  imports: [FormsModule],
  templateUrl: './evolucion.html',
  styleUrl: './evolucion.scss'
})
export class Evolucion implements OnInit {
  clientes = signal<ClienteResponse[]>([]);
  idClienteSeleccionado: number | null = null;
  mediciones = signal<MedicionResponse[]>([]);
  cargandoClientes = signal(true);
  cargandoMediciones = signal(false);

  clienteActual = computed(() =>
    this.clientes().find((c) => c.id === this.idClienteSeleccionado) ?? null
  );

  ultimaMedicion = computed(() => this.mediciones()[0] ?? null);
  primeraMedicion = computed(() => {
    const lista = this.mediciones();
    return lista.length ? lista[lista.length - 1] : null;
  });

  constructor(public progresoService: ProgresoService, private clienteService: ClienteService) {}

  ngOnInit(): void {
    this.clienteService.misClientes().subscribe({
      next: (resp) => {
        this.clientes.set(resp.contenido);
        this.cargandoClientes.set(false);
        if (resp.contenido.length > 0) {
          this.idClienteSeleccionado = resp.contenido[0].id;
          this.cargarMediciones();
        }
      },
      error: () => this.cargandoClientes.set(false)
    });
  }

  onCambioCliente(): void {
    this.cargarMediciones();
  }

  cargarMediciones(): void {
    if (!this.idClienteSeleccionado) return;
    this.cargandoMediciones.set(true);
    this.progresoService.misMediciones(this.idClienteSeleccionado).subscribe({
      next: (lista) => {
        this.mediciones.set(lista);
        this.cargandoMediciones.set(false);
      },
      error: () => this.cargandoMediciones.set(false)
    });
  }
}
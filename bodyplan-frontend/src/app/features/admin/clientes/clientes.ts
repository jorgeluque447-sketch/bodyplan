import { Component, OnInit, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ClienteForm } from './cliente-form/cliente-form';
import { AsignarCoach } from './asignar-coach/asignar-coach';
import { ClienteService } from '../../../core/services/cliente.service';
import { ClienteResponse } from '../../../core/models/cliente.model';

@Component({
  selector: 'app-clientes',
  standalone: true,
  imports: [FormsModule, ClienteForm, AsignarCoach],
  templateUrl: './clientes.html',
  styleUrl: './clientes.scss'
})
export class Clientes implements OnInit {
  clientes = signal<ClienteResponse[]>([]);
  cargando = signal(false);
  buscar = '';
  pagina = 0;
  totalPaginas = signal(1);

  modalFormAbierto = signal(false);
  modalAsignarAbierto = signal(false);
  clienteEditando: ClienteResponse | null = null;
  clienteParaAsignar: ClienteResponse | null = null;

  constructor(private clienteService: ClienteService) {}

  ngOnInit(): void {
    this.cargar();
  }

  cargar(): void {
    this.cargando.set(true);
    this.clienteService.listar(this.buscar, this.pagina).subscribe({
      next: (resp) => {
        this.clientes.set(resp.contenido);
        this.totalPaginas.set(resp.totalPaginas);
        this.cargando.set(false);
      },
      error: () => this.cargando.set(false)
    });
  }

  buscarAhora(): void {
    this.pagina = 0;
    this.cargar();
  }

  abrirCrear(): void {
    this.clienteEditando = null;
    this.modalFormAbierto.set(true);
  }

  abrirEditar(cliente: ClienteResponse): void {
    this.clienteEditando = cliente;
    this.modalFormAbierto.set(true);
  }

  onFormCerrado(huboCambios: boolean): void {
    this.modalFormAbierto.set(false);
    if (huboCambios) this.cargar();
  }

  abrirAsignar(cliente: ClienteResponse): void {
    this.clienteParaAsignar = cliente;
    this.modalAsignarAbierto.set(true);
  }

  onAsignarCerrado(huboCambios: boolean): void {
    this.modalAsignarAbierto.set(false);
    if (huboCambios) this.cargar();
  }

  alternarEstado(cliente: ClienteResponse): void {
    this.clienteService.cambiarEstado(cliente.id, !cliente.activo).subscribe(() => this.cargar());
  }

  inicialesDe(cliente: ClienteResponse): string {
    return (cliente.nombre[0] + cliente.apePaterno[0]).toUpperCase();
  }
}
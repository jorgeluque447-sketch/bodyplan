import { Component, OnInit, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ClienteService } from '../../../core/services/cliente.service';
import { ProgresoService } from '../../../core/services/progreso.service';
import { ClienteResponse } from '../../../core/models/cliente.model';
import { MedicionResponse } from '../../../core/models/progreso.model';

@Component({
  selector: 'app-registrar-mediciones',
  standalone: true,
  imports: [FormsModule],
  templateUrl: './registrar-mediciones.html',
  styleUrl: './registrar-mediciones.scss'
})
export class RegistrarMediciones implements OnInit {
  clientes = signal<ClienteResponse[]>([]);
  cargandoClientes = signal(true);

  idCliente: number | null = null;
  peso: number | null = null;
  cintura: number | null = null;
  pecho: number | null = null;
  brazo: number | null = null;
  observaciones = '';

  archivoSeleccionado: File | null = null;
  previsualizacion = signal<string | null>(null);

  guardando = signal(false);
  subiendoFoto = signal(false);
  mensajeExito = signal<string | null>(null);
  error = signal<string | null>(null);

  ultimasMediciones = signal<Array<{ clienteNombre: string; m: MedicionResponse }>>([]);

  constructor(private clienteService: ClienteService, private progresoService: ProgresoService) {}

  ngOnInit(): void {
    this.clienteService.misClientes().subscribe({
      next: (resp) => {
        this.clientes.set(resp.contenido);
        this.cargandoClientes.set(false);
        this.cargarUltimasMediciones(resp.contenido);
      },
      error: () => this.cargandoClientes.set(false)
    });
  }

  private cargarUltimasMediciones(clientes: ClienteResponse[]): void {
    clientes.forEach((c) => {
      this.progresoService.misMediciones(c.id).subscribe((lista) => {
        if (lista.length > 0) {
          this.ultimasMediciones.update((arr) => [...arr, { clienteNombre: `${c.nombre} ${c.apePaterno}`, m: lista[0] }]);
        }
      });
    });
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
    if (!this.idCliente || !this.peso) return;
    this.error.set(null);
    this.mensajeExito.set(null);
    this.guardando.set(true);

    this.progresoService.registrarMedicion(this.idCliente, {
      peso: this.peso,
      cintura: this.cintura,
      pecho: this.pecho,
      brazo: this.brazo,
      observaciones: this.observaciones || null
    }).subscribe({
      next: (resp) => this.despuesDeGuardar(resp.id),
      error: (err) => {
        this.guardando.set(false);
        this.error.set(err.error?.mensaje ?? 'No se pudo guardar');
      }
    });
  }

  private despuesDeGuardar(idMedicion: number): void {
    if (!this.archivoSeleccionado) {
      this.terminarGuardado();
      return;
    }

    this.subiendoFoto.set(true);
    this.progresoService.subirFotoMedicion(idMedicion, this.archivoSeleccionado).subscribe({
      next: () => this.terminarGuardado(),
      error: (err) => {
        this.guardando.set(false);
        this.subiendoFoto.set(false);
        this.error.set(err.error?.mensaje ?? 'Se guardó la medición, pero no se pudo subir la foto');
      }
    });
  }

  private terminarGuardado(): void {
    this.guardando.set(false);
    this.subiendoFoto.set(false);
    this.mensajeExito.set('Medición guardada correctamente');

    this.peso = null;
    this.cintura = null;
    this.pecho = null;
    this.brazo = null;
    this.observaciones = '';
    this.archivoSeleccionado = null;
    this.previsualizacion.set(null);
  }
}
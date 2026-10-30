import { Component, OnInit, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { AuthService } from '../../../core/auth/auth.service';
import { RutinaService } from '../../../core/services/rutina.service';
import { ProgresoService } from '../../../core/services/progreso.service';
import { ClienteService } from '../../../core/services/cliente.service';
import { RutinaClienteResponse } from '../../../core/models/rutina.model';
import { ClienteResponse } from '../../../core/models/cliente.model';

interface FilaEjercicio {
  nombre: string;
  series: number;
  repeticiones: string;
  descansoSegundos: number;
  hecho: boolean;
}

@Component({
  selector: 'app-rutina-plan',
  standalone: true,
  imports: [FormsModule],
  templateUrl: './rutina-plan.html',
  styleUrl: './rutina-plan.scss'
})
export class RutinaPlan implements OnInit {
  rutina = signal<RutinaClienteResponse | null>(null);
  filas = signal<FilaEjercicio[]>([]);
  perfil = signal<ClienteResponse | null>(null);

  cargando = signal(true);
  sinRutina = signal(false);
  registrando = signal(false);
  mensaje = signal<string | null>(null);

  constructor(
    private auth: AuthService,
    private rutinaService: RutinaService,
    private progresoService: ProgresoService,
    private clienteService: ClienteService
  ) {}

  ngOnInit(): void {
    const id = this.auth.idUsuario;
    if (!id) return;

    this.rutinaService.rutinaDeCliente(id).subscribe({
      next: (resp) => {
        this.rutina.set(resp);
        this.filas.set(resp.ejercicios.map((e) => ({
          nombre: e.nombre, series: e.series, repeticiones: e.repeticiones,
          descansoSegundos: e.descansoSegundos, hecho: false
        })));
        this.cargando.set(false);
      },
      error: () => {
        this.sinRutina.set(true);
        this.cargando.set(false);
      }
    });

    this.clienteService.miPerfil(id).subscribe((p) => this.perfil.set(p));
  }

  guardarSesion(): void {
    const id = this.auth.idUsuario;
    if (!id) return;

    const todasHechas = this.filas().every((f) => f.hecho);

    this.registrando.set(true);
    this.progresoService.registrarSesion(id, todasHechas).subscribe({
      next: () => { this.registrando.set(false); this.mensaje.set('¡Sesión de hoy guardada!'); },
      error: () => { this.registrando.set(false); this.mensaje.set('No se pudo guardar, intenta de nuevo.'); }
    });
  }
}
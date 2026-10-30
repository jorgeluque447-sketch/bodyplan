import { Component, OnInit, computed, signal } from '@angular/core';
import { AuthService } from '../../../core/auth/auth.service';
import { RutinaService } from '../../../core/services/rutina.service';
import { ProgresoService } from '../../../core/services/progreso.service';
import { ClienteService } from '../../../core/services/cliente.service';
import { CalificacionService } from '../../../core/services/calificacion.service';
import { RutinaClienteResponse } from '../../../core/models/rutina.model';
import { MedicionResponse, SesionResponse } from '../../../core/models/progreso.model';
import { ClienteResponse } from '../../../core/models/cliente.model';

@Component({
  selector: 'app-inicio',
  standalone: true,
  imports: [],
  templateUrl: './inicio.html',
  styleUrl: './inicio.scss'
})
export class Inicio implements OnInit {
  rutina = signal<RutinaClienteResponse | null>(null);
  sinRutina = signal(false);
  perfil = signal<ClienteResponse | null>(null);
  mediciones = signal<MedicionResponse[]>([]);
  sesionesEstaSemana = signal(0);
  racha = signal(0);

  cargando = signal(true);
  registrandoSesion = signal(false);
  mensajeSesion = signal<string | null>(null);

  puntajeEstrellas = signal(0);
  enviandoCalificacion = signal(false);
  calificacionEnviada = signal(false);

  pesoActual = computed(() => this.mediciones()[0]?.peso ?? null);

  constructor(
    public auth: AuthService,
    private rutinaService: RutinaService,
    private progresoService: ProgresoService,
    private clienteService: ClienteService,
    private calificacionService: CalificacionService
  ) {}

  ngOnInit(): void {
    const id = this.auth.idUsuario;
    if (!id) return;

    this.rutinaService.rutinaDeCliente(id).subscribe({
      next: (resp) => this.rutina.set(resp),
      error: () => this.sinRutina.set(true)
    });

    this.clienteService.miPerfil(id).subscribe((p) => this.perfil.set(p));
    this.progresoService.misMediciones(id).subscribe((lista) => this.mediciones.set(lista));

    this.progresoService.misSesiones(id).subscribe({
      next: (sesiones) => {
        this.calcularRacha(sesiones);
        this.calcularSemana(sesiones);
        this.cargando.set(false);
      },
      error: () => this.cargando.set(false)
    });
  }

  private calcularSemana(sesiones: SesionResponse[]): void {
    const hoy = new Date();
    const inicioSemana = new Date(hoy);
    inicioSemana.setDate(hoy.getDate() - hoy.getDay());
    inicioSemana.setHours(0, 0, 0, 0);
    this.sesionesEstaSemana.set(sesiones.filter((s) => s.completada && new Date(s.fecha) >= inicioSemana).length);
  }

  private calcularRacha(sesiones: SesionResponse[]): void {
    const fechas = Array.from(new Set(sesiones.filter((s) => s.completada).map((s) => s.fecha))).sort().reverse();
    let racha = 0;
    let cursor = new Date();
    cursor.setHours(0, 0, 0, 0);

    for (const f of fechas) {
      const fecha = new Date(f + 'T00:00:00');
      const diff = Math.round((cursor.getTime() - fecha.getTime()) / 86400000);
      if (diff === 0 || diff === 1) { racha++; cursor = fecha; } else { break; }
    }
    this.racha.set(racha);
  }

  empezarEntrenamiento(): void {
    const id = this.auth.idUsuario;
    if (!id) return;
    this.registrandoSesion.set(true);
    this.progresoService.registrarSesion(id, true).subscribe({
      next: () => { this.registrandoSesion.set(false); this.mensajeSesion.set('¡Sesión registrada! Buen entrenamiento.'); },
      error: () => { this.registrandoSesion.set(false); this.mensajeSesion.set('No se pudo registrar la sesión.'); }
    });
  }

  elegirEstrella(n: number): void { this.puntajeEstrellas.set(n); }

  enviarCalificacion(): void {
    const id = this.auth.idUsuario;
    if (!id || this.puntajeEstrellas() === 0) return;
    this.enviandoCalificacion.set(true);
    this.calificacionService.calificar(id, { puntaje: this.puntajeEstrellas(), comentario: null }).subscribe({
      next: () => { this.enviandoCalificacion.set(false); this.calificacionEnviada.set(true); },
      error: () => { this.enviandoCalificacion.set(false); this.calificacionEnviada.set(true); }
    });
  }

  porcentajeMetaPeso(): number {
    const p = this.perfil();
    const actual = this.pesoActual();
    if (!p?.metaPesoKg || !actual) return 0;
    const inicial = this.mediciones()[this.mediciones().length - 1]?.peso ?? actual;
    if (inicial === p.metaPesoKg) return 100;
    return Math.max(0, Math.min(100, Math.round(((inicial - actual) / (inicial - p.metaPesoKg)) * 100)));
  }
}
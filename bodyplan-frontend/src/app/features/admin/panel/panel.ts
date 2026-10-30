import { Component, OnInit, computed, signal } from '@angular/core';
import { AuthService } from '../../../core/auth/auth.service';
import { ClienteService } from '../../../core/services/cliente.service';
import { CoachService } from '../../../core/services/coach.service';
import { MembresiaService } from '../../../core/services/membresia.service';
import { ReporteService } from '../../../core/services/reporte.service';
import { PanelAdminResponse } from '../../../core/models/reporte.model';
import { ClienteResponse } from '../../../core/models/cliente.model';

interface SegmentoPastel {
  nombre: string;
  cantidad: number;
  color: string;
  dasharray: string;
  dashoffset: string;
}

const PALETA = ['#1673e6', '#0d3a6e', '#e5484d', '#f0a400', '#12a36b', '#8b5cf6'];

@Component({
  selector: 'app-panel',
  standalone: true,
  imports: [],
  templateUrl: './panel.html',
  styleUrl: './panel.scss'
})
export class Panel implements OnInit {
  clientesActivos = signal<number | null>(null);
  coachesActivos = signal<number | null>(null);
  porVencer = signal<number | null>(null);

  panel = signal<PanelAdminResponse | null>(null);
  clientes = signal<ClienteResponse[]>([]);
  cargando = signal(true);

  maxAltas = computed(() => {
    const lista = this.panel()?.altasPorMes ?? [];
    return Math.max(1, ...lista.map((a) => a.cantidad));
  });

  pastelClientesPorCoach = computed<SegmentoPastel[]>(() => {
    const porCoach = new Map<string, number>();
    this.clientes().forEach((c) => {
      const nombre = c.coachNombre ?? 'Sin asignar';
      porCoach.set(nombre, (porCoach.get(nombre) ?? 0) + 1);
    });

    const total = this.clientes().length || 1;
    let acumulado = 0;
    return Array.from(porCoach.entries()).map(([nombre, cantidad], i) => {
      const porcentaje = (cantidad / total) * 100;
      const inicio = acumulado;
      acumulado += porcentaje;
      return {
        nombre,
        cantidad,
        color: PALETA[i % PALETA.length],
        dasharray: `${porcentaje} ${100 - porcentaje}`,
        dashoffset: `${25 - inicio}`
      };
    });
  });

  constructor(
    public auth: AuthService,
    private clienteService: ClienteService,
    private coachService: CoachService,
    private membresiaService: MembresiaService,
    private reporteService: ReporteService
  ) {}

  ngOnInit(): void {
    this.clienteService.listar('', 0).subscribe((resp) => {
      this.clientes.set(resp.contenido);
      this.clientesActivos.set(resp.contenido.filter((c) => c.activo).length);
    });

    this.coachService.listar('', 0).subscribe((resp) => {
      this.coachesActivos.set(resp.contenido.filter((c) => c.activo).length);
    });

    this.membresiaService.listarDetalle().subscribe((detalle) => {
      this.porVencer.set(detalle.filter((m) => m.estado === 'POR_VENCER').length);
    });

    this.reporteService.panelAdmin().subscribe({
      next: (resp) => {
        this.panel.set(resp);
        this.cargando.set(false);
      },
      error: () => this.cargando.set(false)
    });
  }

  formatoRelativo(fechaIso: string): string {
    const fecha = new Date(fechaIso);
    const hoy = new Date();
    const diffMs = hoy.getTime() - fecha.getTime();
    const diffDias = Math.floor(diffMs / (1000 * 60 * 60 * 24));

    const hora = fecha.toLocaleTimeString('es-PE', { hour: '2-digit', minute: '2-digit' });

    if (diffDias === 0 && fecha.getDate() === hoy.getDate()) return `Hoy ${hora}`;
    if (diffDias <= 1) return 'Ayer';
    return `Hace ${diffDias} días`;
  }
}
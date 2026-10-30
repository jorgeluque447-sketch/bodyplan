import { Component, OnInit, computed, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { PanelCoachService } from '../../../core/services/panel-coach.service';
import { ClienteService } from '../../../core/services/cliente.service';
import { RutinaService } from '../../../core/services/rutina.service';
import { PanelCoachResponse } from '../../../core/models/panel-coach.model';
import { ClienteResponse, PlanPersonalizadoRequest } from '../../../core/models/cliente.model';
import { RutinaResponse } from '../../../core/models/rutina.model';
import { AltaMesResponse } from '../../../core/models/reporte.model';

interface SegmentoPastel { nombre: string; cantidad: number; color: string; dasharray: string; dashoffset: string; }
const PALETA = ['#ffd400', '#f06400', '#ffffff', '#777777', '#5be3a0', '#8b5cf6'];

@Component({
  selector: 'app-mis-clientes',
  standalone: true,
  imports: [FormsModule],
  templateUrl: './mis-clientes.html',
  styleUrl: './mis-clientes.scss'
})
export class MisClientes implements OnInit {
  panel = signal<PanelCoachResponse | null>(null);
  misClientesLista = signal<ClienteResponse[]>([]);
  misRutinasLista = signal<RutinaResponse[]>([]);
  atendidosPorMes = signal<AltaMesResponse[]>([]);
  cargando = signal(true);

  idClientePlan: number | null = null;
  idRutinaPlan: number | null = null;
  horarioTexto = '';
  nutricionTexto = '';
  metaPesoKg: number | null = null;
  metaCinturaCm: number | null = null;
  guardandoPlan = signal(false);
  mensajePlan = signal<string | null>(null);

  maxAtendidos = computed(() => Math.max(1, ...this.atendidosPorMes().map((a) => a.cantidad)));

  pastelPorObjetivo = computed<SegmentoPastel[]>(() => {
    const porObjetivo = new Map<string, number>();
    this.misClientesLista().forEach((c) => {
      const nombre = c.objetivo ?? 'Sin definir';
      porObjetivo.set(nombre, (porObjetivo.get(nombre) ?? 0) + 1);
    });
    const total = this.misClientesLista().length || 1;
    let acumulado = 0;
    return Array.from(porObjetivo.entries()).map(([nombre, cantidad], i) => {
      const porcentaje = (cantidad / total) * 100;
      const inicio = acumulado;
      acumulado += porcentaje;
      return { nombre, cantidad, color: PALETA[i % PALETA.length],
        dasharray: `${porcentaje} ${100 - porcentaje}`, dashoffset: `${25 - inicio}` };
    });
  });

  constructor(
    private panelCoachService: PanelCoachService,
    private clienteService: ClienteService,
    private rutinaService: RutinaService
  ) {}

  ngOnInit(): void {
    this.panelCoachService.miPanel().subscribe({
      next: (resp) => { this.panel.set(resp); this.cargando.set(false); },
      error: () => this.cargando.set(false)
    });
    this.clienteService.misClientes().subscribe((resp) => this.misClientesLista.set(resp.contenido));
    this.rutinaService.misRutinas().subscribe((lista) => this.misRutinasLista.set(lista));
    this.panelCoachService.clientesAtendidosPorMes().subscribe((lista) => this.atendidosPorMes.set(lista));
  }

  claseEstado(estado: string): string {
    switch (estado) {
      case 'Al día': return 'ok';
      case 'Atención': return 'warn';
      default: return 'bad';
    }
  }

  guardarPlan(): void {
    if (!this.idClientePlan) return;
    this.mensajePlan.set(null);
    this.guardandoPlan.set(true);

    const datos: PlanPersonalizadoRequest = {
      horarioTexto: this.horarioTexto || null,
      nutricionTexto: this.nutricionTexto || null,
      metaPesoKg: this.metaPesoKg,
      metaCinturaCm: this.metaCinturaCm
    };

    this.clienteService.actualizarPlan(this.idClientePlan, datos).subscribe({
      next: () => {
        if (this.idRutinaPlan) {
          this.rutinaService.asignarACliente(this.idClientePlan!, this.idRutinaPlan).subscribe({
            next: () => this.terminarPlan(),
            error: () => this.terminarPlan()
          });
        } else {
          this.terminarPlan();
        }
      },
      error: () => {
        this.guardandoPlan.set(false);
        this.mensajePlan.set('No se pudo guardar el plan');
      }
    });
  }

  private terminarPlan(): void {
    this.guardandoPlan.set(false);
    this.mensajePlan.set('Plan guardado correctamente');
  }
}
import { Component, OnInit, computed, signal } from '@angular/core';
import { RegistrarPago } from './registrar-pago/registrar-pago';
import { MembresiaService } from '../../../core/services/membresia.service';
import { PlanResponse, MembresiaResponse, IngresoMesResponse } from '../../../core/models/membresia.model';

@Component({
  selector: 'app-membresias',
  standalone: true,
  imports: [RegistrarPago],
  templateUrl: './membresias.html',
  styleUrl: './membresias.scss'
})
export class Membresias implements OnInit {
  planes = signal<PlanResponse[]>([]);
  detalle = signal<MembresiaResponse[]>([]);
  cargando = signal(false);
  modalAbierto = signal(false);

  membresiasPorPlan = computed(() => {
    const planes = this.planes();
    const detalle = this.detalle();
    const colores = ['#1673e6', '#f0a400', '#12a36b', '#0d3a6e'];
    const conteos = planes.map((plan) => ({
      nombre: plan.nombre,
      cantidad: detalle.filter((m) => m.estado === 'ACTIVA' && m.plan?.trim().toLowerCase() === plan.nombre.trim().toLowerCase()).length
    }));
    const total = Math.max(1, conteos.reduce((suma, plan) => suma + plan.cantidad, 0));
    let acumulado = 0;

    return conteos.map((plan, indice) => {
      const porcentaje = (plan.cantidad / total) * 100;
      const segmento = {
        ...plan,
        color: colores[indice % colores.length],
        dasharray: `${porcentaje} ${100 - porcentaje}`,
        dashoffset: 25 - acumulado
      };
      acumulado += porcentaje;
      return segmento;
    });
  });

  constructor(private membresiaService: MembresiaService) {}

  ngOnInit(): void {
    this.cargar();
  }

  cargar(): void {
    this.cargando.set(true);
    this.membresiaService.listarPlanes().subscribe((planes) => this.planes.set(planes));
    this.membresiaService.ingresosPorMes().subscribe((lista) => this.ingresos.set(lista));
    this.membresiaService.listarDetalle().subscribe({
      next: (detalle) => {
        this.detalle.set(detalle);
        this.cargando.set(false);
      },
      error: () => this.cargando.set(false)
    });
  }
    ingresos = signal<IngresoMesResponse[]>([]);
  maxIngreso = computed(() => Math.max(1, ...this.ingresos().map((i) => i.monto)));

  formatoIngreso(monto: number): string {
    return monto >= 1000 ? `${(monto / 1000).toFixed(1)}k` : `${monto}`;
  }

  abrirRegistrarPago(): void {
    this.modalAbierto.set(true);
  }

  onModalCerrado(huboCambios: boolean): void {
    this.modalAbierto.set(false);
    if (huboCambios) this.cargar();
  }

  claseEstado(estado: string): string {
    switch (estado) {
      case 'ACTIVA': return 'ok';
      case 'POR_VENCER': return 'warn';
      case 'VENCIDA': return 'bad';
      default: return 'neutro';
    }
  }

  textoEstado(estado: string): string {
    switch (estado) {
      case 'ACTIVA': return 'Activa';
      case 'POR_VENCER': return 'Por vencer';
      case 'VENCIDA': return 'Vencida';
      default: return 'Sin membresía';
    }
  }
}

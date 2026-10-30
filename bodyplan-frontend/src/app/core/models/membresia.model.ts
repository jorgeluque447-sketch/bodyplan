export interface PlanResponse {
  id: number;
  nombre: string;
  precio: number;
  diasDuracion: number;
  descuentoPorcentaje: number;
  beneficio: string | null;
  estado: boolean;
}

export interface RegistrarPagoRequest {
  idPlan: number;
  medioPago: 'EFECTIVO' | 'TARJETA' | 'TRANSFERENCIA' | 'MERCADO_PAGO';
}

export interface MembresiaResponse {
  idUsuario: number;
  clienteNombre: string;
  plan: string | null;
  fechaInicio: string | null;
  fechaFin: string | null;
  precioPagado: number | null;
  descuentoPorcentaje: number | null;
  beneficio: string | null;
  medioPago: string | null;
  estado: 'ACTIVA' | 'POR_VENCER' | 'VENCIDA' | 'SIN_MEMBRESIA';
  diasRestantes: number;
}
export interface IngresoMesResponse {
  mes: string;
  monto: number;
}
export interface ReporteCoachResponse {
  idCoach: number;
  nombre: string;
  clientes: number;
  conProgreso: number;
  porcentajeCumplimiento: number;
  calificacionPromedio: number | null;
  inactivos: number;
  puntaje: number;
}
export interface AltaMesResponse {
  mes: string;
  cantidad: number;
}

export interface EventoActividadResponse {
  descripcion: string;
  fecha: string;
}

export interface AtencionRequeridaResponse {
  sinEntrenar14Dias: number;
  porVencer: number;
  coachesBajoPuntaje: number;
  rutinasPorRenovar: number;
}

export interface PanelAdminResponse {
  altasPorMes: AltaMesResponse[];
  ingresosMes: number;
  actividadReciente: EventoActividadResponse[];
  atencionRequerida: AtencionRequeridaResponse;
}
export interface ClienteFilaPanelResponse {
  id: number;
  nombre: string;
  rutina: string;
  ultimaSesion: string;
  cumplimientoPorcentaje: number;
  estado: string;
}

export interface PanelCoachResponse {
  clientes: number;
  entrenaronHoy: number;
  rutinasPorRenovar: number;
  sinRegistrar: number;
  filas: ClienteFilaPanelResponse[];
}
export interface MedicionResponse {
  id: number;
  fecha: string;
  peso: number;
  cintura: number | null;
  pecho: number | null;
  brazo: number | null;
  observaciones: string | null;
  fotoUrl: string | null;
  cambioRespectoAnterior: number | null;
}

export interface SesionResponse {
  id: number;
  rutina: string;
  fecha: string;
  completada: boolean;
}
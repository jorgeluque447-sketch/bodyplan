export interface ClienteRequest {
  nombre: string;
  apePaterno: string;
  apeMaterno: string;
  dni: string;
  telefono: string;
  correo: string;
  password: string;
  objetivo: string | null;
  idCoach: number | null;
}

export interface ClienteActualizarRequest {
  nombre: string;
  apePaterno: string;
  apeMaterno: string;
  dni: string;
  telefono: string;
  correo: string;
  objetivo: string | null;
}

export interface ClienteResponse {
  id: number;
  nombre: string;
  apePaterno: string;
  apeMaterno: string;
  dni: string;
  telefono: string;
  correo: string;
  activo: boolean;
  objetivo: string | null;
  idCoach: number | null;
  coachNombre: string | null;
  horarioTexto: string | null;
  nutricionTexto: string | null;
  metaPesoKg: number | null;
  metaCinturaCm: number | null;
}

export interface AsignarCoachRequest {
  idCoach: number;
}

export interface PlanPersonalizadoRequest {
  horarioTexto: string | null;
  nutricionTexto: string | null;
}

export interface PlanPersonalizadoRequest {
  horarioTexto: string | null;
  nutricionTexto: string | null;
  metaPesoKg: number | null;
  metaCinturaCm: number | null;
}
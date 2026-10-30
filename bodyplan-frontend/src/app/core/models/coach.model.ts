export interface CoachRequest {
  nombre: string;
  apePaterno: string;
  apeMaterno: string;
  dni: string;
  telefono: string;
  correo: string;
  password: string;
  sueldo: number;
  especialidad: string;
  horario: string;
}

export interface CoachActualizarRequest {
  nombre: string;
  apePaterno: string;
  apeMaterno: string;
  dni: string;
  telefono: string;
  correo: string;
  sueldo: number;
  especialidad: string;
  horario: string;
}

export interface CoachResponse {
  id: number;
  nombre: string;
  apePaterno: string;
  apeMaterno: string;
  dni: string;
  telefono: string;
  correo: string;
  activo: boolean;
  sueldo: number;
  especialidad: string;
  horario: string;
}

export interface PaginaResponse<T> {
  contenido: T[];
  pagina: number;
  totalPaginas: number;
  total: number;
}
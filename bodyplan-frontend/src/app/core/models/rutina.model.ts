export interface EjercicioEnRutinaRequest {
  idEjercicio: number;
  series: number;
  repeticiones: string;
  descansoSegundos: number | null;
}

export interface EjercicioEnRutinaResponse {
  idEjercicio: number;
  nombre: string;
  grupoMuscular: string;
  fotoUrl: string | null;
  orden: number;
  series: number;
  repeticiones: string;
  descansoSegundos: number;
}

export interface RutinaRequest {
  nombre: string;
  ejercicios: EjercicioEnRutinaRequest[];
}

export interface RutinaResponse {
  id: number;
  nombre: string;
  idCoach: number;
  estado: boolean;
  ejercicios: EjercicioEnRutinaResponse[];
  clientesAsignados: number;
}

export interface AsignarRutinaRequest {
  idRutina: number;
}
export interface RutinaClienteResponse {
  idRutina: number;
  nombre: string;
  fechaAsignacion: string;
  ejercicios: EjercicioEnRutinaResponse[];
}

export interface RutinaClienteResponse {
  idRutina: number;
  nombre: string;
  fechaAsignacion: string;
  ejercicios: EjercicioEnRutinaResponse[];
}
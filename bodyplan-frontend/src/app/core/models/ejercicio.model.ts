export interface EjercicioRequest {
  nombre: string;
  grupoMuscular: string;
  descripcion: string;
  comoHacerlo: string;
}

export interface EjercicioResponse {
  id: number;
  nombre: string;
  grupoMuscular: string;
  descripcion: string;
  comoHacerlo: string;
  fotoUrl: string | null;
  estado: boolean;
}
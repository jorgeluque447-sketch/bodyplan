
export interface LoginRequest {
  correo: string;
  password: string;
}

export interface LoginResponse {
  token: string;
  perfil: 'ADMINISTRADOR' | 'ENTRENADOR' | 'CLIENTE';
  nombre: string;
  expiraEnSegundos: number;
}

export interface RegistroRequest {
  nombre: string;
  apePaterno: string;
  apeMaterno: string;
  dni: string;
  telefono: string;
  correo: string;
  password: string;
}
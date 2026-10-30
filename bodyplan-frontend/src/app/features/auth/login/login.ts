import { Component, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { AuthService } from '../../../core/auth/auth.service';
import { RouterLink } from '@angular/router';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [FormsModule, RouterLink],
  templateUrl: './login.html',
  styleUrl: './login.scss'
})
export class Login {
  correo = '';
  password = '';

  cargando = signal(false);
  error = signal<string | null>(null);
  verPassword = signal(false);

  constructor(private auth: AuthService, private router: Router) {}

  enviar()  : void {
    this.error.set(null);
    this.cargando.set(true);
      
   

    this.auth.login({ correo: this.correo, password: this.password }).subscribe({
      next: (resp) => {
        this.cargando.set(false);
        this.router.navigate([this.auth.rutaSegunPerfil(resp.perfil)]);
      },
      error: (err) => {
        this.cargando.set(false);
        this.error.set(err.error?.mensaje ?? 'No se pudo iniciar sesión');
      }
   
    });
  }
  alternarVerPassword(): void {
    this.verPassword.update((v) => !v);
  }
}
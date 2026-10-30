import { Component, OnInit, signal } from '@angular/core';
import { AuthService } from '../../../core/auth/auth.service';
import { MembresiaService } from '../../../core/services/membresia.service';
import { MembresiaResponse } from '../../../core/models/membresia.model';

@Component({
  selector: 'app-membresia',
  standalone: true,
  imports: [],
  templateUrl: './membresia.html',
  styleUrl: './membresia.scss'
})
export class Membresia implements OnInit {
  mi = signal<MembresiaResponse | null>(null);
  cargando = signal(true);

  constructor(private auth: AuthService, private membresiaService: MembresiaService) {}

  ngOnInit(): void {
    const id = this.auth.idUsuario;
    if (!id) return;

    this.membresiaService.miMembresia(id).subscribe({
      next: (resp) => {
        this.mi.set(resp);
        this.cargando.set(false);
      },
      error: () => this.cargando.set(false)
    });
  }

  claseDe(estado: string): string {
    switch (estado) {
      case 'ACTIVA': return 'ok';
      case 'POR_VENCER': return 'warn';
      case 'VENCIDA': return 'bad';
      default: return 'neutro';
    }
  }

  textoDe(estado: string): string {
    switch (estado) {
      case 'ACTIVA': return 'Activa';
      case 'POR_VENCER': return 'Por vencer';
      case 'VENCIDA': return 'Vencida';
      default: return 'Sin membresía';
    }
  }
}
import { Component, OnInit, computed, signal } from '@angular/core';
import { AuthService } from '../../../core/auth/auth.service';
import { ProgresoService } from '../../../core/services/progreso.service';
import { MedicionResponse } from '../../../core/models/progreso.model';

@Component({
  selector: 'app-progreso',
  standalone: true,
  imports: [],
  templateUrl: './progreso.html',
  styleUrl: './progreso.scss'
})
export class Progreso implements OnInit {
  mediciones = signal<MedicionResponse[]>([]);
  cargando = signal(true);

  primeraMedicion = computed(() => {
    const lista = this.mediciones();
    return lista.length ? lista[lista.length - 1] : null;
  });

  ultimaMedicion = computed(() => this.mediciones()[0] ?? null);

  constructor(public progresoService: ProgresoService, private auth: AuthService) {}

  ngOnInit(): void {
    const id = this.auth.idUsuario;
    if (!id) return;

    this.progresoService.misMediciones(id).subscribe({
      next: (lista) => {
        this.mediciones.set(lista);
        this.cargando.set(false);
      },
      error: () => this.cargando.set(false)
    });
  }
}
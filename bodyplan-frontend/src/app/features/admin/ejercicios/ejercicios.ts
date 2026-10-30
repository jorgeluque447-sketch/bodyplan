import { Component, OnInit, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { EjercicioForm } from './ejercicio-form/ejercicio-form';
import { EjercicioService } from '../../../core/services/ejercicio.service';
import { EjercicioResponse } from '../../../core/models/ejercicio.model';

@Component({
  selector: 'app-ejercicios',
  standalone: true,
  imports: [FormsModule, EjercicioForm],
  templateUrl: './ejercicios.html',
  styleUrl: './ejercicios.scss'
})
export class Ejercicios implements OnInit {
  ejercicios = signal<EjercicioResponse[]>([]);
  cargando = signal(false);
  buscar = '';
  pagina = 0;

  modalAbierto = signal(false);
  ejercicioEditando: EjercicioResponse | null = null;

  constructor(public ejercicioService: EjercicioService) {}

  ngOnInit(): void {
    this.cargar();
  }

  cargar(): void {
    this.cargando.set(true);
    this.ejercicioService.listar(this.buscar, this.pagina).subscribe({
      next: (resp) => {
        this.ejercicios.set(resp.contenido);
        this.cargando.set(false);
      },
      error: () => this.cargando.set(false)
    });
  }

  buscarAhora(): void {
    this.pagina = 0;
    this.cargar();
  }

  abrirCrear(): void {
    this.ejercicioEditando = null;
    this.modalAbierto.set(true);
  }

  abrirEditar(ejercicio: EjercicioResponse): void {
    this.ejercicioEditando = ejercicio;
    this.modalAbierto.set(true);
  }

  onModalCerrado(huboCambios: boolean): void {
    this.modalAbierto.set(false);
    if (huboCambios) this.cargar();
  }

  eliminar(ejercicio: EjercicioResponse): void {
    if (!confirm(`¿Eliminar "${ejercicio.nombre}"? Esta acción no se puede deshacer.`)) return;
    this.ejercicioService.eliminar(ejercicio.id).subscribe(() => this.cargar());
  }
}
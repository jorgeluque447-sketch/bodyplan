import { Component, OnInit, computed, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { CoachForm } from './coach-form/coach-form';
import { CoachService } from '../../../core/services/coach.service';
import { CoachResponse } from '../../../core/models/coach.model';

@Component({
  selector: 'app-coaches',
  standalone: true,
  imports: [FormsModule, CoachForm],
  templateUrl: './coaches.html',
  styleUrl: './coaches.scss'
})
export class Coaches implements OnInit {
  coaches = signal<CoachResponse[]>([]);
  especialidadFiltro = signal('');
  especialidades = computed(() => [...new Set(this.coaches().map((coach) => coach.especialidad).filter(Boolean))].sort());
  coachesFiltrados = computed(() => {
    const filtro = this.especialidadFiltro().trim().toLowerCase();
    return filtro
      ? this.coaches().filter((coach) => coach.especialidad.toLowerCase() === filtro)
      : this.coaches();
  });
  cargando = signal(false);
  buscar = '';
  pagina = 0;
  totalPaginas = signal(1);

  modalAbierto = signal(false);
  coachEditando: CoachResponse | null = null;

  constructor(private coachService: CoachService) {}

  ngOnInit(): void {
    this.cargar();
  }

  cargar(): void {
    this.cargando.set(true);
    this.coachService.listar(this.buscar, this.pagina).subscribe({
      next: (resp) => {
        this.coaches.set(resp.contenido);
        this.totalPaginas.set(resp.totalPaginas);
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
    this.coachEditando = null;
    this.modalAbierto.set(true);
  }

  abrirEditar(coach: CoachResponse): void {
    this.coachEditando = coach;
    this.modalAbierto.set(true);
  }

  onModalCerrado(huboCambios: boolean): void {
    this.modalAbierto.set(false);
    if (huboCambios) this.cargar();
  }

  alternarEstado(coach: CoachResponse): void {
    this.coachService.cambiarEstado(coach.id, !coach.activo).subscribe(() => this.cargar());
  }

  inicialesDe(coach: CoachResponse): string {
    return (coach.nombre[0] + coach.apePaterno[0]).toUpperCase();
  }
}

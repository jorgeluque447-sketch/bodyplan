import { Component, OnInit, computed, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { AsignarRutina } from './asignar-rutina/asignar-rutina';
import { RutinaService } from '../../../core/services/rutina.service';
import { EjercicioService } from '../../../core/services/ejercicio.service';
import { RutinaResponse } from '../../../core/models/rutina.model';
import { EjercicioResponse } from '../../../core/models/ejercicio.model';

interface ItemConstructor {
  ejercicio: EjercicioResponse;
  series: number;
  repeticiones: string;
  descansoSegundos: number;
}

@Component({
  selector: 'app-rutinas',
  standalone: true,
  imports: [FormsModule, AsignarRutina],
  templateUrl: './rutinas.html',
  styleUrl: './rutinas.scss'
})
export class Rutinas implements OnInit {
  misRutinasLista = signal<RutinaResponse[]>([]);
  cargandoRutinas = signal(true);

  ejercicios = signal<EjercicioResponse[]>([]);
  cargandoEjercicios = signal(true);
  buscar = '';

  construccion = signal<ItemConstructor[]>([]);
  nombreNuevaRutina = '';
  guardando = signal(false);
  error = signal<string | null>(null);

  modalAsignarAbierto = signal(false);
  rutinaParaAsignar: RutinaResponse | null = null;

  idsEnConstruccion = computed(() => new Set(this.construccion().map((i) => i.ejercicio.id)));

  constructor(public ejercicioService: EjercicioService, private rutinaService: RutinaService) {}

  ngOnInit(): void {
    this.cargarRutinas();
    this.cargarEjercicios();
  }

  cargarRutinas(): void {
    this.cargandoRutinas.set(true);
    this.rutinaService.misRutinas().subscribe({
      next: (lista) => { this.misRutinasLista.set(lista); this.cargandoRutinas.set(false); },
      error: () => this.cargandoRutinas.set(false)
    });
  }

  cargarEjercicios(): void {
    this.cargandoEjercicios.set(true);
    this.ejercicioService.listar(this.buscar, 0).subscribe({
      next: (resp) => { this.ejercicios.set(resp.contenido); this.cargandoEjercicios.set(false); },
      error: () => this.cargandoEjercicios.set(false)
    });
  }

  buscarAhora(): void { this.cargarEjercicios(); }

  agregarAConstruccion(ej: EjercicioResponse): void {
    if (this.idsEnConstruccion().has(ej.id)) return;
    this.construccion.update((lista) => [...lista, { ejercicio: ej, series: 3, repeticiones: '10', descansoSegundos: 60 }]);
  }

  quitarDeConstruccion(idEjercicio: number): void {
    this.construccion.update((lista) => lista.filter((i) => i.ejercicio.id !== idEjercicio));
  }

  get puedeGuardar(): boolean {
    return this.nombreNuevaRutina.trim().length > 0 && this.construccion().length > 0;
  }

  guardarRutina(): void {
    if (!this.puedeGuardar) return;
    this.error.set(null);
    this.guardando.set(true);

    this.rutinaService.crear({
      nombre: this.nombreNuevaRutina.trim(),
      ejercicios: this.construccion().map((i) => ({
        idEjercicio: i.ejercicio.id, series: i.series, repeticiones: i.repeticiones, descansoSegundos: i.descansoSegundos
      }))
    }).subscribe({
      next: () => {
        this.guardando.set(false);
        this.nombreNuevaRutina = '';
        this.construccion.set([]);
        this.cargarRutinas();
      },
      error: (err) => {
        this.guardando.set(false);
        this.error.set(err.error?.mensaje ?? 'No se pudo crear la rutina');
      }
    });
  }

  abrirAsignar(rutina: RutinaResponse): void {
    this.rutinaParaAsignar = rutina;
    this.modalAsignarAbierto.set(true);
  }

  onAsignarCerrado(): void { this.modalAsignarAbierto.set(false); }
}
import { Component, OnInit, OnDestroy } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { AuthService } from '../../core/auth/auth.service';

@Component({
  selector: 'app-admin-layout',
  standalone: true,
  imports: [RouterLink, RouterLinkActive, RouterOutlet],
  templateUrl: './admin-layout.html',
  styleUrl: './admin-layout.scss'
})
export class AdminLayout implements OnInit, OnDestroy {
  constructor(public auth: AuthService) {}

  ngOnInit(): void {
    document.documentElement.setAttribute('data-tema', 'admin');
  }

  ngOnDestroy(): void {
    document.documentElement.removeAttribute('data-tema');
  }

  cerrarSesion(): void {
    this.auth.logout();
  }

  get iniciales(): string {
    const nombre = this.auth.sesion()?.nombre ?? '';
    const partes = nombre.trim().split(' ');
    return ((partes[0]?.[0] ?? '') + (partes[1]?.[0] ?? '')).toUpperCase();
  }
}
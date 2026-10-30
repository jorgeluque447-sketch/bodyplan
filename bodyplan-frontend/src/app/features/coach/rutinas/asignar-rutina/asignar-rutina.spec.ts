import { ComponentFixture, TestBed } from '@angular/core/testing';

import { AsignarRutina } from './asignar-rutina';

describe('AsignarRutina', () => {
  let component: AsignarRutina;
  let fixture: ComponentFixture<AsignarRutina>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [AsignarRutina],
    }).compileComponents();

    fixture = TestBed.createComponent(AsignarRutina);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});

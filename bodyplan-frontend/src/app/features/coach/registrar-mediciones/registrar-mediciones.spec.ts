import { ComponentFixture, TestBed } from '@angular/core/testing';

import { RegistrarMediciones } from './registrar-mediciones';

describe('RegistrarMediciones', () => {
  let component: RegistrarMediciones;
  let fixture: ComponentFixture<RegistrarMediciones>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [RegistrarMediciones],
    }).compileComponents();

    fixture = TestBed.createComponent(RegistrarMediciones);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});

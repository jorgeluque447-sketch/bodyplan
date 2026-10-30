import { ComponentFixture, TestBed } from '@angular/core/testing';

import { Desempeno } from './desempeno';

describe('Desempeno', () => {
  let component: Desempeno;
  let fixture: ComponentFixture<Desempeno>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [Desempeno],
    }).compileComponents();

    fixture = TestBed.createComponent(Desempeno);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});

import { ComponentFixture, TestBed } from '@angular/core/testing';

import { AsignarCoach } from './asignar-coach';

describe('AsignarCoach', () => {
  let component: AsignarCoach;
  let fixture: ComponentFixture<AsignarCoach>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [AsignarCoach],
    }).compileComponents();

    fixture = TestBed.createComponent(AsignarCoach);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});

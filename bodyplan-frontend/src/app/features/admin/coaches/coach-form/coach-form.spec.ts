import { ComponentFixture, TestBed } from '@angular/core/testing';

import { CoachForm } from './coach-form';

describe('CoachForm', () => {
  let component: CoachForm;
  let fixture: ComponentFixture<CoachForm>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [CoachForm],
    }).compileComponents();

    fixture = TestBed.createComponent(CoachForm);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});

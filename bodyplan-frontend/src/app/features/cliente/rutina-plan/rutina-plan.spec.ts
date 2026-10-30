import { ComponentFixture, TestBed } from '@angular/core/testing';

import { RutinaPlan } from './rutina-plan';

describe('RutinaPlan', () => {
  let component: RutinaPlan;
  let fixture: ComponentFixture<RutinaPlan>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [RutinaPlan],
    }).compileComponents();

    fixture = TestBed.createComponent(RutinaPlan);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});

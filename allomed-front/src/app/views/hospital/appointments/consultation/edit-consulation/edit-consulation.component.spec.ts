import { ComponentFixture, TestBed } from '@angular/core/testing';

import { EditConsulationComponent } from './edit-consulation.component';

describe('EditConsulationComponent', () => {
  let component: EditConsulationComponent;
  let fixture: ComponentFixture<EditConsulationComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [EditConsulationComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(EditConsulationComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});

import { ComponentFixture, TestBed } from '@angular/core/testing';

import { EditInfraComponent } from './edit-infra.component';

describe('EditInfraComponent', () => {
  let component: EditInfraComponent;
  let fixture: ComponentFixture<EditInfraComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [EditInfraComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(EditInfraComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});

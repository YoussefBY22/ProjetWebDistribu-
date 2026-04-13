import { ComponentFixture, TestBed } from '@angular/core/testing';

import { CreateInfraComponent } from './create-infra.component';

describe('CreateInfraComponent', () => {
  let component: CreateInfraComponent;
  let fixture: ComponentFixture<CreateInfraComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [CreateInfraComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(CreateInfraComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});

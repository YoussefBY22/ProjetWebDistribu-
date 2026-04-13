import { ComponentFixture, TestBed } from '@angular/core/testing';

import { InfraListComponent } from './infra-list.component';

describe('InfraListComponent', () => {
  let component: InfraListComponent;
  let fixture: ComponentFixture<InfraListComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [InfraListComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(InfraListComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});

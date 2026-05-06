import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ClientsPageComponent } from './clients-page.component';
import { ClientService } from '../../core/services/client.service';
import { Client } from '../../core/models/models';
import { of, throwError } from 'rxjs';
import { expect, jest, describe, it, beforeEach } from '@jest/globals';

describe('ClientsPageComponent', () => {
  let component: ClientsPageComponent;
  let fixture: ComponentFixture<ClientsPageComponent>;
  let mockSvc: jest.Mocked<ClientService>;

  const sample: Client[] = [
    { id: 1, name: 'Jose Lema', gender: 'M', age: 35, identification: '0102',
      address: 'Otavalo', phone: '098', clientId: 'joselema', password: '1234', status: true },
    { id: 2, name: 'Marianela Montalvo', gender: 'F', age: 30, identification: '0203',
      address: 'Amazonas', phone: '097', clientId: 'marianela', password: '5678', status: true }
  ];

  beforeEach(async () => {
    mockSvc = {
      list: jest.fn().mockReturnValue(of(sample)),
      get: jest.fn(),
      create: jest.fn().mockReturnValue(of(sample[0])),
      update: jest.fn().mockReturnValue(of(sample[0])),
      delete: jest.fn().mockReturnValue(of(void 0))
    } as unknown as jest.Mocked<ClientService>;

    await TestBed.configureTestingModule({
      imports: [ClientsPageComponent],
      providers: [{ provide: ClientService, useValue: mockSvc }]
    })
    .compileComponents();
    
    fixture = TestBed.createComponent(ClientsPageComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create and load clients in ngOnInit', () => {
    expect(component).toBeTruthy();
    expect(mockSvc.list).toHaveBeenCalled();
    expect(component.clients().length).toBe(2);
  });

  it('filters() whould filter by name / clientId / identification', () => {
    component.filter = 'marianela';
    expect(component.filters()).toHaveLength(1);
    component.filter = '0102';
    expect(component.filters()[0].clientId).toBe('joselema');
    component.filter = '';
    expect(component.filters()).toHaveLength(2);
  });

  it('new() init form wihtout values', () => {
    component.new();
    expect(component.form()).not.toBeNull();
    expect(component.form()!.status).toBe(true);
    expect(component.form()!.id).toBeUndefined();
  });

  it('edit() should populate the form with client data', () => {
    component.edit(sample[0]);
    expect(component.form()!.clientId).toBe('joselema');
  });

  it('cancel() should reset the form', () => {
    component.edit(sample[0]);
    component.cancel();
    expect(component.form()).toBeNull();
  });

  it('save() should call create when there is no ID', () => {
    component.new();
    component.form()!.clientId = 'nuevo';
    component.save();
    expect(mockSvc.create).toHaveBeenCalled();
    expect(mockSvc.update).not.toHaveBeenCalled();
  });

  it('save() should call update when an ID is present', () => {
    component.edit(sample[0]);
    component.save();
    expect(mockSvc.update).toHaveBeenCalledWith('joselema', expect.any(Object));
  });

  it('delete() should call the service when the user confirms', () => {
    jest.spyOn(window, 'confirm').mockReturnValue(true);
    component.delete(sample[0]);
    expect(mockSvc.delete).toHaveBeenCalledWith('joselema');
  });

  it('delete() should not call the service if the user cancels', () => {
    jest.spyOn(window, 'confirm').mockReturnValue(false);
    component.delete(sample[0]);
    expect(mockSvc.delete).not.toHaveBeenCalled();
  });

  it('should display an error message if listing fails', () => {
    mockSvc.list.mockReturnValueOnce(throwError(() => ({ displayMessage: 'fallo carga' })));
    component.load();
    expect(component.error()).toBe('fallo carga');
  });

  it('should render the table with the loaded customers', () => {
    const filas = fixture.nativeElement.querySelectorAll('tbody tr');
    expect(filas.length).toBe(2);
    expect(fixture.nativeElement.textContent).toContain('Jose Lema');
    expect(fixture.nativeElement.textContent).toContain('Marianela Montalvo');
  });
});



import { ComponentFixture, TestBed } from '@angular/core/testing';
import { TransactionsPageComponent } from './transactions-page.component';
import { TransactionService } from '../../core/services/transaction.service';
import { Transaction } from '../../core/models/models';
import { of, throwError } from 'rxjs';
import { expect, jest, describe, it, beforeEach } from '@jest/globals';

describe('TransactionsPageComponent', () => {
  let component: TransactionsPageComponent;
  let fixture: ComponentFixture<TransactionsPageComponent>;
  let mockSvc: jest.Mocked<TransactionService>;

  const sample: Transaction[] = [
    { id: 1, date: '2022-02-10T10:00:00', transactionType: 'DEPOSITO', amount: 600, balance: 700, accountNumber: '225487' },
    { id: 2, date: '2022-02-08T11:00:00', transactionType: 'RETIRO', amount: -540, balance: 0, accountNumber: '496825' }
  ];

  beforeEach(async () => {
    mockSvc = {
      list: jest.fn().mockReturnValue(of(sample)),
      register: jest.fn().mockReturnValue(of(sample[0])),
      delete: jest.fn().mockReturnValue(of(void 0))
    } as unknown as jest.Mocked<TransactionService>;

    await TestBed.configureTestingModule({
      imports: [TransactionsPageComponent],
      providers: [{ provide: TransactionService, useValue: mockSvc }]
    }).compileComponents();
    
    fixture = TestBed.createComponent(TransactionsPageComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();

  });

  it('should create the component and load transactions on ngOnInit', () => {
    expect(mockSvc.list).toHaveBeenCalled();
    expect(component.transactions().length).toBe(2);
  });

  it('filters() should filter by account number', () => {
    component.filter = '225';
    expect(component.filters()).toHaveLength(1);
    expect(component.filters()[0].accountNumber).toBe('225487');
  });

  it('new() should initialize form with DEPOSITO as default type', () => {
    component.new();
    expect(component.form()!.transactionType).toBe('DEPOSITO');
    expect(component.form()!.amount).toBe(0);
  });

  it('save() should register the transaction', () => {
    component.new();
    component.form()!.accountNumber = '478758';
    component.form()!.amount = 575;
    component.form()!.transactionType = 'RETIRO';
    component.save();
    expect(mockSvc.register).toHaveBeenCalledWith(expect.objectContaining({
      accountNumber: '478758', transactionType: 'RETIRO', amount: 575
    }));
    expect(component.ok()).toContain('registrado');
  });

  it('save() should display "Saldo no disponible" message on failure', () => {
    mockSvc.register.mockReturnValueOnce(throwError(() => ({ displayMessage: 'Saldo no disponible' })));
    component.new();
    component.save();
    expect(component.error()).toBe('Saldo no disponible');
  });

  it('save() should display "Cupo diario Excedido" message on failure', () => {
    mockSvc.register.mockReturnValueOnce(throwError(() => ({ displayMessage: 'Cupo diario Excedido' })));
    component.new();
    component.save();
    expect(component.error()).toBe('Cupo diario Excedido');
  });

  it('delete() should call delete only when confirmed', () => {
    jest.spyOn(window, 'confirm').mockReturnValue(true);
    component.delete(sample[0]);
    expect(mockSvc.delete).toHaveBeenCalledWith(1);
  });

  it('delete() should not call the service if the user cancels', () => {
    jest.spyOn(window, 'confirm').mockReturnValue(false);
    component.delete(sample[0]);
    expect(mockSvc.delete).not.toHaveBeenCalled();
  });

  it('should render table with transactions', () => {
    const filas = fixture.nativeElement.querySelectorAll('tbody tr');
    expect(filas.length).toBe(2);
    expect(fixture.nativeElement.textContent).toContain('DEPOSITO');
    expect(fixture.nativeElement.textContent).toContain('RETIRO');
  });
});

import { TestBed } from '@angular/core/testing';
import { TransactionService } from './transaction.service';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { environment } from '../../../environments/environment';
import { Transaction } from '../models/models';
import { provideHttpClient } from '@angular/common/http';
import { expect, describe, it, beforeEach, afterEach } from '@jest/globals';

describe('TransactionService', () => {
  let service: TransactionService;
  let http: HttpTestingController;
  const url = `${environment.apiUrl}/movimientos`;

  beforeEach(() => {
    TestBed.resetTestingModule();
    TestBed.configureTestingModule({
      providers: [
        TransactionService,
        provideHttpClient(),
        provideHttpClientTesting()
      ]
    });
    service = TestBed.inject(TransactionService);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('register() should perform a POST request', () => {
    const m: Transaction = { accountNumber: '478758', transactionType: 'RETIRO', amount: 575 };
    service.register(m).subscribe();
    const req = http.expectOne(url);
    expect(req.request.method).toBe('POST');
    expect(req.request.body).toEqual(m);
    req.flush({ ...m, id: 1, saldo: 1425 });
  });

  it('list() should filter by account using a query parameter', () => {
    service.list('478758').subscribe();
    const req = http.expectOne(r => r.url === url && r.params.get('accountNumber') === '478758');
    expect(req.request.method).toBe('GET');
    req.flush([]);
  });
});

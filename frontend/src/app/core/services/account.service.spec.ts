import { TestBed } from '@angular/core/testing';
import { AccountService } from './account.service';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { environment } from '../../../environments/environment';
import { Account } from '../models/models';
import { provideHttpClient } from '@angular/common/http';
import { expect, describe, it, beforeEach, afterEach } from '@jest/globals';

describe('AccountService', () => {
  let service: AccountService;
  let http: HttpTestingController;
  const url = `${environment.apiUrl}/cuentas`;

  beforeEach(() => {
    TestBed.resetTestingModule();
    TestBed.configureTestingModule({
      providers: [
        AccountService,
        provideHttpClient(),
        provideHttpClientTesting()
      ]
    });
    service = TestBed.inject(AccountService);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('list() should call the base endpoint when no filters are applied', () => {
    service.list().subscribe();
    const req = http.expectOne(url);
    expect(req.request.method).toBe('GET');
    req.flush([]);
  });

  it('create() should perform a POST request with the account data', () => {
    const c: Account = {
      accountNumber: '478758', accountType: 'AHORRO', initialBalance: 2000,
      status: true, clientId: 'joselema'
    };
    service.create(c).subscribe();
    const req = http.expectOne(url);
    expect(req.request.method).toBe('POST');
    req.flush({ ...c, id: 1 });
  });
});

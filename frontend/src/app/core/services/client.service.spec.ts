import { TestBed } from '@angular/core/testing';
import { ClientService } from './client.service';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { environment } from '../../../environments/environment';
import { Client } from '../models/models';
import { provideHttpClient } from '@angular/common/http';
import { expect, describe, it, beforeEach, afterEach } from '@jest/globals';

describe('ClientService', () => {
  let service: ClientService;
  let http: HttpTestingController;
  const url = `${environment.apiUrl}/clientes`;

  beforeEach(() => {
    TestBed.resetTestingModule();
    TestBed.configureTestingModule({
      providers: [
        ClientService,
        provideHttpClient(),
        provideHttpClientTesting()
      ]
    });
    service = TestBed.inject(ClientService);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('list() should perform a GET request and return clients', () => {
    const mock: Client[] = [{
      name: 'Jose Lema', gender: 'M', age: 30, identification: '0102',
      address: 'Otavalo', phone: '098', clientId: 'joselema',
      password: '1234', status: true
    }];
    service.list().subscribe(data => expect(data).toEqual(mock));
    const req = http.expectOne(url);
    expect(req.request.method).toBe('GET');
    req.flush(mock);
  });

  it('create() should perform a POST request with the client data', () => {
    const c: Client = {
      name: 'Marianela', gender: 'F', age: 28, identification: '0203',
      address: 'Amazonas', phone: '097', clientId: 'marianela',
      password: '5678', status: true
    };
    service.create(c).subscribe();
    const req = http.expectOne(url);
    expect(req.request.method).toBe('POST');
    expect(req.request.body).toEqual(c);
    req.flush({ ...c, id: 1 });
  });

  it('delete() should perform a DELETE request', () => {
    service.delete('joselema').subscribe();
    const req = http.expectOne(`${url}/joselema`);
    expect(req.request.method).toBe('DELETE');
    req.flush(null);
  });
});

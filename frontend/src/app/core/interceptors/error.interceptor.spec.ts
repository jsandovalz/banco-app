import { TestBed } from '@angular/core/testing';
import { HttpClient, provideHttpClient, withInterceptors } from '@angular/common/http';
import { errorInterceptor } from './error.interceptor';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { firstValueFrom } from 'rxjs';
import { expect, describe, it, beforeEach, afterEach } from '@jest/globals';

describe('errorInterceptor', () => {
  let http: HttpClient;
  let httpMock: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [
        provideHttpClient(withInterceptors([errorInterceptor])),
        provideHttpClientTesting()
      ]
    });
    http = TestBed.inject(HttpClient);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => httpMock.verify());

  it('debe agregar displayMessage cuando el backend devuelve ApiError', async () => {
    const obs$ = http.get<any>('/api/dummy');

    const promise = firstValueFrom(obs$).then(
      () => { throw new Error('No debería haber tenido éxito'); },
      (err: any) => err
    );

    const req = httpMock.expectOne('/api/dummy');
    req.flush({ message: 'Saldo no disponible' }, { status: 400, statusText: 'Bad Request' });

    const err = await promise;
    expect(err.displayMessage).toBe('Saldo no disponible');
    expect(err.status).toBe(400);
  });
});

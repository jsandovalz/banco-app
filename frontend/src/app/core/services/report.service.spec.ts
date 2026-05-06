import { TestBed } from '@angular/core/testing';
import { ReportService } from './report.service';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { environment } from '../../../environments/environment';
import { ResponseReport } from '../models/models';
import { provideHttpClient } from '@angular/common/http';
import { expect, describe, it, beforeEach, afterEach } from '@jest/globals';

describe('ReportService', () => {
  let service: ReportService;
  let http: HttpTestingController;
  const url = `${environment.apiUrl}/reportes`;

  beforeEach(() => {
    TestBed.resetTestingModule();
    TestBed.configureTestingModule({
      providers: [
        ReportService,
        provideHttpClient(),
        provideHttpClientTesting()
      ]
    });
    service = TestBed.inject(ReportService);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('generate() should send clientId/from/to as query parameters', () => {
    const mockResp: ResponseReport = {
      report: {
        client: 'Marianela Montalvo',
        from: '2022-02-01',
        to: '2022-02-28',
        totalCredits: 600,
        totalDebits: 540,
        transactions: []
      },
      pdfBase64: 'JVBERi0xLjQKJ...'
    };
    service.generate('marianela', '2022-02-01', '2022-02-28').subscribe(d => {
      expect(d.report.client).toBe('Marianela Montalvo');
      expect(d.pdfBase64).toBeDefined();
    });

    const req = http.expectOne(r =>
      r.url === url
      && r.params.get('clientId') === 'marianela'
      && r.params.get('from') === '2022-02-01'
      && r.params.get('to') === '2022-02-28');
    expect(req.request.method).toBe('GET');
    req.flush(mockResp);
  });

  it('downloadPdf() should request a blob from the /pdf endpoint', () => {
    const blob = new Blob(['%PDF-1.4'], { type: 'application/pdf' });
    service.downloadPdf('joselema', '2022-01-01', '2022-12-31').subscribe(b => {
      expect(b.type).toBe('application/pdf');
    });
    const req = http.expectOne(r => r.url === `${url}/pdf`);
    expect(req.request.method).toBe('GET');
    expect(req.request.responseType).toBe('blob');
    req.flush(blob);
  });

  it('should propagate 404 error when customer does not exist', () => {
    service.generate('noexiste', '2022-01-01', '2022-01-31').subscribe({
      next: () => { throw new Error('debio fallar'); },
      error: e => expect(e.status).toBe(404)
    });
    const req = http.expectOne(() => true);
    req.flush({ message: 'Cliente no encontrado: noexiste' }, { status: 404, statusText: 'Not Found' });
  });
});

import { HttpClient, HttpParams } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { environment } from '../../../environments/environment';
import { Observable } from 'rxjs';
import { ResponseReport } from '../models/models';

@Injectable({
  providedIn: 'root'
})
export class ReportService {

  private http = inject(HttpClient);
  private url = `${environment.apiUrl}/reportes`;

  constructor() { }

  generate(clientId: string, from: string, to: string): Observable<ResponseReport> {
    const params = new HttpParams()
      .set('clientId', clientId)
      .set('from', from)
      .set('to', to);
    return this.http.get<ResponseReport>(this.url, { params });
  }

  downloadPdf(clientId: string, from: string, to: string): Observable<Blob> {
    const params = new HttpParams()
      .set('clientId', clientId)
      .set('from', from)
      .set('to', to);
    return this.http.get(`${this.url}/pdf`, { params, responseType: 'blob' });
  }
}

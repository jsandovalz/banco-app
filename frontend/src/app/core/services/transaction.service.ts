import { HttpClient, HttpParams } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { environment } from '../../../environments/environment';
import { Observable } from 'rxjs';
import { Transaction } from '../models/models';

@Injectable({
  providedIn: 'root'
})
export class TransactionService {

  private http = inject(HttpClient);
  private url = `${environment.apiUrl}/movimientos`;

  constructor() { }

  list(accountNumber?: string): Observable<Transaction[]> {
    let params = new HttpParams();
    if (accountNumber) params = params.set('accountNumber', accountNumber);
    return this.http.get<Transaction[]>(this.url, { params });
  }
  register(m: Transaction): Observable<Transaction> {
    return this.http.post<Transaction>(this.url, m);
  }
  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.url}/${id}`);
  }
}

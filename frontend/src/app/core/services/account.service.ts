import { HttpClient, HttpParams } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { environment } from '../../../environments/environment';
import { Observable } from 'rxjs';
import { Account } from '../models/models';

@Injectable({
  providedIn: 'root'
})
export class AccountService {

  private http = inject(HttpClient);
  private url = `${environment.apiUrl}/cuentas`;

  constructor() { }

  list(clientId?: string): Observable<Account[]> {
    let params = new HttpParams();
    if (clientId) params = params.set('clientId', clientId);
    return this.http.get<Account[]>(this.url, { params });
  }
  get(accountNumber: string): Observable<Account> {
    return this.http.get<Account>(`${this.url}/${accountNumber}`);
  }
  create(c: Account): Observable<Account> {
    return this.http.post<Account>(this.url, c);
  }
  update(accountNumber: string, c: Account): Observable<Account> {
    return this.http.put<Account>(`${this.url}/${accountNumber}`, c);
  }
  delete(accountNumber: string): Observable<void> {
    return this.http.delete<void>(`${this.url}/${accountNumber}`);
  }
  
}

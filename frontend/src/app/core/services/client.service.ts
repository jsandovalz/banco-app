import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { Client } from '../models/models';
import { environment } from '../../../environments/environment';

@Injectable({
  providedIn: 'root'
})
export class ClientService {

  private http = inject(HttpClient);
  private url = `${environment.apiUrl}/clientes`;

  constructor() { }

  list(): Observable<Client[]> {
    return this.http.get<Client[]>(this.url);
  }
  get(clienteId: string): Observable<Client> {
    return this.http.get<Client>(`${this.url}/${clienteId}`);
  }
  create(c: Client): Observable<Client> {
    return this.http.post<Client>(this.url, c);
  }
  update(clientId: string, c: Client): Observable<Client> {
    return this.http.put<Client>(`${this.url}/${clientId}`, c);
  }
  delete(clientId: string): Observable<void> {
    return this.http.delete<void>(`${this.url}/${clientId}`);
  }
}

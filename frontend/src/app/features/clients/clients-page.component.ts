import { CommonModule } from '@angular/common';
import { Component, inject, OnInit, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ClientService } from '../../core/services/client.service';
import { Client } from '../../core/models/models';

@Component({
  selector: 'app-clients-page',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './clients-page.component.html',
  styleUrl: './clients-page.component.css'
})
export class ClientsPageComponent implements OnInit{
  private svc = inject(ClientService);

  clients = signal<Client[]>([]);
  form = signal<Client | null>(null);
  error = signal<string>('');
  ok = signal<string>('');
  filter = '';

  ngOnInit(): void { this.load(); }

  load(): void {
    this.svc.list().subscribe({
      next: data => this.clients.set(data),
      error: e => this.error.set(e.displayMessage || 'Error al cargar clientes')
    });
  }

  filters(): Client[] {
    const f = this.filter.toLowerCase();
    return this.clients().filter(c =>
      !f || c.name.toLowerCase().includes(f) || c.clientId.toLowerCase().includes(f) ||
      c.identification.includes(f) || c.phone.includes(f) );
  }

  new(): void {
    this.form.set({ name: '', gender: 'M', age: 18, identification: '',
      address: '', phone: '', clientId: '', password: '', status: true });
  }

  edit(c: Client): void { this.form.set({ ...c }); }

  cancel(): void { this.form.set(null); }

  save(): void {
    const c = this.form()!;
    const obs = c.id ? this.svc.update(c.clientId, c) : this.svc.create(c);
    obs.subscribe({
      next: () => { this.ok.set('Guardado correctamente'); this.form.set(null); this.load(); setTimeout(()=>this.ok.set(''),3000); },
      error: e => {this.error.set(e.displayMessage || 'Error al guardar');setTimeout(()=>this.error.set(''),3000); }
    });
  }

  delete(c: Client): void {
    if (!confirm('Eliminar cliente ' + c.clientId + '?')) return;
    this.svc.delete(c.clientId).subscribe({
      next: () => this.load(),
      error: e => this.error.set(e.displayMessage || 'Error al eliminar')
    });
  }

}

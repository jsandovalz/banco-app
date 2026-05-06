import { Component, inject, OnInit, signal } from '@angular/core';
import { AccountService } from '../../core/services/account.service';
import { Account } from '../../core/models/models';
import { FormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-accounts-page',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './accounts-page.component.html',
  styleUrl: './accounts-page.component.css'
})
export class AccountsPageComponent implements OnInit{
  private svc = inject(AccountService);

  accounts = signal<Account[]>([]);
  form = signal<Account | null>(null);
  error = signal<string>('');
  ok = signal('');
  filter = '';

  ngOnInit(): void { this.load(); }

  load(): void {
    this.svc.list().subscribe({
      next: d => this.accounts.set(d),
      error: e => this.error.set(e.displayMessage || 'Error al cargar cuentas')
    });
  }

  filters(): Account[] {
    const f = this.filter.toLowerCase();
    return this.accounts().filter(c => !f
      || c.accountNumber.includes(f) || c.clientId.toLowerCase().includes(f)
      || (c.accountType || '').toLowerCase().includes(f));
  }

  new(): void {
    this.form.set({ accountNumber: '', accountType: 'AHORRO', initialBalance: 0, status: true, clientId: '' });
  }

  edit(c: Account): void { this.form.set({ ...c }); }
  cancel(): void { this.form.set(null); }

  save(): void {
    const c = this.form()!;
    const obs = c.id ? this.svc.update(c.accountNumber, c) : this.svc.create(c);
    obs.subscribe({
      next: () => { this.ok.set('Guardado'); this.form.set(null); this.load(); setTimeout(()=>this.ok.set(''),3000); },
      error: e => {this.error.set(e.displayMessage || 'Error inesperado al guardar');setTimeout(()=>this.error.set(''),3000);}
    });
  }

  delete(c: Account): void {
    if (!confirm('Eliminar cuenta ' + c.accountNumber + '?')) return;
    this.svc.delete(c.accountNumber).subscribe({
      next: () => this.load(),
      error: e => this.error.set(e.displayMessage || 'Error al eliminar')
    });
  }
}

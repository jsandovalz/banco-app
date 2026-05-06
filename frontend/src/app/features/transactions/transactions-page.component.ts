import { Component, inject, OnInit, signal } from '@angular/core';
import { TransactionService } from '../../core/services/transaction.service';
import { Transaction } from '../../core/models/models';
import { FormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-transactions-page',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './transactions-page.component.html',
  styleUrl: './transactions-page.component.css'
})
export class TransactionsPageComponent implements OnInit {

  private svc = inject(TransactionService);

  transactions = signal<Transaction[]>([]);
  form = signal<Transaction | null>(null);
  error = signal('');
  ok = signal('');
  filter = '';

  ngOnInit(): void { 
    this.load(); 
  }

  load(): void {
    this.svc.list().subscribe({
      next: d => this.transactions.set(d),
      error: e => this.error.set(e.displayMessage || 'Error')
    });
  }

  filters(): Transaction[] {
    const f = this.filter.toLowerCase();
    return this.transactions().filter(m => !f || m.accountNumber.includes(f));
  }

  new(): void { this.form.set({ accountNumber: '', transactionType: 'DEPOSITO', amount: 0 }); }
  cancel(): void { this.form.set(null); }

  save(): void {
    const m = this.form()!;
    this.svc.register(m).subscribe({
      next: () => { this.ok.set('Movimiento registrado'); this.form.set(null); this.load(); setTimeout(()=>this.ok.set(''),3000); },
      error: e => this.error.set(e.displayMessage || 'Error al registrar')
    });
  }

  delete(m: Transaction): void {
    if (!m.id || !confirm('Eliminar movimiento?')) return;
    this.svc.delete(m.id).subscribe({
      next: () => this.load(),
      error: e => this.error.set(e.displayMessage || 'Error al eliminar')
    });
  }
}

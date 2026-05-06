import { Component, inject, signal } from '@angular/core';
import { ReportService } from '../../core/services/report.service';
import { ResponseReport } from '../../core/models/models';
import { FormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-reports-page',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './reports-page.component.html',
  styleUrl: './reports-page.component.css'
})
export class ReportsPageComponent {
  private svc = inject(ReportService);

  clientId = '';
  from = '';
  to = '';
  data = signal<ResponseReport | null>(null);
  error = signal('');

  generate(): void {
    if (!this.clientId || !this.from || !this.to) {
      this.error.set('Complete los campos'); return;
    }
    this.error.set('');
    this.svc.generate(this.clientId, this.from, this.to).subscribe({
      next: d => {this.data.set(d)},
      error: e => this.error.set(e.displayMessage || 'Error generando reporte')
    });
  }

  downloadPdf(): void {
    this.svc.downloadPdf(this.clientId, this.from, this.to).subscribe({
      next: (blob: Blob) => {
        const url = URL.createObjectURL(blob);
        const a = document.createElement('a');
        a.href = url; a.download = `estado-cuenta-${this.clientId}.pdf`;
        a.click(); URL.revokeObjectURL(url);
      },
      error: e => this.error.set(e.displayMessage || 'Error descargando PDF')
    });
  }

}

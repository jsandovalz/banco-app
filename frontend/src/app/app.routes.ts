import { Routes } from '@angular/router';

export const routes: Routes = [
    { path: '', redirectTo: 'clientes', pathMatch: 'full' },
    {
        path: 'clientes',
        loadComponent: () => import('./features/clients/clients-page.component').then(m => m.ClientsPageComponent)
    },
    {
        path: 'cuentas',
        loadComponent: () => import('./features/accounts/accounts-page.component').then(m => m.AccountsPageComponent)
    },
    {
        path: 'movimientos',
        loadComponent: () => import('./features/transactions/transactions-page.component').then(m => m.TransactionsPageComponent)
    },
    {
        path: 'reportes',
        loadComponent: () => import('./features/reports/reports-page.component').then(m => m.ReportsPageComponent)
    }

];

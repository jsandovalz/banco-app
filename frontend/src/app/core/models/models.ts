export type AccountType = 'AHORRO' | 'CORRIENTE';
export type TransactionType = 'DEPOSITO' | 'RETIRO';

export interface Client {
    id?: number;
    name:string;
    gender:'M' | 'F' | 'O';
    age: number;
    identification: string;
    address: string;
    phone: string;
    clientId:string;
    password:string;
    status: boolean;
}

export interface Account {
    id?:number;
    accountNumber: string;
    accountType: AccountType;
    initialBalance: number;
    availableBalance?: number;
    status: boolean;
    clientId: string;
    nameClient?:string;
}

export interface Transaction {
    id?: number;
    date?: string;
    transactionType: TransactionType;
    amount: number;
    balance?: number;
    accountNumber: string;
}

export interface ApiError {
    timestamp: string;
    status: number;
    error: string;
    message: string;
    path: string;
    details?: string[];
}

export interface ResumeReport {
    client: string;
    from: string;
    to: string;
    totalCredits: number;
    totalDebits: number;
    transactions: Array<{
        date: string;
        client: string;
        accountNumber: string;
        accountType: AccountType;
        initialBalance: number;
        status: boolean;
        transactionType: TransactionType;
        amount: number;
        balance: number;
    }>;
}

export interface ResponseReport {
    report: ResumeReport;
    pdfBase64: string;
}



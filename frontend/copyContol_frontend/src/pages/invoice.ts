import type {Invoice} from '../utils/ClassDef.ts';
import homeIco from '../assets/copycontrollogo.png';
import {formatDate} from "./customer.ts";
import {API_BASE_URL} from "../config.ts";
import '../styles/invoice.css';

function getParamFromURL(parametr: string): string | null {
    const urlParams = new URLSearchParams(window.location.search);
    return urlParams.get(parametr);
}
export async function render(): Promise<string>{
    const invoiceId = getParamFromURL('id');
    if(!invoiceId){
        return `<p>Chyba: ID faktury nebylo zadáno v URL.</p>`;
    }

    const invoice: Invoice | null = await fetchInvoiceByID(invoiceId);
    if(invoice == null){
        return `<p>Faktura s ID ${invoiceId} nebyla nalezena.</p>`;
    }

    return `
        <header> 
            <div id="logo">
                <a href="/home">
                    <img src="${homeIco}" alt="COPY CONTROL" />
                </a>
            </div>  
        </header>
        <div id="invoice_info" class="invoice-card">
            <h1>Faktura č. ${invoice.invoiceNumber ?? 'N/A'}</h1>
            <dl>
                <dt>Datum vytvoření:</dt>
                <dd>${invoice.dateOfCreation ? formatDate(invoice.dateOfCreation) : 'N/A'}</dd>

                <dt>Čtvrtletí/rok:</dt>
                <dd>${invoice.quarterYear ?? 'N/A'}</dd>

                <dt>Celková cena:</dt>
                <dd>${invoice.totalPrice != null ? invoice.totalPrice.toFixed(2) + ' Kč' : 'N/A'}</dd>

                <dt>Zaplaceno:</dt>
                <dd>${invoice.isPaid ? 'Ano' : 'Ne'}</dd>

                <dt>Stav faktury:</dt>
                <dd>${invoice.actual ? 'Aktuální' : 'Uzavřená'}</dd>
            </dl>
        </div>
    `
}

async function fetchInvoiceByID(invoiceId : string) : Promise<Invoice|null>{
    const response = await fetch(`${API_BASE_URL}/invoices/${invoiceId}`, {
        method: 'GET',
        headers:{'Content-Type': 'application/json',},
        credentials: 'include'
    })
    if (!response.ok) return null;
    return await response.json();
}

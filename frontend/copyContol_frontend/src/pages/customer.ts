import '../styles/main.css';
import '../styles/components/table.css';

import homeIco from '../assets/copycontrollogo.png';

import {fetchCustomerByID} from './customers.ts'
import type {Customer}from '../utils/ClassDef.ts';

function getParamtrFromURL(parametr: string): string | null {
    const urlParams = new URLSearchParams(window.location.search);
    return urlParams.get(parametr);
}

export async function render(): Promise<string> {
    const customerId = getParamtrFromURL('id');
    if (!customerId) {
        return `<p>Chyba: ID zákazníka nebylo zadáno v URL.</p>`;
    }

    const customer: Customer | null = await fetchCustomerByID(customerId);
    if (customer == null) {
        return `<p>Zákazník s ID ${customerId} nebyl nalezen.</p>`;
    }

    return `
<header> 
    <div id="logo">
        <a href="/home">
            <img src="${homeIco}" alt="COPY CONTROL" />
        </a>
    </div>  
</header>

<div class="customer_info">
    <h1>${
        customer.companyName?.trim()
        || `${customer.firstName ?? ''} ${customer.lastName ?? ''}`.trim()
        || 'Unknown customer'
    }</h1>

    <p><strong>Email:</strong> ${customer.email}</p>
    <p><strong>IČO:</strong> ${customer.ico}</p>
    <p><strong>DIČ:</strong> ${customer.dic}</p>
    <p><strong>Adresa:</strong> ${customer.address.street}, ${customer.address.postalCode} ${customer.address.city}, ${customer.address.country}</p>
    <p><strong>Telefon:</strong> +${customer.phoneNumber.countryCode} ${customer.phoneNumber.phoneNumber}</p>
</div>

<div class="view-toggle">
    <!-- Přepínač -->
    <label>
        <input type="radio" name="view" value="printers" checked> Printers
    </label>
    <label>
        <input type="radio" name="view" value="invoice"> Invoice
    </label>
</div>

<main class="table_section">
    <table>
        <thead id="table_head">
            <!-- Dynamický head dle výběru -->
        </thead>
        <tbody id="table_body">
            <!-- Data generovaná JS -->
        </tbody>
    </table>
    <div id="table_info">
        No content found
    </div>
</main>
`;
}
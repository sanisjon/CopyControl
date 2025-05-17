/*
TODO
Filtrovani dle ctvrtleti
Prokliknuti nainvoice
*/
import customerIcon from "../assets/customer.svg";
import homeIco from '../assets/copycontrollogo.png';
import {fetchAllInvoices, setUpDownloadButton, setUpOpenInvoice, makeInvoiceRow} from "./customer.ts";
import reportIcon from '../assets/bug.svg';
import printersIcon from '../assets/printers.svg';
import type {Invoice} from "../utils/ClassDef.ts";
export function render(){
    return `
    <header> 
        <div id="logo">
            <a href="/home">
                <img src="${homeIco}" alt="COPY CONTROL" />
            </a>
        </div>
       <nav class="navbar">
        <ul>
         <li>
            <a href="/customers" class="customers">
              <img src="${customerIcon}" alt="service">
              <span class="tooltip">Customers</span>
            </a>
          </li>
          <li>
            <a href="/printers" class="printers">
              <img src="${printersIcon}" alt="Printers">
              <span class="tooltip">Printers</span>
            </a>
          </li>
          <li>
            <a href="/reports" class="service">
              <img src="${reportIcon}" alt="service">
              <span class="tooltip">Service</span>
            </a>
          </li>
        </ul>
      </nav>  
    </header>
    <h1 class="table_name">Invoices</h1>    
    <div class="table_section" id="table_section"></div>    
    <div id="table_info">No content found</div>
    `
}
 export async function initInvoices(){
    try {
        const invoices = await fetchAllInvoices()
        if (invoices && invoices.length > 0)renderInvoicesByQuarterYear(invoices)
    }catch (e) {
        alert(e)
    }
     document.addEventListener("click", async (event) => {
         await setUpDownloadButton(event)
         await setUpOpenInvoice(event)
     });
 }

/*function renderInvoicesByQuarterYear(invoices: Invoice[]){
    if (invoices.length === 0) return;
    const tableInfo = document.getElementById("table_info");
    const tableSection = document.getElementById('table_section');

    if (!tableSection || !tableInfo) {
        console.error("Table section or info element not found in the DOM");
        return;
    }
    tableSection.innerHTML = `
    <table>
        <thead>
          <tr>
            <th>Invoice Number</th>
            <th>Date of Creation</th>
            <th>Quarter Year</th>
            <th>Total Price</th>
            <th>Actual</th>
            <th>Is Paid</th>
            <th>Actions</th>
          </tr>
        </thead>
        <tbody id="table_body"></tbody>
    </table>`;

    const tbody = document.getElementById("table_body");
    if (!tbody) return;

    tbody.innerHTML = invoices.map(makeInvoiceRow).join("")

    tableInfo.innerHTML=''
}*/
function renderInvoicesByQuarterYear(invoices: Invoice[]) {
    if (invoices.length === 0) return;

    const tableInfo = document.getElementById("table_info");
    const tableSection = document.getElementById('table_section');

    if (!tableSection || !tableInfo) {
        console.error("Table section or info element not found in the DOM");
        return;
    }

    // 1. Rozdělení faktur podle quarterYear
    const grouped: Record<string, Invoice[]> = {};
    for (const invoice of invoices) {
        const quarter = invoice.quarterYear ?? "Unknown";
        if (!grouped[quarter]) grouped[quarter] = [];
        grouped[quarter].push(invoice);
    }

    // 2. Vykreslení každé skupiny jako tabulky
    tableSection.innerHTML = Object.entries(grouped).map(([quarter, invs]) => {
        return `
        <section class="invoice_group">
            <h2>${quarter}</h2>
            <table class="invoice_table">
                <thead>
                    <tr>
                        <th>Invoice Number</th>
                        <th>Date of Creation</th>
                        <th>Quarter Year</th>
                        <th>Total Price</th>
                        <th>Actual</th>
                        <th>Is Paid</th>
                        <th>Actions</th>
                    </tr>
                </thead>
                <tbody>
                    ${invs.map(makeInvoiceRow).join("")}
                </tbody>
            </table>
        </section>
        `;
    }).join("");

    tableInfo.innerHTML = '';
}

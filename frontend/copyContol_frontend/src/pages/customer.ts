import '../styles/main.css';
import '../styles/components/table.css';
import '../styles/components/printerCard.css';
import '../styles/customer.css';


import homeIco from '../assets/copycontrollogo.png';

import {fetchCustomerByID} from './customers.ts'
import type {Customer, Printer} from '../utils/ClassDef.ts';
import {API_BASE_URL} from "../config.ts";

function getParamFromURL(parametr: string): string | null {
    const urlParams = new URLSearchParams(window.location.search);
    return urlParams.get(parametr);
}

export async function render(): Promise<string> {
    const customerId = getParamFromURL('id');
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
        || [customer.firstName, customer.lastName].filter(Boolean).join(' ').trim()
        || 'Neznámý zákazník'
    }</h1>

    ${customer.email ? `<p><strong>Email:</strong> ${customer.email}</p>` : ''}
    ${customer.ico ? `<p><strong>IČO:</strong> ${customer.ico}</p>` : ''}
    ${customer.dic ? `<p><strong>DIČ:</strong> ${customer.dic}</p>` : ''}

    ${customer.address ? `
        <p><strong>Adresa:</strong> 
            ${customer.address.street}, 
            ${customer.address.postalCode} 
            ${customer.address.city}, 
            ${customer.address.country}
        </p>` : ''}

    ${customer.phoneNumber ? `
        <p><strong>Telefon:</strong> 
            +${customer.phoneNumber.countryCode} 
            ${customer.phoneNumber.phoneNumber}
        </p>` : ''}
</div>


<div class="view-toggle">
    <input type="radio" id="view-printers" name="view" value="printers" checked>
    <label for="view-printers">Printers</label>

    <input type="radio" id="view-invoice" name="view" value="invoice">
    <label for="view-invoice">Invoice</label>
</div>



<main id="table_section">
</main>
    <div id="table_info">No content found</div>
`;
}

export async function initCustomer():Promise<void>{
    try{
        // const selectedView =getSelectedView();
        const printers = await fetchPrinters();
        if(!printers)return;
        renderPrinters(printers)
    }catch (e){
        console.error(e)
    }
}

// function getSelectedView(): string | null {
//     const selected = document.querySelector<HTMLInputElement>('input[name="view"]:checked');
//     return selected ? selected.value : null;
// }

async function fetchPrinters(): Promise<Printer[] | null> {
    const customerId = getParamFromURL('id');

    const response = await fetch(`${API_BASE_URL}/printers/customer/${customerId}`,{
        method: 'GET',
        headers:{'Content-Type': 'application/json',},
        credentials: 'include'
    });

    if (!response.ok) throw new Error("Fetch failed");
    return await response.json();
}

function renderPrinters(printers: Printer[]){
    if (printers.length === 0) return;
    const tableInfo = document.getElementById("table_info");
    const tableSection = document.getElementById('table_section');

    if (!tableSection || !tableInfo) {
        console.error("Table section or info element not found in the DOM");
        return;
    }
    tableSection.innerHTML = printers.map(makePrinterCard).join("")


    tableInfo.textContent = "";
}

function makePrinterCard(printer: Printer): HTMLElement {
    const container = document.createElement('div');
    container.className = 'printer_card';

    container.innerHTML = `
        <img src="../assets/KM_C368.gif" alt="Printer img">
        <div class="printer_info">
            ${printer.brand ? `<p><strong>Brand:</strong> ${printer.brand}</p>` : ''}
            ${printer.modelName ? `<p><strong>Model:</strong> ${printer.modelName}</p>` : ''}
            ${printer.ipAddress ? `<p><strong>IP:</strong> ${printer.ipAddress}</p>` : ''}
            ${printer.identificationOfPrinter ? `<p><strong>Identificator:</strong> ${printer.identificationOfPrinter}</p>` : ''}
        </div>
        <div class="printer_data">
            <table>
                <thead>
                    <tr>
                        <th>Type</th>
                        <th>Copy Price</th>
                        <th>Invoiced Count</th>
                        <th>Current Count</th>
                        <th>Delta</th>
                    </tr>
                </thead>
                <tbody>
                    <tr>
                        <td>BW</td>
                        <td>${printer.bwPricePerCopy}</td>
                        <td>${printer.numOfBWCopy}</td>
                        <td>${printer.currentNumOfBWCopy}</td>
                        <td>${printer.currentNumOfBWCopy - printer.numOfBWCopy}</td>
                    </tr>
                    <tr>
                        <td>Color</td>
                        <td>${printer.colorPricePerCopy}</td>
                        <td>${printer.numOfColorCopy}</td>
                        <td>${printer.currentNumOfColorCopy}</td>
                        <td>${printer.currentNumOfColorCopy - printer.numOfColorCopy}</td>
                    </tr>
                </tbody>
            </table>
        </div>
        <div class="printer_toners_level"></div>
    `;

    // Vložení tonerů
    const tonerSection = container.querySelector('.printer_toners_level');
    if (tonerSection) {
        tonerSection.appendChild(renderTonerCanvas(calculateTonerLevel(printer.cyanTonerLevel), 'cyan', 'C'));
        tonerSection.appendChild(renderTonerCanvas(calculateTonerLevel(printer.magentaTonerLevel), 'magenta', 'M'));
        tonerSection.appendChild(renderTonerCanvas(calculateTonerLevel(printer.yellowTonerLevel), 'yellow', 'Y'));
        tonerSection.appendChild(renderTonerCanvas(calculateTonerLevel(printer.blackTonerLevel), 'black', 'K'));
    }

    return container;
}

// Výpočet procentuální úrovně toneru
function calculateTonerLevel(currentLevel: number, maxLevel: number = 100): number {
    if (maxLevel <= 0) return 0;
    const level = (currentLevel / maxLevel) * 100;
    return Math.max(0, Math.min(100, level));
}

// Vykreslí canvas toneru do daného elementu
function renderTonerCanvas(level: number, color: string, labelText: string): HTMLDivElement {
    const wrapper = document.createElement('div');
    wrapper.className = 'toner-wrapper';

    const label = document.createElement('label');
    label.className = 'toner-label';
    label.textContent = labelText;

    const canvas = document.createElement('canvas');
    canvas.className = 'toner-canvas';
    canvas.width = 40;
    canvas.height = 120;

    wrapper.appendChild(label);
    wrapper.appendChild(canvas);

    const ctx = canvas.getContext('2d');
    if (!ctx) return wrapper;

    const { width, height } = canvas;
    ctx.clearRect(0, 0, width, height);

    ctx.fillStyle = '#f0f0f0';
    ctx.fillRect(0, 0, width, height);

    const fillHeight = (level / 100) * height;
    ctx.fillStyle = color;
    ctx.fillRect(0, height - fillHeight, width, fillHeight);

    ctx.fillStyle = '#333';
    ctx.font = '12px Arial';
    ctx.textAlign = 'center';
    ctx.fillText(`${level.toFixed(0)}%`, width / 2, height / 2);

    return wrapper;
}






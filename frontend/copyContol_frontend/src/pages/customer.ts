import '../styles/main.css';
import '../styles/components/table.css';
import '../styles/components/printerCard.css';
import '../styles/customer.css';
import homeIco from '../assets/copycontrollogo.png';
import printerImg from '../assets/km_c368.png';
import download from '../assets/download.png';
import check from '../assets/check.png';
import not from '../assets/not.png';
import allDone from '../assets/allDone.svg';
import warning from '../assets/warning.svg';

import {fetchCustomerByID} from './customers.ts'
import type {Customer, Printer, Invoice} from '../utils/ClassDef.ts';
import {API_BASE_URL} from "../config.ts";
/**
 * Retrieves a query parameter value from the current URL.
 *
 * @returns {string | null} The value of the parameter, or null if not found.
 * @param param
 */
function getParamFromURL(param: string): string | null {
    const urlParams = new URLSearchParams(window.location.search);
    return urlParams.get(param);
}
/**
 * Renders the customer detail view including header, basic info,
 * and a toggleable section for printers or invoices.
 *
 * @returns {Promise<string>} The complete HTML string of the rendered customer page.
 */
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
    <button class="action-button" data-id='${customerId}'>Add printer</button>
</div>

<div class="table_section" id="table_section">
</div>
    <div id="table_info">No content found</div>
`;
}
/**
 * Initializes the customer detail view by setting up event listeners
 * and rendering the appropriate content based on user interaction.
 *
 * @returns {Promise<void>}
 */
export async function initCustomer(): Promise<void> {
    try {
        setupViewToggleListener();
        await renderCurrentView();
    } catch (e) {
        console.error(e);
    }
    document.addEventListener("click", async (event) => {
        await setUpDownloadButton(event)
        await setUpOpenInvoice(event)
    });

}

/**
 * Returns the currently selected view option (printers or invoice).
 *
 * @returns {string | null} The selected view type, or null if none is selected.
 */
function getSelectedView(): string | null {
    const selected = document.querySelector<HTMLInputElement>('input[name="view"]:checked');
    return selected ? selected.value : null;
}

/**
 * Attaches change event listeners to the view radio buttons to
 * trigger content re-rendering when the view is switched.
 */
function setupViewToggleListener(): void {
    const viewToggles = document.querySelectorAll<HTMLInputElement>('input[name="view"]');
    viewToggles.forEach(toggle => {
        toggle.addEventListener('change', () => {
            renderCurrentView().then();
        });
    });
}

/**
 * Determines the selected view and fetches & renders either printers or invoices accordingly.
 *
 * @returns {Promise<void>}
 */
async function renderCurrentView(): Promise<void> {
    const selectedView = getSelectedView();

    if (selectedView === 'printers') {
        const printers = await fetchPrinters();
        if (printers) renderPrinters(printers);
    } else if (selectedView === 'invoice') {
        const invoices = await fetchInvoices();
        if (invoices) renderInvoices(invoices);
    } else {
        console.warn("Unknown view selected");
    }
}

// ACTION
/**
 * Handles click events on "download" buttons and triggers PDF file download from the server.
 *
 * @param {MouseEvent} event - The mouse click event.
 * @returns {Promise<void>}
 */
export async function setUpDownloadButton(event:MouseEvent): Promise<void>{
    const target = (event.target as HTMLElement).closest(".download-button");
    if (target) {
        const invoiceId = target.getAttribute("data-id");
        if (invoiceId) {
            try {
                const response = await fetch(`${API_BASE_URL}/pdf/${invoiceId}`,{
                    method:'GET',
                    credentials:'include'
                });
                if (!response.ok) {
                    alert("PDF is not available.");
                    return;
                }

                const blob = await response.blob();
                const blobUrl = URL.createObjectURL(blob);
                window.open(blobUrl, "_blank");

            } catch (error) {
                alert("Can not download PDF.");
            }
        }
    }

}
/**
 * Redirects to invoice detail page when a table row (excluding buttons) is clicked.
 *
 * @param {MouseEvent} event - The mouse click event.
 * @returns {Promise<void>}
 */
export async function setUpOpenInvoice(event:MouseEvent): Promise<void>{
    const target = (event.target as HTMLElement).closest(".download-button");
    const target2 = event.target as HTMLElement;
    const row = target2.closest("tr[data-id]");
    if (row && !target) {
        const invoiceId = row.getAttribute("data-id");
        if (invoiceId) {
            window.location.href = `/invoice?id=${invoiceId}`;
        }
    }
}


// FETCH
/**
 * Fetches all printers associated with the customer specified in the URL.
 *
 * @returns {Promise<Printer[] | null>} Array of printers or null on failure.
 */
async function fetchPrinters(): Promise<Printer[] | null> {
    const customerId = getParamFromURL('id');

    const response = await fetch(`${API_BASE_URL}/printers/customer/${customerId}`,{
        method: 'GET',
        headers:{'Content-Type': 'application/json',},
        credentials: 'include'
    });

    if (!response.ok) throw new Error("Fetch printers failed");
    return await response.json();
}
/**
 * Fetches all invoices for the customer specified in the URL.
 *
 * @returns {Promise<Invoice[] | null>} Array of invoices or null on failure.
 */
async function fetchInvoices(): Promise<Invoice[] | null>{
    const customerId = getParamFromURL('id');
    const response = await fetch(`${API_BASE_URL}/invoices/customer/${customerId}`,{
        method: 'GET',
        headers:{'Content-Type': 'application/json',},
        credentials: 'include'
    });
    if (!response.ok) throw new Error("Fetch invoices failed");
    return await response.json();
}
/**
 * Fetches all invoices in the system (admin/global scope).
 *
 * @returns {Promise<Invoice[] | null>} Array of invoices or null on failure.
 */
export async function fetchAllInvoices(): Promise<Invoice[] | null>{
    const response = await fetch(`${API_BASE_URL}/invoices`,{
        method: 'GET',
        headers:{'Content-Type': 'application/json',},
        credentials: 'include'
    });
    if (!response.ok) throw new Error(`Fetch invoices failed status: ${response.status}`);
    return await response.json();
}
/**
 * Renders all printer cards into the UI from the given list of printers.
 *
 * @param {Printer[]} printers - The list of printers to render.
 */
export async function fetchAllPrinters(): Promise<Printer[] | null> {
    const response = await fetch(`${API_BASE_URL}/printers`,{
        method: 'GET',
        headers:{'Content-Type': 'application/json',},
        credentials: 'include'
    });

    if (!response.ok) throw new Error("Fetch printers failed");
    return await response.json();
}

// Table Render
/**
 * Renders all printer cards into the UI from the given list of printers.
 *
 * @param {Printer[]} printers - The list of printers to render.
 */
export function renderPrinters(printers: Printer[]){
    if (printers.length === 0) return;
    const tableInfo = document.getElementById("table_info");
    const tableSection = document.getElementById('table_section');

    if (!tableSection || !tableInfo) {
        console.error("Table section or info element not found in the DOM");
        return;
    }
    tableSection.innerHTML = "";

    for (const printer of printers) {
        const card = makePrinterCard(printer);
        tableSection.appendChild(card);
    }

    tableInfo.innerHTML=''

}
/**
 * Renders an invoice table with the given list of invoices.
 *
 * @param {Invoice[]} invoices - The list of invoices to render.
 */
export function renderInvoices(invoices: Invoice[]){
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
}

// Component
/**
 * Creates an HTML card element representing a single printer with detailed info and toner levels.
 *
 * @param {Printer} printer - The printer to display.
 * @returns {HTMLElement} The rendered printer card element.
 */
function makePrinterCard(printer: Printer): HTMLElement {
    const container = document.createElement('div');
    container.className = 'printer_card';

    container.innerHTML = `
        <img src="${printerImg}" alt="Printer img">
        <div class="printer_info">
            <p><strong>Brand:</strong> ${printer.brand ?? 'Unknown'}</p>
            <p><strong>Model:</strong> ${printer.modelName ?? 'Unknown'}</p>
            <p><strong>SN:</strong> ${printer.serialNumber ?? 'Unknown'}</p>            
            <p><strong>IP:</strong> ${printer.ipAddress ?? 'Unknown'}</p>
            <p><strong>Identificator:</strong> ${printer.identificationOfPrinter ?? 'Unknown'}</p>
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
        <div class="lastUpdate"></div>
    `;

    // Vložení tonerů
    const tonerSection = container.querySelector('.printer_toners_level');
    if (tonerSection) {
        tonerSection.appendChild(renderTonerCanvas(calculateTonerLevel(printer.cyanTonerLevel), 'cyan', 'C'));
        tonerSection.appendChild(renderTonerCanvas(calculateTonerLevel(printer.magentaTonerLevel), 'magenta', 'M'));
        tonerSection.appendChild(renderTonerCanvas(calculateTonerLevel(printer.yellowTonerLevel), 'yellow', 'Y'));
        tonerSection.appendChild(renderTonerCanvas(calculateTonerLevel(printer.blackTonerLevel), 'black', 'K'));
    }
    // 💡 Vložení lastUpdated
    const lastUpdateDiv = container.querySelector('.lastUpdate');
    if (lastUpdateDiv) {
        renderLastUpdateInfo(lastUpdateDiv as HTMLElement, printer.lastUpdated);
    }

    return container;
}
/**
 * Creates an HTML table row string for a single invoice.
 *
 * @param {Invoice} invoice - The invoice to convert into HTML.
 * @returns {string} The HTML string representing the table row.
 */
export function makeInvoiceRow(invoice: Invoice): string {
    const actualIcon = invoice.actual === true
        ? `<img src="${check}" alt="✅" class="status-icon" title="Actual">`
        : invoice.actual === false
            ? `<img src="${not}" alt="❌" class="status-icon" title="Not Actual">`
            : `<span title="Unknown">❓</span>`;

    const paidIcon = invoice.isPaid === true
        ? `<img src="${check}" alt="✅" class="status-icon" title="Paid">`
        : invoice.isPaid === false
            ? `<img src="${not}" alt="❌" class="status-icon" title="Unpaid">`
            : `<span title="Unknown">❓</span>`;

    return `
    <tr class="invoice-row" data-id='${invoice.id}'>
      <td>${invoice.invoiceNumber ?? 'N/A'}</td>
      <td>${formatDate(invoice.dateOfCreation)}</td>
      <td>${invoice.quarterYear ?? 'N/A'}</td>
      <td>${invoice.totalPrice !== null ? invoice.totalPrice.toFixed(2) + ' Kč' : 'N/A'}</td>
      <td>${actualIcon}</td>
      <td>${paidIcon}</td>
      <td>
        <button class="download-button" data-id='${invoice.id}'><img src="${download}" alt="Download"></button>
      </td>
    </tr>
  `;
}


// Utils
/**
 * Calculates toner level percentage from current and max values.
 *
 * @param {number} currentLevel - Current toner level.
 * @param {number} maxLevel - Maximum toner level (default is 100).
 * @returns {number} Toner level percentage (0–100).
 */
function calculateTonerLevel(currentLevel: number, maxLevel: number = 100): number {
    if (maxLevel <= 0) return 0;
    const level = (currentLevel / maxLevel) * 100;
    return Math.max(0, Math.min(100, level));
}
/**
 * Renders a canvas bar for visualizing toner level.
 *
 * @param {number} level - Toner level percentage.
 * @param {string} color - Toner color (used as fill).
 * @param {string} labelText - Short label for the toner (e.g., 'C', 'M', 'Y', 'K').
 * @returns {HTMLDivElement} The DOM element containing the canvas and label.
 */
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
/**
 * Formats a date string into YYYY-MM-DD format.
 *
 * @param {string | null} dateString - The raw date string to format.
 * @returns {string} A formatted date or fallback value.
 */
export function formatDate(dateString: string | null): string {
    if (!dateString) return 'N/A';
    const date = new Date(dateString);
    if (isNaN(date.getTime())) return 'Invalid date';

    return `${date.getFullYear()}-${(date.getMonth() + 1)
        .toString()
        .padStart(2, '0')}-${date.getDate().toString().padStart(2, '0')}`;
}
/**
 * Renders a visual indicator of last update time, including warning if outdated.
 *
 * @param {HTMLElement} container - The DOM element to render the info into.
 * @param {string | null} lastUpdatedStr - ISO date string of last update.
 */
function renderLastUpdateInfo(container: HTMLElement, lastUpdatedStr: string | null) {
    if (!lastUpdatedStr) {
        container.textContent = "Last update time is not available.";
        return;
    }

    const updatedDate = new Date(lastUpdatedStr);
    const now = new Date();
    const diffMs = now.getTime() - updatedDate.getTime();
    const diffHours = diffMs / (1000 * 60 * 60);
    const isStale = diffHours > 12;

    container.innerHTML = "";

    const icon = document.createElement("span");
    icon.style.cursor = "pointer";
    icon.innerHTML = isStale ? `<img src="${warning}" alt="Warning">` : `<img src="${allDone}" alt="OK">`;
    icon.title = isStale ? "Last update is older than 12h" : "Data up to date";

    const detail = document.createElement("div");
    detail.style.display = "none";
    detail.style.marginTop = "5px";
    detail.style.color = isStale ? "red" : "green";
    detail.textContent = `Last update: ${updatedDate.toLocaleString()}`;

    icon.addEventListener("click", () => {
        detail.style.display = detail.style.display === "none" ? "block" : "none";
    });

    container.appendChild(icon);
    container.appendChild(detail);
}




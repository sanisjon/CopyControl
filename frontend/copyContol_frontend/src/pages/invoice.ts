import type {Invoice, PrinterStateDTO} from '../utils/ClassDef.ts';
import homeIco from '../assets/copycontrollogo.png';
import {formatDate, setUpDownloadButton} from "./customer.ts";
import {API_BASE_URL} from "../config.ts";
import '../styles/invoice.css';
import '../styles/components/table.css';
import '../styles/components/printerCard.css';
import check from '../assets/check.png';
import not from '../assets/not.png';
import printerImg from '../assets/km_c368.png';
import {resolveResponse} from "../utils/statusResolver.ts";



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

    return  `
        <header> 
            <div id="logo">
                <a href="/home">
                    <img src="${homeIco}" alt="COPY CONTROL" />
                </a>
            </div>  
        </header>
           
        <ul class="invoice-details">
            <li class="invoice-header">Invoice ${invoice.invoiceNumber ?? 'N/A'}  ${invoice.customer}</li>
            <li><strong>Date of Creation:</strong> <span>${invoice.dateOfCreation ? formatDate(invoice.dateOfCreation) : 'N/A'}</span></li>
            <li><strong>Quarter/Year:</strong> <span>${invoice.quarterYear ?? 'N/A'}</span></li>
            <li><strong>Total Price:</strong> <span>${invoice.totalPrice != null ? invoice.totalPrice.toFixed(2) + ' Kč' : 'N/A'}</span></li>
            <li>
                <strong>Paid:</strong>
                <span>
                    ${invoice.isPaid === true
                ? `<img src="${check}" alt="Paid" class="status-icon"> Yes`
                : invoice.isPaid === false
                    ? `<img src="${not}" alt="Unpaid" class="status-icon"> No`
                    : 'Unknown'}
                </span>
            </li>
            <li>
                <strong>Invoice Status:</strong>
                <span>
                    ${invoice.actual === true
                ? `<img src="${check}" alt="Actual" class="status-icon"> Actual`
                : invoice.actual === false
                    ? `<img src="${not}" alt="Closed" class="status-icon"> Closed`
                    : 'Unknown'}
                </span>
            </li>
            <li>
                <strong>Has been sent:</strong>
                    <span>
                        ${invoice.sent? `<img src="${check}" alt="Yes" class="status-icon"> Yes`: 
                        !invoice.sent? `<img src="${not}" alt="Not" class="status-icon"> No`: 'Unknown'}
                    </span>
            </li>
        </ul>
        <div id = "action_container">
                <button class="download-button" data-id='${invoice.id}'>Download PDF</button>
                <button class="calculate-button" data-id='${invoice.id}'>Calculate Invoice</button>
                <button id="close-button" class="close-button disable" data-id='${invoice.id}'>Close Invoice</button> 
                <button id="send-button" class="send-button disable" data-id='${invoice.id}'> Sent mail</button>               
        </div>
        <div class="table_section" id="table_section">
        </div>
        <div id="table_info">No content found. Need to calculate invoice first.</div>
    `
}
export async function initInvoice(): Promise<void>{
    const invoiceId = getParamFromURL('id');
    if (invoiceId == null)return
    const invoice = await fetchInvoiceByID(invoiceId);
    try {
        const copies = await fetchPrinterStateCopyByInvoiceId(invoiceId);
        const closeButton = document.getElementById("close-button") as HTMLElement
        const sendButton = document.getElementById("send-button") as HTMLElement
        // Existuji kopie
        if( copies?.length !== 0 && copies) {
            renderPrintersCopies(copies);
            // Je aktualni
            if (invoice?.actual == true) {
                closeButton.classList.remove("disable")
            }else{
            // Neni aktualni
                if(!invoice?.sent)sendButton.classList.remove("disable")
            }
        // Neexistuji kopie
        }else{
            closeButton.classList.add("disable");
        }
    }catch (e){
        alert(e)
    }

    document.addEventListener("click", async (event) => {
        await setUpDownloadButton(event)
        const target = event.target as HTMLElement;

        if (target.classList.contains("calculate-button")){
            try {
                await calculateInvoice(invoiceId);
                location.reload()
            }catch (e){
                alert("Can`t calculate closed invoice")
            }
        }
        if (target.classList.contains("close-button")){
             try{
                 await CloseInvoice(invoiceId);
                 location.reload()
            }catch (e){
                alert("Can`t closed invoice"+e)
            }
        }
        if (target.classList.contains("send-button")){
            try{
                await SendInvoice(invoiceId);
                location.reload()
            }catch (e){
                alert("Can`t send invoice"+e)
            }
        }

    });
}

async function SendInvoice(invoiceId: string): Promise<void> {
    try {
        const response = await fetch(`${API_BASE_URL}/mail/${invoiceId}`, {
            method: "GET",
            credentials: 'include'
        });

        if (!response.ok) {
            const errorData = await response.json();
            throw new Error(errorData.message || "Error occurred on invoice send .");
        }

        alert("Invoice successfully send to mailServer.");
    } catch (error: any) {
        alert("Error: " + (error.message || "Unknown."));
    }
}

async function CloseInvoice(invoiceId : string):Promise<void>{
        await calculateInvoice(invoiceId)
        const response =  await fetch(`${API_BASE_URL}/facturations/close-and-reset-printers/${invoiceId}`,{
            method: 'POST',
            credentials:'include'
        })
        if (!response.ok) {
            await resolveResponse(response)
            throw Error;
        }
}
async function calculateInvoice(invoiceId : string):Promise<void>{
    const response =  await fetch(`${API_BASE_URL}/facturations/calculate-printers/${invoiceId}`,{
        method: 'POST',
        credentials:'include'
    })
    if (!response.ok) throw Error;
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
async function fetchPrinterStateCopyByInvoiceId(invoiceId:string):Promise<PrinterStateDTO[]|null>{
        const response = await fetch(`${API_BASE_URL}/invoices/copies/${invoiceId}`,{
            method: 'GET',
            headers:{'Content-Type': 'application/json',},
            credentials: 'include'
        })
    if (!response.ok) throw new Error("Fetch printers failed");
    return await response.json();

}

// Table Rende
function renderPrintersCopies(printers: PrinterStateDTO[]) {
    if (printers.length === 0) return;
    const tableInfo = document.getElementById("table_info");
    const tableSection = document.getElementById('table_section');

    if (!tableSection || !tableInfo) {
        console.error("Table section or info element not found in the DOM");
        return;
    }
    tableSection.innerHTML = "";

    for (const printer of printers) {
        const card = makePrinterCopyCard(printer);
        tableSection.appendChild(card);
    }

    tableInfo.innerHTML = ''
}


function makePrinterCopyCard(copy: PrinterStateDTO): HTMLElement{
    const container = document.createElement('div');
    container.className = 'printer_card';

    const deltaBW = copy.currentNumOfBWCopy - copy.numOfBWCopy;
    const deltaColor = copy.currentNumOfColorCopy - copy.numOfColorCopy;

    const totalBW = copy.pricePerBwCopy * deltaBW;
    const totalColor = copy.pricePerColorCopy * deltaColor;
    const totalSum = totalBW + totalColor;
    const rentSum = copy.rentPrice * 3;

    container.innerHTML=`
        <img src="${printerImg}" alt="Printer img">
        <div class="printer_info">
            <p><strong>Brand:</strong> ${copy.brand ?? 'Unknown'}</p>
            <p><strong>Model:</strong> ${copy.modelName ?? 'Unknown'}</p>
            <p><strong>SN:</strong> ${copy.serialNumber ?? 'Unknown'}</p> 
            <p><strong>Identificator:</strong> ${copy.identificationOfPrinter ?? 'Unknown'}</p>
            <p><strong>Rent price/month:</strong>${copy.rentPrice ?? 0.0 } Kč</p>
        </div>
        
        <div class="printer_data">
            <table>
                <thead>
                    <tr>
                        <th>Type</th>
                        <th>Invoiced Count</th>
                        <th>Current Count</th>
                        <th>Delta</th>
                        <th>Copy Price</th>
                        <th>Total</th>
                    </tr>
                </thead>
                <tbody>
                    <tr>
                        <td>BW</td>
                        <td>${copy.numOfBWCopy}</td>
                        <td>${copy.currentNumOfBWCopy}</td>
                        <td>${deltaBW}</td>
                        <td>${copy.pricePerBwCopy.toFixed(2)} Kč</td>
                        <td>${totalBW.toFixed(2)} Kč</td>
                    </tr>
                    <tr>
                        <td>Color</td>
                        <td>${copy.numOfColorCopy}</td>
                        <td>${copy.currentNumOfColorCopy}</td>
                        <td>${deltaColor}</td>
                        <td>${copy.pricePerColorCopy.toFixed(2)} Kč</td>
                        <td>${totalColor.toFixed(2)} Kč</td>
                    </tr>
                </tbody>
            </table>
        </div>
        <div class="sum">
            <table class="summary-table">
                <thead>
                    <tr>
                        <th></th>
                        <th>Price</th>
                    </tr>
                </thead>
                <tbody>
                    <tr>
                        <td>Rent</td>
                        <td>${rentSum.toFixed(2)}</td>
                    </tr>
                    <tr>
                        <td>Copies</td>
                        <td>${totalSum.toFixed(2)}</td>
                    </tr>
                </tbody>
            </table>
            <h3>Total: ${(totalSum+rentSum).toFixed(2)}</h3>
        </div>`

    return container;
}



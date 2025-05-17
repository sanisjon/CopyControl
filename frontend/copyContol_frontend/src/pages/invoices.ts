/*
TODO
Filtrovani dle ctvrtleti
Prokliknuti nainvoice
*/
import homeIco from '../assets/copycontrollogo.png';
import {renderInvoices, fetchAllInvoices, setUpDownloadButton, setUpOpenInvoice} from "./customer.ts";

export function render(){
    return `
    <header> 
        <div id="logo">
            <a href="/home">
                <img src="${homeIco}" alt="COPY CONTROL" />
            </a>
        </div>  
    </header>
    <h1 class="table_name">Invoices</h1>    
    <div class="table_section" id="table_section"></div>    
    <div id="table_info">No content found</div>
    `
}
 export async function initInvoices(){
    try {
        const invoices = await fetchAllInvoices()
        if (invoices && invoices.length > 0)renderInvoices(invoices)
    }catch (e) {
        alert(e)
    }
     document.addEventListener("click", async (event) => {
         await setUpDownloadButton(event)
         await setUpOpenInvoice(event)
     });
 }


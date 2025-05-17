/*
TODO
Filtrovani dle ctvrtleti
Prokliknuti nainvoice
*/
import customerIcon from "../assets/customer.svg";
import homeIco from '../assets/copycontrollogo.png';
import {renderInvoices, fetchAllInvoices, setUpDownloadButton, setUpOpenInvoice} from "./customer.ts";
import reportIcon from '../assets/bug.svg';
import printersIcon from '../assets/printers.svg';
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
        if (invoices && invoices.length > 0)renderInvoices(invoices)
    }catch (e) {
        alert(e)
    }
     document.addEventListener("click", async (event) => {
         await setUpDownloadButton(event)
         await setUpOpenInvoice(event)
     });
 }


/*TODO
Zobrazeni vsech Printers
Filtrovat neudane*/
import homeIco from "../assets/copycontrollogo.png";
import customerIcon from "../assets/customer.svg";
import invoicingIcon from "../assets/invoicing.svg";
import reportIco from "../assets/bug.svg";
import {fetchAllPrinters, renderPrinters} from "./customer.ts";

export function render():string{
    return `
        <header>
      <div id="logo">
        <a href="/home">
          <img src="${homeIco}" alt="COPY CONTROL">
              <span class="tooltip">Home</span>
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
            <a href="/reports" class="printers">
              <img src="${reportIco}" alt="Printers">
              <span class="tooltip">Service</span>
            </a>
          </li>
          <li>
            <a href="/invoices" class="invoicing">
              <img src="${invoicingIcon}" alt="Invoicing">
              <span class="tooltip">Invoicing</span>
            </a>
          </li>
        </ul>
      </nav>
    </header>
     <h1 class="table_name">Printers</h1>
     
     <div class="table_section" id="table_section"></div>
     <div id="table_info">No reports found.</div>
`
}

export async function initPrinters(){
        try {
            const printers = await  fetchAllPrinters()
            if (printers && printers.length > 0) renderPrinters(printers)
        }catch (e){
            alert(e)
        }
}
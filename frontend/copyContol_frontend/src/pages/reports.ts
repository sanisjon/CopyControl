import printersIcon from '../assets/printers.svg';
import invoicingIcon from '../assets/invoicing.svg';
import homeIco from '../assets/copycontrollogo.png';
import bin from '../assets/bin.svg';
import '../styles/components/reportCard.css';
import {Report} from "../utils/ClassDef.ts";
import {API_BASE_URL} from "../config.ts";
import customerIcon from '../assets/customer.svg';
import {resolveResponse} from "../utils/statusResolver.ts";
// import {formatDate} from "./customer.ts";

/**
 * Renders the reports page layout including navigation and report section containers.
 *
 * @returns {string} HTML string for the reports page.
 */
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
            <a href="/printers" class="printers">
              <img src="${printersIcon}" alt="Printers">
              <span class="tooltip">Printers</span>
            </a>
          </li>
          <li>
            <a href="/invoicing" class="invoicing">
              <img src="${invoicingIcon}" alt="Invoicing">
              <span class="tooltip">Invoicing</span>
            </a>
          </li>
        </ul>
      </nav>
    </header>
     <h1 class="table_name">Reports</h1>
     
     <div class="table_section" id="table_section"></div>
     <div id="table_info">No reports found.</div>
     
     
`
}

/**
 * Initializes the reports page:
 * - Fetches and renders reports.
 * - Sets up delete event listener for report items.
 *
 * @returns {Promise<void>}
 */
export async function initReports(): Promise<void>{
    await renderContent()
document.addEventListener("click", async (event) => {
    const target = (event.target as HTMLElement).closest(".delete");
    if (target) {
        const reportId = target.getAttribute("data-id");
        if (reportId) {
            try {
                const response = await fetch(`${API_BASE_URL}/report/${reportId}`,{
                    method:'DELETE',
                    credentials:'include'
                });
                if (!response.ok) {
                    alert(`Can not delete report: ${reportId}    ${response.status}.`);
                    return;
                }
                renderContent().then()
            } catch (error) {
                alert("Can not download reports.");
            }
        }
    }
})

}
/**
 * Fetches reports from the backend and renders them in the UI.
 *
 * @returns {Promise<void>}
 */
async function renderContent(): Promise<void>{
    try {
        const reports = await fetchReports();
        if (reports && reports?.length !== 0){
            renderReports(reports)
        }
    }catch (e){
        console.error(e)
    }
}
/**
 * Sends a GET request to fetch report data from the backend.
 *
 * @returns {Promise<Report[] | null>} Array of reports or null if fetch fails.
 * @throws Will throw an error if the response is not successful.
 */
async function fetchReports():Promise<Report[]|null> {
    const response = await fetch(`${API_BASE_URL}/report`, {
        method: 'GET',
        headers: {'Content-Type': 'application/json',},
        credentials: 'include'
    });

    if (!response.ok){
        await resolveResponse(response);
        throw new Error('Fetch reports failed: '+ response.status);
    }
    return await response.json();
}

/**
 * Renders a list of reports into the DOM as cards.
 *
 * @param {Report[]} reports - Array of report objects.
 */
function renderReports(reports: Report[]){
    if (reports.length === 0) return;
    const tableInfo = document.getElementById("table_info");
    const tableSection = document.getElementById('table_section');

    if (!tableSection || !tableInfo) {
        console.error("Table section or info element not found in the DOM");
        return;
    }
    tableSection.innerHTML = "";

    for (const report of reports){
        const card = makeReportCard(report);
        if(card)tableSection.appendChild(card)
    }


    tableInfo.innerHTML = ''
}

/**
 * Creates and returns a report card element for a given report.
 * Renders differently based on whether it's a user report or a mail server report.
 *
 * @param {Report} report - The report object to render.
 * @returns {HTMLElement | null} A DOM element representing the report, or null if invalid input.
 */
function makeReportCard(report: Report): HTMLElement | null {
    if(!report)return null
    const container = document.createElement('div');
    container.className = 'report_card';

    const cardMain = document.createElement('div');
    cardMain.className = 'card_content';

    const source = document.createElement('div');
    source.className = 'source';

    const deleteDiv = document.createElement("div")
    deleteDiv.className = "delete_btn"

    const content = document.createElement('div');
    content.className = 'report_content';
    const title = document.createElement('h2');
    // @ts-ignore
    title.textContent = report.customerName ?? 'Mail Server';

    const timestamp = document.createElement('span');
    timestamp.className = 'timestamp';
    timestamp.textContent = makeTimestamp(report.time) ?? 'Unknown time';

    source.appendChild(title);
    source.appendChild(timestamp);
    if (report.customerName === null) {
        // Mail server report
        const lines = report.report!=null?report.report.split(';').map(line => line.trim()).filter(line => line.length > 0):[];
        container.classList.add('mail_report')
        lines.forEach(line => {
            const p = document.createElement('p');
            p.textContent = line;
            content.appendChild(p);
        });
    } else {
        const p = document.createElement('p');
        p.textContent = report.report;
        content.appendChild(p);
        container.classList.add('user_report')
    }
    deleteDiv.innerHTML=`
    <button class="delete" data-id="${report.id}"><img src="${bin}" alt="Delete"></button>`

    cardMain.appendChild(content)
    cardMain.appendChild(deleteDiv)
    container.appendChild(source);
    container.appendChild(cardMain);

    return container;
}

/**
 * Converts an ISO timestamp string to a human-readable format.
 *
 * @param {string | null} reportTime - The time string to format.
 * @returns {string} Formatted date string or fallback message.
 */
function makeTimestamp(reportTime: string | null):string{
    if (!reportTime) {
        return  "Report time is not available.";
    }

    const reportDate = new Date(reportTime);
   return  reportDate.toLocaleString().toString()
}

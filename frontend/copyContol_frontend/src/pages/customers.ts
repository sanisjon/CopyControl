import serviceIcon from '../assets/service.svg';
import printersIcon from '../assets/printers.svg';
import invoicingIcon from '../assets/invoicing.svg';
import homeIco from '../assets/copycontrollogo.png';

export function render(): string{
    return `
    <div id="form_container" class="overlay hidden">
    </div>
    <header>
      <div id="logo">
        <a href="/home">
          <img src="${homeIco}" alt="COPY CONTROL">
        </a>
      </div>
      <nav class="navbar">
        <ul>
          <li>
            <a href="/service" class="service">
              <img src="${serviceIcon}" alt="service">
              <span class="tooltip">Service</span>
            </a>
          </li>
          <li>
            <a href="/printers" class="printers">
              <img src="${printersIcon}" alt="Printers">
              <span class="tooltip">Printers</span>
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
      <button id="logout-btn">Logout</button>
    </header>
    <h1 class="table_name">Customers</h1>
    <div id ="table_add">
      <button type="button" id="add_button">Add customer</button>
    </div>
    <main class="table_section">


      <table>
        <thead>
      <tr>
        <th>Company Name</th>
        <th>First Name</th>
        <th>Last Name</th>
        <th>ICO</th>
        <th>DIC</th>
        <th>Email</th>
        <th>Phone Number</th>
        <th>Actions</th>
      </tr>
      </thead>
        <tbody id="table_body">
        </tbody>
      </table>
      <div id="table_info">
      No customers found
    </div>
    </main>`
}
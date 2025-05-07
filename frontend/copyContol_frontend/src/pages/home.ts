
import '../styles/main.css';
import '../styles/home.css';

import logo from '../assets/copycontrollogo.png';
import customerIcon from '../assets/customer.svg';
import serviceIcon from '../assets/service.svg';
import printersIcon from '../assets/printers.svg';
import invoicingIcon from '../assets/invoicing.svg';

export function render(): HTMLElement {
    const container = document.createElement('div');
    container.id = 'page';
    container.innerHTML = `
    <header>
      <div id="username">Username</div>
      <div id="logo">
        <img src="${logo}" alt="COPY CONTROL" />
      </div>
      <button id="logout-btn">Logout</button>
    </header>
    <main>
      <div class="grid">
        <div class="grid-item service">
          <a href="#service">
            <img src="${serviceIcon}" alt="SERVICE">
          </a>
        </div>
        <div class="grid-item customers">
          <a href="/customers" data-link>
            <img src="${customerIcon}" alt="CUSTOMERS">
          </a>
        </div>
        <div class="grid-item printers">
          <a href="#administration">
            <img src="${printersIcon}" alt="PRINTERS">
          </a>
        </div>
        <div class="grid-item invoicing">
          <a href="#invoicing">
            <img src="${invoicingIcon}" alt="INVOICE">
          </a>
        </div>
      </div>
    </main>
  `;
    return container;
}

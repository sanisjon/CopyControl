
import '../styles/main.css';
import '../styles/home.css';

import logo from '../assets/copycontrollogo.png';
import customerIcon from '../assets/customer.svg';
import serviceIcon from '../assets/service.svg';
import printersIcon from '../assets/printers.svg';
import invoicingIcon from '../assets/invoicing.svg';
import {API_BASE_URL, host, port, protocol} from "../config.ts";

export function render(): string {
    return`<header>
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
}

async function fetchUsername(): Promise<string | null> {
        try {
            const response = await fetch(`${API_BASE_URL}/user/details`, {
                method: 'GET',
                credentials: 'include',
            });
            if (!response.ok) {
                if (response.status === 401) {
                    window.location.href = '/login';
                    return null;
                }
                throw new Error(`HTTP error! status: ${response.status}`);
            }


            const user = await response.json();
            return user.username || null;
        } catch (error) {
            console.error('Error fetching username:', error);
            return null;
        }
    }

export async function initUserHome(): Promise<void> {
        const usernameElement = document.getElementById('username');
        const logout = document.getElementById('logout-btn') as HTMLElement;

        if (!usernameElement) {
            console.error('Username element not found in DOM.');
            return;
        }

        const username = await fetchUsername();
        if (username) {
            usernameElement.innerText = username;
        } else {
            usernameElement.innerText = 'Guest';
        }
        logout?.addEventListener("click", () => LogOut())
    }



async function LogOut(){
    try {
        await fetch(`${protocol}://${host}:${port}/logout`,{
            method: 'POST',
            headers: {
                "Content-Type": "application/json"
            },
            credentials: 'include'
        });
        window.location.href = '/login'
    }catch (e){
        alert("Error: "+e)
    }
}

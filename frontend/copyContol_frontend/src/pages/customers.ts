
import '../styles/main.css';
import '../styles/customers.css';
import '../styles/components/navbar.css';
import '../styles/components/table.css';
import reportIcon from '../assets/bug.svg';
import printersIcon from '../assets/printers.svg';
import invoicingIcon from '../assets/invoicing.svg';
import homeIco from '../assets/copycontrollogo.png';
import {API_BASE_URL} from "../config.ts";
import {CreateCustomerForm, UpdateCustomerForm} from "../utils/form.ts";
import type {Customer}from '../utils/ClassDef.ts';

// EXPORT
/**
 * Renders the main customer management page layout including header, navigation,
 * add customer button, and customer table structure.
 *
 * @returns {string} HTML string representing the customer UI layout.
 */
export function render(): string{
    return `
    <div id="form_container" class="overlay hidden"></div>
    <header>
      <div id="logo">
        <a href="/home">
          <img src="${homeIco}" alt="COPY CONTROL">
        </a>
      </div>
      <nav class="navbar">
        <ul>
          <li>
            <a href="/reports" class="service">
              <img src="${reportIcon}" alt="service">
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
            <a href="/invoicing" class="invoicing">
              <img src="${invoicingIcon}" alt="Invoicing">
              <span class="tooltip">Invoicing</span>
            </a>
          </li>
        </ul>
      </nav>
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

/**
 * Initializes the customer view by loading customer data, setting up the
 * "Add customer" form handler, and delegating click events for update and delete actions.
 *
 * @returns {Promise<void>}
 */
export async function initCustomers(): Promise<void> {
    const formContainer = document.getElementById("form_container") as HTMLDivElement;
    const addButton = document.getElementById("add_button");

    // Načíst zákazníky
    try {
        const customers = await fetchCustomers();
        if (customers) {
            renderCustomerTable(customers);
        }
    } catch (error) {
        console.error("Error loading customers:", error);
    }

    // Přidání nového zákazníka
    addButton?.addEventListener('click', () => {
        if (formContainer) {
            formContainer.innerHTML = CreateCustomerForm();
            setupFormHandlers('create',"");
        }
    });

    // Delegace pro update & delete
    document.addEventListener("click", async (event) => {
        const target = event.target as HTMLElement;

        if (target.classList.contains("update-btn")) {
            const customerId = target.getAttribute("data-id");
            if (customerId && formContainer) {
                const customer = await fetchCustomerByID(customerId);
                if (customer) {
                    formContainer.innerHTML = UpdateCustomerForm(customer);
                    setupFormHandlers('update',customerId);
                }
            }
        }

        if (target.classList.contains("delete-btn")) {
            const customerId = target.getAttribute("data-id");
            if (customerId) {
                await deleteCustomer(customerId);
            }
        }

        const row = target.closest("tr[data-id]");
        if (row && !target.closest("button")) { // ignoruj klik na tlačítka
            const customerId = row.getAttribute("data-id");
            if (customerId) {
                window.location.href = `/customer?id=${customerId}`;
            }
        }
    });
}


/**
 * Makes an HTML element visible by removing the 'hidden' class and adding 'visible'.
 *
 * @param {HTMLElement} element - The element to show.
 */
function showElement(element: HTMLElement) {
    element.classList.remove('hidden');
    element.classList.add('visible');
}
/**
 * Hides an HTML element by adding 'hidden', removing 'visible', and clearing its content.
 *
 * @param {HTMLElement} element - The element to hide.
 */
function closeElement(element: HTMLElement) {
    element.classList.add('hidden');
    element.classList.remove('visible');
    element.innerHTML = '';
}

/**
 * Converts form input data to a JSON object. Handles nested keys (e.g. "phoneNumber.countryCode").
 *
 * @param {HTMLFormElement} form - The form element to convert.
 * @returns {Record<string, any>} The resulting JSON object.
 */
function FormToJSON(form: HTMLFormElement): Record<string, any> {
    const formData = new FormData(form);
    const jsonObject: Record<string, any> = {};

    formData.forEach((value, key) => {
        const val = value.toString().trim();
        const finalValue = val === "" ? null : val;

        if (key.includes(".")) {
            const [group, subKey] = key.split(".");
            jsonObject[group] = jsonObject[group] || {};
            jsonObject[group][subKey] = finalValue;
        } else {
            jsonObject[key] = finalValue;
        }
    });

    return jsonObject;
}


/**
 * Fetches the list of all customers from the backend API.
 *
 * @returns {Promise<Customer[] | null>} Array of customers or null on failure.
 */
async function fetchCustomers(): Promise<Customer[] | null> {
        const response = await fetch(`${API_BASE_URL}/customers`,{
            method: 'GET',
            headers:{'Content-Type': 'application/json',},
            credentials: 'include'
        });

        if (!response.ok) throw new Error("Fetch failed");
        return await response.json();
}
/**
 * Fetches a single customer by ID from the backend API.
 *
 * @param {string} id - The ID of the customer to retrieve.
 * @returns {Promise<Customer | null>} The customer object or null if not found or error.
 */
export async function fetchCustomerByID(id: string): Promise<Customer | null> {
    try {
        const response = await fetch(`${API_BASE_URL}/customers/${id}`,{
            method: 'GET',
            headers:{'Content-Type': 'application/json',},
            credentials: 'include'
        });
        if (!response.ok) throw new Error("Fetch failed");
        return await response.json();
    } catch (err) {
        console.error("Error fetching customer:", err);
        return null;
    }
}

/**
 * Validates form data fields using predefined regular expressions.
 * Aborts on first validation failure.
 *
 * @param {FormData} formData - Form data to validate.
 * @returns {boolean} True if all fields pass validation; false otherwise.
 */
function validateForm(formData: FormData): boolean {
    const regExMap: Record<string, RegExp> = {
        email: /^[^\s@]+@[^\s@]+\.[^\s@]+$/,
        ico: /^\d{8}$/,
        dic: /^CZ\d{8,10}$/,
        "phoneNumber.countryCode": /^\+?\d{1,4}$/,
        "phoneNumber.phoneNumber": /^\d{6,14}$/,
    };

    for (const [key, value] of formData.entries()) {
        const regex = regExMap[key];
        if (regex && value.toString().trim() !== "") {
            if (!validateField(value.toString(), regex, key)) {
                return false; // přeruší validaci při první chybě
            }
        }
    }

    return true; // vše prošlo
}
/**
 * Validates a single form field against a regular expression.
 * Alerts the user if validation fails.
 *
 * @param {string} value - The value to validate.
 * @param {RegExp} regex - The regular expression to test against.
 * @param {string} fieldName - The name of the field for error messaging.
 * @returns {boolean} True if the value is valid; false otherwise.
 */
function validateField(value: string, regex: RegExp, fieldName: string): boolean {
    if (!regex.test(value)) {
        alert(`Neplatný formát pro pole "${fieldName}".`);
        return false;
    }
    return true;
}

/**
 * Sends a DELETE request to the backend to remove a customer by ID.
 * Reloads the page upon success.
 *
 * @param {string} id - The ID of the customer to delete.
 * @returns {Promise<void>}
 */
async function deleteCustomer(id: string): Promise<void> {
    const response = await fetch(`${API_BASE_URL}/customers/${id}`, {
        method: 'DELETE',
        headers:{'Content-Type': 'application/json',},
        credentials: 'include'
    });
    if (!response.ok) {
        try {
            const errorData = await response.json();
            alert("Error: " + (errorData.message || "Unknown error"));
        } catch {
            alert("Error deleting customer");
        }
        return;
    }
    alert("Customer deleted successfully");
    window.location.reload();

}
/**
 * Configures event handlers for the customer form submission and closing.
 * Handles form validation and sends data to the backend via POST or PUT.
 *
 * @param {'create' | 'update'} type - The operation type.
 * @param {string} id - The customer ID (used for update).
 */
function setupFormHandlers(type: 'create' | 'update', id:string) {
    const formContainer = document.getElementById("form_container") as HTMLElement;
    const form = document.getElementById("customerForm") as HTMLFormElement;
    const closeBtn = document.getElementById("closeFormButton");

    closeBtn?.addEventListener("click", () => closeElement(formContainer));

    form?.addEventListener("submit", async (e) => {
        e.preventDefault();
        const data = FormToJSON(form);
        const formData = new FormData(form);


        // Podmínka: companyName || (firstName && lastName)
        const companyName = formData.get("companyName")?.toString().trim();
        const firstName = formData.get("firstName")?.toString().trim();
        const lastName = formData.get("lastName")?.toString().trim();

        if (!companyName && (!firstName || !lastName)) {
            alert("Vyplňte buď Company Name, nebo First Name i Last Name.");
            return;
        }

        // Regex validace
        if (!validateForm(formData)) {
            return;
        }

        try {
            const endpoint = type === 'create' ? '/customers' : `/customers/${id}`;
            const method = type === 'create' ? 'POST' : 'PUT';

            const response = await fetch(`${API_BASE_URL}${endpoint}`, {
                method,
                headers: { 'Content-Type': 'application/json' },
                credentials: "include",
                body: JSON.stringify(data),
            });


            if (!response.ok) {
                try {
                    const errData = await response.json();
                    alert("Error submitting form: " + (errData.message || "Unknown error"));
                } catch {
                    alert("Error submitting form: unknown server error");
                }
                return;
            }

            alert(type === 'create' ? "Customer registered!" : "Customer updated!");
            window.location.reload();

        } catch (err) {
            console.error(err);
        }
    });

    showElement(formContainer);
}

/**
 * Renders a list of customers into the table body.
 * Shows a warning if no customers are present.
 *
 * @param {Customer[]} customers - The list of customers to render.
 */
function renderCustomerTable(customers: Customer[]): void {
    const tbody = document.getElementById("table_body");
    const tableInfo = document.getElementById("table_info");

    if (!tbody || !tableInfo) {
        console.error("Table body or info element not found in the DOM");
        return;
    }


    if (customers.length === 0) {
        console.warn("Customers are empty")
        return;
    }

    tbody.innerHTML = "";

    tableInfo.textContent = "";

    tbody.innerHTML = customers.map(makeCustomerRow).join("");
}
/**
 * Generates a table row HTML string for a single customer entry.
 *
 * @param {Customer} customer - The customer data to render.
 * @returns {string} HTML string for the customer's table row.
 */
function makeCustomerRow(customer: Customer): string {
    return `
                <tr data-id="${customer.id}">
                    <td>${customer.companyName ?? ""}</td>
                    <td>${customer.firstName ?? ""}</td>
                    <td>${customer.lastName ?? ""}</td>
                    <td>${customer.ico ?? ""}</td>
                    <td>${customer.dic ?? ""}</td>
                    <td>${customer.email}</td>
                    <td>+${customer.phoneNumber.countryCode} ${customer.phoneNumber.phoneNumber}</td>
                    <td>
                        <button class="delete-btn" data-id="${customer.id}">Delete</button>
                        <button class="update-btn" data-id ="${customer.id}">Update</button>
                    </td>
                </tr>
            `;
}
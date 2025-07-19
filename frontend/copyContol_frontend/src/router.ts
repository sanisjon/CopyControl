import { render as renderHome, initUserHome} from './pages/home';
import { render as renderLogin, initLoginForm } from './pages/login';
import {render as renderCustomers, initCustomers}from'./pages/customers.ts';
import{render as renderCustomerPage, initCustomer }from './pages/customer.ts'
import{render as renderInvoice, initInvoice} from './pages/invoice.ts'
import{render as renderReports, initReports} from './pages/reports.ts'
import{render as renderInvoicing, initInvoices} from './pages/invoices.ts'
import {render as renderPrinters, initPrinters} from "./pages/printers.ts"
import {API_BASE_URL} from "./config.ts";

/**
 * Interface representing a single route configuration.
 * Each route must have a `render` method and may include an optional `init` function.
 */
interface Route {
    render: () => Promise<string> | string
    init?: () => void;
}

/**
 * Application route definitions.
 * Maps each path to its corresponding render and initialization logic.
 */
const routes: Record<string, Route> = {
    '/': {
        render: renderHome,
        init: initUserHome
    },
    '/home': {
        render: renderHome,
        init: initUserHome
    },
    '/login': {
        render: renderLogin,
        init: initLoginForm
    },
    '/customers': {
        render: renderCustomers,
        init: initCustomers
    },
    '/customer':{
        render: renderCustomerPage,
        init: initCustomer
    },
    '/invoice':{render: renderInvoice,
        init:initInvoice
    },
    '/reports':{
        render: renderReports,
            init: initReports
    },
    '/invoicing':{
        render: renderInvoicing,
        init: initInvoices
    },
    '/printers':{
        render: renderPrinters,
        init: initPrinters
    }
};

/**
 * Main router function that handles rendering views and initializing their logic.
 * - Matches the current path to the defined routes.
 * - Calls the corresponding `render` function.
 * - Executes the optional `init` function if available.
 * - Verifies login status for non-login routes.
 *
 * @returns {Promise<void>}
 */
export async function router(): Promise<void> {
    const app = document.getElementById('app');
    const path = window.location.pathname;
    let route = routes[path];

    if (!route) {
        route = { render: notFound };
    }

    if(path != '/login'){
        await isLogin()
    }

    const result = await route.render()
    if (app) app.innerHTML = result;

    if (route.init) {
        try {
            route.init();
        } catch (error) {
            console.error(`Error during init function for route "${path}":`, error);
        }
    }
}



/**
 * Fallback render function for undefined routes.
 *
 * @returns {string} HTML string representing a 404 page.
 */
function notFound(): string {
    return `<h1>404 - Stránka nenalezena</h1>`;
}
/**
 * Checks whether the current user is authenticated.
 * If the request to `/user/details` returns 401, the user is redirected to the login page.
 *
 * @returns {Promise<void>}
 */
async function isLogin(): Promise<void> {
    try {
        const response = await fetch(`${API_BASE_URL}/user/details`, {
            method: 'GET',
            credentials: 'include',
        });
        if (response.status == 401){
            window.location.href = '/login';
            return;
        }
    } catch (error) {
        console.error('Error fetching username:', error);
        window.location.href = '/login';
        return;
    }
}

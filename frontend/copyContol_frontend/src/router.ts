import { render as renderHome, initUserHome} from './pages/home';
import { render as renderLogin, initLoginForm } from './pages/login';
import {render as renderCustomers, initCustomers}from'./pages/customers.ts';
import{render as renderCustomerPage, initCustomer }from './pages/customer.ts'

interface Route {
    render: () => Promise<string> | string
    init?: () => void;
}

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
    }



};

export async function router() {
    const app = document.getElementById('app');
    const path = window.location.pathname;
    let route = routes[path];

    if (!route) {
        route = { render: notFound };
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



function notFound(): string {
    return `<h1>404 - Stránka nenalezena</h1>`;
}

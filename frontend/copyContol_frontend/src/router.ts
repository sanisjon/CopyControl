import { render as renderHome, initUserHome} from './pages/home';
import { render as renderLogin, initLoginForm } from './pages/login';
import {render as renderCustomers, initCustomers}from'./pages/customers.ts';
import{render as renderCustomerPage, initCustomer }from './pages/customer.ts'
import{render as renderInvoice, initInvoice} from './pages/invoice.ts'
import {API_BASE_URL} from "./config.ts";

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
    },
    '/invoice':{render: renderInvoice,
        init:initInvoice
    }


};

export async function router() {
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



function notFound(): string {
    return `<h1>404 - Stránka nenalezena</h1>`;
}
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

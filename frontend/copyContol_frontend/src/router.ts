import { render as renderHome } from './pages/home';
// import { render as renderCustomers } from './pages/customers';
// import { render as renderLogin } from './pages/login';

const routes: Record<string, () => string | HTMLElement> = {
    '/': renderHome,
    // '/customers': renderCustomers,
    // '/login': renderLogin,
};

export function router() {
    const path = window.location.pathname;
    const view = routes[path] || notFound;
    const app = document.getElementById('app');
    if (app) {
        const result = view();
        app.innerHTML = '';
        if (typeof result === 'string') {
            app.innerHTML = result;
        } else {
            app.appendChild(result);
        }
    }
}

function notFound(): string {
    return `<h1>404 - Stránka nenalezena</h1>`;
}

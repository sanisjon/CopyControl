import { render as renderHome, initUserHome} from './pages/home';
import { render as renderLogin, initLoginForm } from './pages/login';

interface Route {
    render: () => string | HTMLElement;
    init?: () => void;
}

const routes: Record<string, Route> = {
    '/': {
        render: renderLogin,
        init: initLoginForm
    },
    '/home': {
        render: renderHome,
        init: initUserHome
    },
    '/login': {
        render: renderLogin,
        init: initLoginForm
    }
};

export function router() {
    const path = window.location.pathname;
    const route = routes[path] || { render: notFound };

    const app = document.getElementById('app');
    if (app) {
        const result = route.render();
        app.innerHTML = '';
        if (typeof result === 'string') {
            app.innerHTML = result;
        } else {
            app.appendChild(result);
        }

        if (route.init) {
            try {
               route.init()
            } catch (error) {
                console.error(`Error during init function for route "${path}":`, error);
            }
        }
    }
}

function notFound(): string {
    return `<h1>404 - Stránka nenalezena</h1>`;
}

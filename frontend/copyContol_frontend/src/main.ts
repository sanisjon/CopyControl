import { router } from './router';
import './styles/main.css';

/**
 * Handles navigation through internal links using the History API.
 * Intercepts click events on elements with the `[data-link]` attribute,
 * prevents default behavior, and navigates to the given route.
 *
 * @param {Event} event - The DOM click event.
 */
function navigate(event: Event) {
    const target = event.target as HTMLElement;
    if (target.matches('[data-link]')) {
        event.preventDefault();
        const href = (target as HTMLAnchorElement).getAttribute('href');
        if (href) {
            history.pushState(null, '', href);
            router().then();
        }
    }
}

window.addEventListener('popstate', router);
document.addEventListener('DOMContentLoaded', () => {
    document.body.addEventListener('click', navigate);
    router();
});

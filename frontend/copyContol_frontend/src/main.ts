import { router } from './router';

function navigate(event: Event) {
    const target = event.target as HTMLElement;
    if (target.matches('[data-link]')) {
        event.preventDefault();
        const href = (target as HTMLAnchorElement).getAttribute('href');
        if (href) {
            history.pushState(null, '', href);
            router();
        }
    }
}

window.addEventListener('popstate', router);
document.addEventListener('DOMContentLoaded', () => {
    document.body.addEventListener('click', navigate);
    router();
});

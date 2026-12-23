document.addEventListener('DOMContentLoaded', () => {
    const toggle = document.querySelector('.nav-toggle');
    const menu = document.querySelector('.nav-menu');
    const setMenu = open => {
        menu.classList.toggle('open', open);
        toggle.setAttribute('aria-expanded', String(open));
        toggle.textContent = open ? 'סגירה' : 'תפריט';
    };
    toggle.addEventListener('click', () => setMenu(!menu.classList.contains('open')));
    document.addEventListener('keydown', event => {
        if (event.key === 'Escape' && menu.classList.contains('open')) {
            setMenu(false);
            toggle.focus();
        }
    });

    menu.querySelectorAll('a').forEach(link => {
        const path = new URL(link.href).pathname;
        const here = location.pathname;
        if (path === here || (path !== '/' && here.startsWith(path + '/'))) {
            link.setAttribute('aria-current', 'page');
        }
    });

    document.querySelectorAll('form[data-busy]').forEach(form => {
        form.addEventListener('submit', () => {
            const button = form.querySelector('button[type="submit"]');
            button.disabled = true;
            button.textContent = form.dataset.busy;
        });
    });

    // A missing product photo leaves the dark plate showing instead of a broken icon.
    document.querySelectorAll('.product-image img').forEach(img => {
        const hide = () => { img.style.visibility = 'hidden'; };
        if (img.complete && img.naturalWidth === 0) hide();
        img.addEventListener('error', hide);
    });
});

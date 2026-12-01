const isOutside = (dialog, e) => {
    const r = dialog.getBoundingClientRect();
    return e.clientX < r.left || e.clientX > r.right ||
        e.clientY < r.top  || e.clientY > r.bottom;
};

const openDialog = (id, e) => {
    const d = document.getElementById(id);
    if (!d) return null;
    e.preventDefault();
    return d;
};

let pressedOutside = false;
document.addEventListener('mousedown', e => {
    pressedOutside = e.target instanceof HTMLDialogElement && isOutside(e.target, e);
});

function fillBookDialog(dialog, link) {
    dialog.querySelectorAll('[data-field]').forEach(el => {
        el.textContent = (link.dataset[el.dataset.field] || '').trim();
    });
    dialog.querySelectorAll('[data-row]').forEach(row => {
        const value = (link.dataset[row.dataset.row] || '').trim();
        row.hidden = !value;
    });
}

document.addEventListener('click', e => {
    const closeBtn = e.target.closest('[data-close-dialog]');
    if (closeBtn) {
        closeBtn.closest('dialog')?.close();
        return;
    }
    if (e.target instanceof HTMLDialogElement) {
        if (pressedOutside && isOutside(e.target, e)) e.target.close();
        pressedOutside = false;
        return;
    }
    if (e.target.closest('[data-open-login]')) {
        openDialog('loginDialog', e)?.showModal();
        return;
    }
    const bookLink = e.target.closest('[data-book-details]');
    if (bookLink) {
        const d = openDialog('bookDialog', e);
        if (!d) return;
        fillBookDialog(d, bookLink);
        d.showModal();
    }
    if (e.target.closest('[data-open-profile]')) {
        const d = openDialog('profileDialog', e);
        if (d) {
            d.querySelector('form')?.reset();
            d.showModal();
        }
        return;
    }
});

document.addEventListener('submit', e => {
    const msg = e.target.dataset?.confirm;
    if (msg && !confirm(msg)) e.preventDefault();
});

document.addEventListener('DOMContentLoaded', () => {
    const d = document.getElementById('loginDialog');
    if (d && (d.querySelector('[data-login-error]') ||
        document.querySelector('[data-auto-open-login]'))) {
        d.showModal();
    }
});
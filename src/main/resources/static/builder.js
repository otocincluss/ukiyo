const pieces = document.querySelector('fieldset');
const nameField = document.querySelector('#name');
const group = document.querySelector('#group');
const shape = document.querySelector('#shape');
const cord = document.querySelector('#cord');

function showOptions() {
    const selected = pieces.querySelector('input:checked');
    const type = selected.value;
    const largeBase = type === 'pendant' || type === 'brooch';

    nameField.textContent = selected.closest('label').textContent.trim();
    group.textContent = largeBase ? 'Large base' : 'Small base';
    shape.textContent = largeBase ? 'Choice of shapes' : 'Round only';
    cord.hidden = type !== 'pendant';
}

pieces.addEventListener('change', showOptions);
showOptions();

// Під час відкриття HTML з диска сервер недоступний.
const check = document.querySelector('#check');
const statusText = document.querySelector('#status');
const button = check.querySelector('button');
if (location.protocol === 'file:') {
    button.hidden = true;
    statusText.textContent = 'Offline preview';
} else {
    button.addEventListener('click', async () => {
        button.disabled = true;
        statusText.textContent = 'Checking…';
        try {
            const response = await fetch('/api/check', {cache: 'no-store'});
            statusText.textContent = response.ok && await response.text() === 'MySQL connected'
                ? 'MySQL connected' : 'MySQL unavailable';
        } catch {
            statusText.textContent = 'Local server unavailable';
        } finally {
            button.disabled = false;
        }
    });
}

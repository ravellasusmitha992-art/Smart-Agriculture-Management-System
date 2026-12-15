(() => {
    const form = document.querySelector('#insight-form');
    const kind = document.querySelector('#insight-kind');
    const from = document.querySelector('#insight-from');
    const to = document.querySelector('#insight-to');
    const status = document.querySelector('#insight-status');
    const result = document.querySelector('#insight-result');
    const today = new Date();
    const dateString = d => `${d.getFullYear()}-${String(d.getMonth()+1).padStart(2,'0')}-${String(d.getDate()).padStart(2,'0')}`;
    to.value = dateString(today);
    from.value = dateString(new Date(today.getFullYear(), today.getMonth(), 1));
    function render(value) {
        if (Array.isArray(value)) {
            const list = document.createElement('ul');
            for (const entry of value) { const item = document.createElement('li'); item.append(render(entry)); list.append(item); }
            if (!value.length) list.textContent = 'No records';
            return list;
        }
        if (value !== null && typeof value === 'object') {
            const dl = document.createElement('dl');
            for (const [key, entry] of Object.entries(value)) {
                const dt = document.createElement('dt'); dt.textContent = key.replace(/([A-Z])/g, ' $1');
                const dd = document.createElement('dd'); dd.append(render(entry)); dl.append(dt, dd);
            }
            return dl;
        }
        return document.createTextNode(value === null ? 'Not available' : String(value));
    }
    let current = 0;
    form.addEventListener('submit', async event => {
        event.preventDefault();
        const sequence = ++current;
        result.replaceChildren();
        const dated = kind.selectedOptions[0].dataset.dated === 'true';
        if (dated && from.value > to.value) { status.textContent = 'Start date must precede end date.'; return; }
        status.textContent = 'Loading report';
        const query = dated ? '?' + new URLSearchParams({from:from.value,to:to.value}) : '';
        try {
            const response = await fetch('api/insights/' + kind.value + query, {headers:{Accept:'application/json'}});
            if (!response.ok || !response.headers.get('content-type')?.includes('application/json')) throw new Error('Unable to load report. Check dates or sign in again.');
            const data = await response.json();
            if (sequence !== current) return;
            result.append(render(data)); status.textContent = 'Report ready';
        } catch (error) { if (sequence === current) status.textContent = error.message; }
    });
})();

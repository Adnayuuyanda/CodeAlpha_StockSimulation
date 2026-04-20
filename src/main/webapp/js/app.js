
(function simulateLivePrices() {
    const priceEls = document.querySelectorAll('[data-live-price]');
    if (!priceEls.length) return;

    setInterval(() => {
        priceEls.forEach(el => {
            const base   = parseFloat(el.dataset.livePrice);
            const delta  = (Math.random() - 0.5) * base * 0.002; // ±0.2% tick
            const newVal = base + delta;
            const prev   = parseFloat(el.dataset.prev || base);
            el.textContent = 'R ' + formatNumber(newVal);
            el.style.color = newVal >= prev ? 'var(--up)' : 'var(--down)';
            el.dataset.livePrice = newVal;
            el.dataset.prev = newVal;
        });
    }, 3000);
})();


const searchInput = document.getElementById('stockSearch');
if (searchInput) {
    searchInput.addEventListener('input', function () {
        const q = this.value.toLowerCase();
        document.querySelectorAll('tbody.market-rows tr').forEach(row => {
            const text = row.textContent.toLowerCase();
            row.style.display = text.includes(q) ? '' : 'none';
        });
    });
}


const qtyInput   = document.getElementById('qtyInput');
const priceEl    = document.getElementById('stockPrice');
const costEl     = document.getElementById('costPreview');
const actionSel  = document.getElementById('actionSelect');

if (qtyInput && priceEl && costEl) {
    function updateCostPreview() {
        const qty   = parseInt(qtyInput.value) || 0;
        const price = parseFloat(priceEl.dataset.price) || 0;
        const total = qty * price;
        const label = actionSel ? actionSel.value : 'BUY';
        costEl.innerHTML =
            `<strong>R ${formatNumber(total)}</strong> &nbsp;·&nbsp; ` +
            `${qty} share${qty !== 1 ? 's' : ''} × R ${formatNumber(price)} &nbsp;·&nbsp; ` +
            `<span style="color:var(--muted)">${label} order</span>`;
    }
    qtyInput.addEventListener('input', updateCostPreview);
    if (actionSel) actionSel.addEventListener('change', updateCostPreview);
    updateCostPreview();
}


const tradeForm = document.getElementById('tradeForm');
if (tradeForm) {
    tradeForm.addEventListener('submit', function (e) {
        const qty    = parseInt(qtyInput ? qtyInput.value : 0);
        const price  = parseFloat(priceEl ? priceEl.dataset.price : 0);
        const action = actionSel ? actionSel.value : 'BUY';
        const ticker = document.getElementById('stockTicker') ? document.getElementById('stockTicker').textContent : '';
        if (qty < 1) { e.preventDefault(); alert('Please enter a valid quantity.'); return; }
        const ok = confirm(
            `Confirm ${action} Order\n\n` +
            `Stock:    ${ticker}\n` +
            `Quantity: ${qty} shares\n` +
            `Price:    R ${formatNumber(price)}\n` +
            `Total:    R ${formatNumber(qty * price)}\n\n` +
            'Proceed?'
        );
        if (!ok) e.preventDefault();
    });
}


const sectorSel = document.getElementById('sectorFilter');
if (sectorSel) {
    sectorSel.addEventListener('change', function () {
        const url = new URL(window.location.href);
        url.searchParams.set('sector', this.value);
        window.location.href = url.toString();
    });
}


function formatNumber(n) {
    return n.toLocaleString('en-ZA', { minimumFractionDigits: 2, maximumFractionDigits: 2 });
}


document.querySelectorAll('.alert').forEach(el => {
    setTimeout(() => { el.style.transition = 'opacity 0.5s'; el.style.opacity = '0'; }, 5000);
});

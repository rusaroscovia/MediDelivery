document.addEventListener('DOMContentLoaded', function () {

    initQuantityControls();
    initOrderSummary();
    initAlertDismiss();
    initPaymentOptionHighlight();
    initMedicineCardSelection();

});

function initQuantityControls() {
    document.querySelectorAll('.qty-input').forEach(function (input) {
        input.addEventListener('change', function () {
            var value = parseInt(this.value) || 0;
            if (value < 0) this.value = 0;
            if (value > 100) this.value = 100;
            updateOrderSummary();
            highlightSelectedCard(this);
        });
    });
}

function highlightSelectedCard(input) {
    var card = input.closest('.medicine-select-card');
    if (!card) return;
    var qty = parseInt(input.value) || 0;
    if (qty > 0) {
        card.classList.add('selected');
    } else {
        card.classList.remove('selected');
    }
}

function initMedicineCardSelection() {
    document.querySelectorAll('.medicine-select-card').forEach(function (card) {
        var input = card.querySelector('.qty-input');
        if (input && parseInt(input.value) > 0) {
            card.classList.add('selected');
        }
    });
}

function updateOrderSummary() {
    var total = 0;
    document.querySelectorAll('.medicine-select-card').forEach(function (card) {
        var qtyInput = card.querySelector('.qty-input');
        var priceEl = card.querySelector('strong[data-price]');
        if (!qtyInput || !priceEl) return;
        var qty = parseInt(qtyInput.value) || 0;
        var price = parseFloat(priceEl.getAttribute('data-price')) || 0;
        total += qty * price;
    });

    var summaryEl = document.getElementById('order-total');
    if (summaryEl) {
        summaryEl.textContent = 'RWF ' + total.toLocaleString('en-RW', { minimumFractionDigits: 0 });
    }
}

function initAlertDismiss() {
    document.querySelectorAll('.alert').forEach(function (alert) {
        setTimeout(function () {
            alert.style.transition = 'opacity 0.5s ease';
            alert.style.opacity = '0';
            setTimeout(function () {
                alert.style.display = 'none';
            }, 500);
        }, 5000);
    });
}

function initPaymentOptionHighlight() {
    document.querySelectorAll('.payment-option input[type="radio"]').forEach(function (radio) {
        radio.addEventListener('change', function () {
            document.querySelectorAll('.payment-option').forEach(function (opt) {
                opt.classList.remove('selected');
            });
            if (this.checked) {
                this.closest('.payment-option').classList.add('selected');
            }
        });
    });
}

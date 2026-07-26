// 1. Prevent clicking inside interactive controls from redirecting to product detail
function handleRowClick(event, url) {
    const interactiveElements = ['INPUT', 'BUTTON', 'A', 'SVG', 'PATH'];
    if (!interactiveElements.includes(event.target.tagName)) {
        window.location.href = url;
    }
}

// 2. Toggle Select All Checkbox
function toggleSelectAll(selectAllCheckbox) {
    const checkboxes = document.querySelectorAll('.item-checkbox');
    checkboxes.forEach(cb => cb.checked = selectAllCheckbox.checked);
    updateCartTotals();
}

// 3. Recalculate totals dynamically
function updateCartTotals() {
    const checkboxes = document.querySelectorAll('.item-checkbox');
    const selectAllBox = document.getElementById('select-all');
    const checkoutBtn = document.getElementById('checkout-btn');
    const shippingDisplay = document.getElementById('shipping-display');

    // Read base shipping fee from the element
    const baseShippingFee = shippingDisplay ? (parseFloat(shippingDisplay.getAttribute('data-shipping')) || 0.00) : 0.00;

    let subtotal = 0;
    let selectedCount = 0;
    let allChecked = checkboxes.length > 0;

    checkboxes.forEach(cb => {
        if (cb.checked) {
            const price = parseFloat(cb.getAttribute('data-price')) || 0;
            const quantity = parseInt(cb.getAttribute('data-quantity')) || 0;
            subtotal += price * quantity;
            selectedCount++;
        } else {
            allChecked = false;
        }
    });

    // Sync "Select All" status
    if (selectAllBox) {
        selectAllBox.checked = allChecked && checkboxes.length > 0;
    }

    // Apply shipping fee ONLY if at least 1 item is selected
    const currentShippingFee = selectedCount > 0 ? baseShippingFee : 0.00;
    const total = selectedCount > 0 ? (subtotal + currentShippingFee) : 0.00;

    // Update DOM elements safely
    const selectedCountEl = document.getElementById('selected-count');
    if (selectedCountEl) selectedCountEl.innerText = selectedCount;

    const subtotalDisplayEl = document.getElementById('subtotal-display');
    if (subtotalDisplayEl) subtotalDisplayEl.innerText = 'RM ' + subtotal.toFixed(2);

    if (shippingDisplay) {
        shippingDisplay.innerText = 'RM ' + currentShippingFee.toFixed(2);
    }

    const totalDisplayEl = document.getElementById('total-display');
    if (totalDisplayEl) totalDisplayEl.innerText = 'RM ' + total.toFixed(2);

    // Enable or Disable Checkout Button
    if (checkoutBtn) {
        if (selectedCount > 0) {
            checkoutBtn.disabled = false;
            checkoutBtn.style.opacity = '1';
            checkoutBtn.style.cursor = 'pointer';
        } else {
            checkoutBtn.disabled = true;
            checkoutBtn.style.opacity = '0.5';
            checkoutBtn.style.cursor = 'not-allowed';
        }
    }
}

// Run calculation on page load in case browser restored checked state
document.addEventListener('DOMContentLoaded', updateCartTotals);

async function changeQuantity(productId, delta) {
    const qtySpan = document.getElementById(`qty-${productId}`);
    const currentQty = parseInt(qtySpan.textContent) || 1;
    const newQuantity = currentQty + delta;

    // Prompt confirmation if quantity drops to 0 or lower
    if (newQuantity <= 0) {
        if (!confirm("Do you want to remove this item from your cart?")) {
            return;
        }
    }

    try {
        const formData = new URLSearchParams();
        formData.append("productId", productId);
        formData.append("quantity", newQuantity);

        const response = await fetch('/api/carts/update', {
            method: "POST",
            headers: { "Content-Type": "application/x-www-form-urlencoded" },
            body: formData
        });

        if (!response.ok) throw new Error("Failed to update item quantity");

        const data = await response.json();

        // If item was removed, reload page
        if (data.newQuantity <= 0) {
            window.location.reload();
            return;
        }

        // 1. Update quantity display
        qtySpan.textContent = data.newQuantity;

        // 2. Update checkbox data-quantity attribute for totals calculation
        const checkbox = document.querySelector(`input.item-checkbox[value="${productId}"]`);
        if (checkbox) {
            checkbox.setAttribute('data-quantity', data.newQuantity);
        }

        // 3. Update row subtotal display
        const subtotalCell = document.getElementById(`subtotal-${productId}`);
        if (subtotalCell && data.itemSubtotal !== undefined) {
            subtotalCell.textContent = 'RM ' + parseFloat(data.itemSubtotal).toFixed(2);
        }

        // 4. Recalculate summary totals (subtotal, shipping, total)
        updateCartTotals();

    } catch (error) {
        console.error(error);
        alert("An error occurred while updating the item quantity.");
    }
}

async function deleteCartItem(productId) {
    if (!confirm('Remove this item from your cart?')) return;

    try {
        const response = await fetch(`/api/carts/delete?productId=${productId}`, {
            method: 'DELETE'
        });

        if (!response.ok) throw new Error('Failed to delete item');

        // Reload to update the cart state and totals
        window.location.reload();
    } catch (error) {
        console.error(error);
        alert('Could not remove item from cart.')
    }
}
// add to cart
/*
async function addToCart(productId) {
    try {
        const formData = new URLSearchParams();
        formData.append("productId", productId);
        formData.append("quantity", 1);

        const response = await fetch('/api/carts/add', {
            method: 'POST',
            headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
            body: formData
        });

        if (!response.ok) throw new Error('Failed to add item');

        const data = await response.json();

        // Update cart badge in header
        const cartBadge = document.getElementById('cart-count');
        if (cartBadge && data.cartCount !== undefined) {
            cartBadge.textContent = data.cartCount;
            cartBadge.style.display = data.cartCount > 0 ? '' : 'none';
        }

        alert('Item added to cart!');
    } catch (error) {
        console.error(error);
        alert('Could not add item to cart.');
    }
}

// status message
document.addEventListener("DOMContentLoaded", () => {
    const alerts = document.querySelectorAll('.toast-alert');

    alerts.forEach(alert => {
        // Wait 3 seconds while staying visible
        setTimeout(() => {
            // Add class to start 3-second fade in place
            alert.classList.add('fade-out');

            // Remove element from DOM once the animation finishes
            alert.addEventListener('animationend', () => {
                alert.remove();
            });
        }, 2000);
    });
});
*/

// Helper to apply the fade-out animation and removal
function triggerToastFade(toastElement) {
    setTimeout(() => {
        toastElement.classList.add('fade-out');
        toastElement.addEventListener('animationend', () => {
            toastElement.remove();
        });
    }, 2000);
}

// Custom Toast Message Trigger
function showToast(message, isError = false) {
    const toast = document.createElement('div');
    toast.className = `toast-alert ${isError ? 'danger-alert' : 'success-alert'}`;
    toast.style.color = isError ? 'red' : 'green';
    toast.textContent = message;

    // Insert toast at top of the page before .container
    const container = document.querySelector('.container') || document.body;
    container.parentNode.insertBefore(toast, container);

    // Run fade-out timer
    triggerToastFade(toast);
}

// Add to Cart
async function addToCart(productId) {
    try {
        const formData = new URLSearchParams();
        formData.append("productId", productId);
        formData.append("quantity", 1);

        const response = await fetch('/api/carts/add', {
            method: 'POST',
            headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
            body: formData
        });

        if (!response.ok) throw new Error('Failed to add item');

        const data = await response.json();

        // Update cart badge in header
        const cartBadge = document.getElementById('cart-count');
        if (cartBadge && data.cartCount !== undefined) {
            cartBadge.textContent = data.cartCount;
            cartBadge.style.display = data.cartCount > 0 ? '' : 'none';
        }

        // Show custom success toast
        showToast('Item added to cart successfully!');

    } catch (error) {
        console.error(error);
        showToast('Could not add item to cart.', true);
    }
}

// Auto-fade any static alerts (e.g. orderPlaced message from Thymeleaf) on load
document.addEventListener("DOMContentLoaded", () => {
    const alerts = document.querySelectorAll('.toast-alert');
    alerts.forEach(triggerToastFade);
});
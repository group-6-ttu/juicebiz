/**
 * Cart stored in localStorage so it survives refresh. Key: 'juicebiz_cart'.
 * Each item: { juiceFlavorId, juiceFlavorName, containerTypeId, containerTypeName, unitPrice, quantity }
 */
const CART_KEY = 'juicebiz_cart';

function cartGet() {
    try {
        const raw = localStorage.getItem(CART_KEY);
        return raw ? JSON.parse(raw) : [];
    } catch (e) {
        return [];
    }
}

function cartSave(items) {
    localStorage.setItem(CART_KEY, JSON.stringify(items));
}

function cartAdd(item) {
    const items = cartGet();
    const same = items.find(i => i.juiceFlavorId === item.juiceFlavorId && i.containerTypeId === item.containerTypeId);
    if (same) same.quantity += item.quantity;
    else items.push({ ...item });
    cartSave(items);
}

function cartRemove(index) {
    const items = cartGet();
    items.splice(index, 1);
    cartSave(items);
}

function cartClear() {
    cartSave([]);
}

/** Convert cart to API order items shape: [{ juiceFlavorId, containerTypeId, quantity }] */
function cartToOrderItems() {
    return cartGet().map(i => ({ juiceFlavorId: i.juiceFlavorId, containerTypeId: i.containerTypeId, quantity: i.quantity }));
}

function cartTotal() {
    return cartGet().reduce((sum, i) => sum + i.unitPrice * i.quantity, 0);
}

/** Update cart display (cart items list, total, count in nav). Call after add/remove/load. */
function renderCart() {
    const items = cartGet();
    const countEl = document.getElementById('cartCount');
    const itemsEl = document.getElementById('cartItems');
    const totalEl = document.getElementById('cartTotal');
    const checkoutBtn = document.getElementById('goToCheckout');
    if (countEl) countEl.textContent = items.reduce((n, i) => n + i.quantity, 0);
    if (totalEl) totalEl.textContent = cartTotal().toFixed(2);
    if (checkoutBtn) checkoutBtn.disabled = items.length === 0;
    if (itemsEl) {
        if (items.length === 0) {
            itemsEl.innerHTML = '<p class="muted">Cart is empty. Add items above.</p>';
        } else {
            itemsEl.innerHTML = '<table><tr><th>Flavor</th><th>Size</th><th>Qty</th><th>Price</th><th></th></tr>' +
                items.map((i, idx) => `<tr><td>${i.juiceFlavorName}</td><td>${i.containerTypeName}</td><td>${i.quantity}</td><td>GHS ${(i.unitPrice * i.quantity).toFixed(2)}</td><td><button type="button" class="btn btn-secondary" onclick="cartRemove(${idx}); renderCart();">Remove</button></td></tr>`).join('') +
                '</table>';
        }
    }
}

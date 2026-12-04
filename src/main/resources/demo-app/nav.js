// Adds the same top bar to every page.
(function () {
  const links = [
    ['shop.html', 'Shop'], ['forms.html', 'Forms'], ['locators.html', 'Locators'],
    ['waits.html', 'Waits'], ['windows.html', 'Alerts & windows'], ['interactions.html', 'Mouse & keyboard'],
    ['files.html', 'Files'], ['flaky.html', 'Flaky'], ['console.html', 'Console & network'],
  ];
  const header = document.createElement('header');
  header.className = 'topbar';
  header.innerHTML = '<a class="brand" href="index.html">Click<span>Shop</span></a><nav>' +
    links.map(([href, text]) => `<a href="${href}">${text}</a>`).join('') + '</nav>' +
    '<a href="cart.html" aria-label="Cart">Cart <span id="cart-count" class="badge">0</span></a>';
  document.body.prepend(header);
  window.cart = {
    items() { return JSON.parse(sessionStorage.getItem('cart') || '[]'); },
    save(items) { sessionStorage.setItem('cart', JSON.stringify(items)); this.render(); },
    add(p) { const i = this.items(); i.push(p); this.save(i); },
    remove(id) { const i = this.items(); const at = i.findIndex(p => p.id === id); if (at >= 0) i.splice(at, 1); this.save(i); },
    clear() { this.save([]); },
    render() { document.getElementById('cart-count').textContent = this.items().length; },
  };
  window.cart.render();
})();

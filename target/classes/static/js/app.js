const API = '';

// Tab navigation
document.querySelectorAll('.nav-btn').forEach(btn => {
    btn.addEventListener('click', () => {
        document.querySelectorAll('.nav-btn').forEach(b => b.classList.remove('active'));
        document.querySelectorAll('.tab-content').forEach(t => t.classList.remove('active'));
        btn.classList.add('active');
        document.getElementById(btn.dataset.tab).classList.add('active');

        if (btn.dataset.tab === 'categories') loadCategories();
        if (btn.dataset.tab === 'products') loadProducts();
        if (btn.dataset.tab === 'attributes') loadAttributes();
    });
});

// Toast
function showToast(msg, type = 'success') {
    const toast = document.getElementById('toast');
    toast.textContent = msg;
    toast.className = 'toast show ' + type;
    setTimeout(() => toast.className = 'toast', 3000);
}

// ============ SEARCH ============
const searchInput = document.getElementById('searchInput');
const suggestionsDiv = document.getElementById('suggestions');
let debounceTimer;

searchInput.addEventListener('input', () => {
    clearTimeout(debounceTimer);
    const q = searchInput.value.trim();
    if (q.length < 2) {
        suggestionsDiv.classList.remove('show');
        return;
    }
    debounceTimer = setTimeout(() => fetchSuggestions(q), 300);
});

searchInput.addEventListener('keydown', e => {
    if (e.key === 'Enter') {
        suggestionsDiv.classList.remove('show');
        doSearch();
    }
});

document.getElementById('searchBtn').addEventListener('click', doSearch);

async function fetchSuggestions(q) {
    try {
        const res = await fetch(`${API}/api/search/suggest?q=${encodeURIComponent(q)}`);
        const data = await res.json();
        if (data.length === 0) {
            suggestionsDiv.classList.remove('show');
            return;
        }
        suggestionsDiv.innerHTML = data.map(p =>
            `<div class="suggestion-item" onclick="selectSuggestion('${escapeHtml(p.name)}')">${escapeHtml(p.name)} <span style="color:#999">- ${escapeHtml(p.sku)}</span></div>`
        ).join('');
        suggestionsDiv.classList.add('show');
    } catch (e) {
        suggestionsDiv.classList.remove('show');
    }
}

function selectSuggestion(name) {
    searchInput.value = name;
    suggestionsDiv.classList.remove('show');
    doSearch();
}

async function doSearch() {
    const q = searchInput.value.trim();
    const category = document.getElementById('categoryFilter').value;
    const minPrice = document.getElementById('minPrice').value;
    const maxPrice = document.getElementById('maxPrice').value;

    let url = `${API}/api/search?status=ACTIVE`;
    if (q) url += `&q=${encodeURIComponent(q)}`;
    if (category) url += `&category=${encodeURIComponent(category)}`;
    if (minPrice) url += `&minPrice=${minPrice}`;
    if (maxPrice) url += `&maxPrice=${maxPrice}`;

    try {
        const res = await fetch(url);
        const data = await res.json();
        renderSearchResults(data);
    } catch (e) {
        showToast('Search failed: ' + e.message, 'error');
    }
}

function renderSearchResults(products) {
    const container = document.getElementById('searchResults');
    if (products.length === 0) {
        container.innerHTML = '<div class="empty-state">No products found. Try a different search.</div>';
        return;
    }
    container.innerHTML = products.map(p => `
        <div class="product-card">
            <h3>${escapeHtml(p.name)}</h3>
            <div class="sku">SKU: ${escapeHtml(p.sku)}</div>
            <span class="category-badge">${escapeHtml(p.categoryName || '')}</span>
            ${p.price ? `<div class="price">${p.currency || 'INR'} ${Number(p.price).toLocaleString()}</div>` : ''}
            ${p.description ? `<p style="color:#666;font-size:0.9rem;margin:0.5rem 0">${escapeHtml(p.description)}</p>` : ''}
            ${p.attributes && p.attributes.length > 0 ? `
                <div class="attrs">
                    ${p.attributes.map(a => `<span class="attr-tag">${escapeHtml(a.name)}: ${escapeHtml(a.value)}${a.unit ? ' ' + escapeHtml(a.unit) : ''}</span>`).join('')}
                </div>
            ` : ''}
        </div>
    `).join('');
}

// ============ CATEGORIES ============
async function loadCategories() {
    try {
        const res = await fetch(`${API}/api/categories`);
        const data = await res.json();
        renderCategoryTable(data);
        populateCategoryDropdowns(data);
    } catch (e) {
        showToast('Failed to load categories', 'error');
    }
}

function renderCategoryTable(categories) {
    const container = document.getElementById('categoryList');
    if (categories.length === 0) {
        container.innerHTML = '<div class="empty-state">No categories yet.</div>';
        return;
    }
    container.innerHTML = `<table>
        <thead><tr><th>ID</th><th>Code</th><th>Name</th><th>Description</th><th>Parent</th><th>Status</th><th>Actions</th></tr></thead>
        <tbody>${categories.map(c => `
            <tr>
                <td>${c.id}</td>
                <td>${escapeHtml(c.code)}</td>
                <td>${escapeHtml(c.name)}</td>
                <td>${escapeHtml(c.description || '')}</td>
                <td>${c.parentId || '-'}</td>
                <td class="${c.status === 'ACTIVE' ? 'status-active' : 'status-inactive'}">${c.status}</td>
                <td><button class="btn-danger" onclick="deleteCategory(${c.id})">Delete</button></td>
            </tr>
        `).join('')}</tbody>
    </table>`;
}

function populateCategoryDropdowns(categories) {
    const selects = [document.getElementById('catParent'), document.getElementById('prodCategory'), document.getElementById('categoryFilter')];
    selects.forEach(sel => {
        if (!sel) return;
        const firstOpt = sel.options[0].outerHTML;
        sel.innerHTML = firstOpt;
        categories.forEach(c => {
            const opt = document.createElement('option');
            opt.value = sel.id === 'categoryFilter' ? c.code : c.id;
            opt.textContent = c.name;
            sel.appendChild(opt);
        });
    });
}

function showCategoryForm() { document.getElementById('categoryForm').style.display = 'flex'; }
function hideCategoryForm() { document.getElementById('categoryForm').style.display = 'none'; }

async function createCategory() {
    const body = {
        code: document.getElementById('catCode').value,
        name: document.getElementById('catName').value,
        description: document.getElementById('catDesc').value,
        parentId: document.getElementById('catParent').value || null,
        status: 'ACTIVE'
    };
    try {
        const res = await fetch(`${API}/api/categories`, {
            method: 'POST', headers: {'Content-Type': 'application/json'}, body: JSON.stringify(body)
        });
        if (!res.ok) throw new Error(await res.text());
        showToast('Category created');
        hideCategoryForm();
        loadCategories();
    } catch (e) {
        showToast('Error: ' + e.message, 'error');
    }
}

async function deleteCategory(id) {
    if (!confirm('Delete this category?')) return;
    try {
        await fetch(`${API}/api/categories/${id}`, { method: 'DELETE' });
        showToast('Category deleted');
        loadCategories();
    } catch (e) {
        showToast('Error: ' + e.message, 'error');
    }
}

// ============ PRODUCTS ============
async function loadProducts() {
    try {
        const res = await fetch(`${API}/api/products`);
        const data = await res.json();
        renderProductTable(data);
    } catch (e) {
        showToast('Failed to load products', 'error');
    }
    loadCategories();
}

function renderProductTable(products) {
    const container = document.getElementById('productList');
    if (products.length === 0) {
        container.innerHTML = '<div class="empty-state">No products yet.</div>';
        return;
    }
    container.innerHTML = `<table>
        <thead><tr><th>ID</th><th>SKU</th><th>Name</th><th>Category</th><th>Price</th><th>Status</th><th>Actions</th></tr></thead>
        <tbody>${products.map(p => `
            <tr>
                <td>${p.id}</td>
                <td>${escapeHtml(p.sku)}</td>
                <td>${escapeHtml(p.name)}</td>
                <td>${escapeHtml(p.categoryName || '')}</td>
                <td>${p.price ? (p.currency || 'INR') + ' ' + Number(p.price).toLocaleString() : '-'}</td>
                <td class="${p.status === 'ACTIVE' ? 'status-active' : 'status-inactive'}">${p.status}</td>
                <td><button class="btn-danger" onclick="deleteProduct(${p.id})">Delete</button></td>
            </tr>
        `).join('')}</tbody>
    </table>`;
}

function showProductForm() { document.getElementById('productForm').style.display = 'flex'; }
function hideProductForm() { document.getElementById('productForm').style.display = 'none'; }

async function createProduct() {
    const body = {
        categoryId: parseInt(document.getElementById('prodCategory').value),
        sku: document.getElementById('prodSku').value,
        name: document.getElementById('prodName').value,
        description: document.getElementById('prodDesc').value,
        status: 'ACTIVE'
    };
    try {
        const res = await fetch(`${API}/api/products`, {
            method: 'POST', headers: {'Content-Type': 'application/json'}, body: JSON.stringify(body)
        });
        if (!res.ok) throw new Error(await res.text());
        showToast('Product created');
        hideProductForm();
        loadProducts();
    } catch (e) {
        showToast('Error: ' + e.message, 'error');
    }
}

async function deleteProduct(id) {
    if (!confirm('Delete this product?')) return;
    try {
        await fetch(`${API}/api/products/${id}`, { method: 'DELETE' });
        showToast('Product deleted');
        loadProducts();
    } catch (e) {
        showToast('Error: ' + e.message, 'error');
    }
}

// ============ ATTRIBUTES ============
async function loadAttributes() {
    try {
        const res = await fetch(`${API}/api/attributes`);
        const data = await res.json();
        renderAttributeTable(data);
    } catch (e) {
        showToast('Failed to load attributes', 'error');
    }
}

function renderAttributeTable(attributes) {
    const container = document.getElementById('attributeList');
    if (attributes.length === 0) {
        container.innerHTML = '<div class="empty-state">No attributes yet.</div>';
        return;
    }
    container.innerHTML = `<table>
        <thead><tr><th>ID</th><th>Code</th><th>Name</th><th>Data Type</th><th>Unit</th><th>Options</th><th>Status</th><th>Actions</th></tr></thead>
        <tbody>${attributes.map(a => `
            <tr>
                <td>${a.id}</td>
                <td>${escapeHtml(a.code)}</td>
                <td>${escapeHtml(a.name)}</td>
                <td>${a.dataType}</td>
                <td>${escapeHtml(a.unit || '-')}</td>
                <td>${a.options && a.options.length > 0 ? a.options.map(o => escapeHtml(o.label)).join(', ') : '-'}</td>
                <td class="${a.status === 'ACTIVE' ? 'status-active' : 'status-inactive'}">${a.status}</td>
                <td><button class="btn-danger" onclick="deleteAttribute(${a.id})">Delete</button></td>
            </tr>
        `).join('')}</tbody>
    </table>`;
}

function showAttrForm() { document.getElementById('attrForm').style.display = 'flex'; }
function hideAttrForm() { document.getElementById('attrForm').style.display = 'none'; }

async function createAttribute() {
    const body = {
        code: document.getElementById('attrCode').value,
        name: document.getElementById('attrName').value,
        dataType: document.getElementById('attrDataType').value,
        unit: document.getElementById('attrUnit').value || null,
        status: 'ACTIVE'
    };
    try {
        const res = await fetch(`${API}/api/attributes`, {
            method: 'POST', headers: {'Content-Type': 'application/json'}, body: JSON.stringify(body)
        });
        if (!res.ok) throw new Error(await res.text());
        showToast('Attribute created');
        hideAttrForm();
        loadAttributes();
    } catch (e) {
        showToast('Error: ' + e.message, 'error');
    }
}

async function deleteAttribute(id) {
    if (!confirm('Delete this attribute?')) return;
    try {
        await fetch(`${API}/api/attributes/${id}`, { method: 'DELETE' });
        showToast('Attribute deleted');
        loadAttributes();
    } catch (e) {
        showToast('Error: ' + e.message, 'error');
    }
}

// ============ UTILS ============
function escapeHtml(str) {
    if (!str) return '';
    const div = document.createElement('div');
    div.textContent = str;
    return div.innerHTML;
}

// Initial load
document.addEventListener('DOMContentLoaded', () => {
    loadCategories();
    doSearch();
});

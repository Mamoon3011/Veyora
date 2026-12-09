import { useEffect, useMemo, useState } from 'react';
import api, { getApiError } from '../api/client';

const money = (value) => new Intl.NumberFormat('en-IN', { style: 'currency', currency: 'INR' }).format(Number(value || 0));
const blankProduct = { name: '', description: '', price: '', stock: 0, categoryId: '' };
const statusTransitions = {
  PLACED: ['CONFIRMED', 'CANCELLED'],
  CONFIRMED: ['PROCESSING', 'CANCELLED'],
  PROCESSING: ['SHIPPED', 'CANCELLED'],
  SHIPPED: ['DELIVERED'],
  DELIVERED: [],
  CANCELLED: [],
};

export default function AdminPage() {
  const [tab, setTab] = useState('products');
  const [products, setProducts] = useState([]);
  const [categories, setCategories] = useState([]);
  const [orders, setOrders] = useState([]);
  const [refunds, setRefunds] = useState([]);
  const [pendingPayments, setPendingPayments] = useState([]);
  const [reconciliationFields, setReconciliationFields] = useState({});
  const [productForm, setProductForm] = useState(blankProduct);
  const [editingProductId, setEditingProductId] = useState(null);
  const [categoryName, setCategoryName] = useState('');
  const [editingCategoryId, setEditingCategoryId] = useState(null);
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState('');
  const [message, setMessage] = useState('');

  const loadAll = async () => {
    setLoading(true);
    setError('');
    try {
      const [productResult, categoryResult, orderResult] = await Promise.all([
        api.get('/products'), api.get('/categories'), api.get('/orders/admin/all'),
      ]);
      let refundResult = { data: [] };
      let pendingPaymentResult = { data: [] };
      try { refundResult = await api.get('/payments/admin/refund-required'); } catch { /* Razorpay is optional until configured. */ }
      try { pendingPaymentResult = await api.get('/payments/admin/reconciliation-pending'); } catch { /* Older backend versions may not expose reconciliation yet. */ }
      setProducts(productResult.data);
      setCategories(categoryResult.data);
      setOrders(orderResult.data);
      setRefunds(refundResult.data);
      setPendingPayments(pendingPaymentResult.data);
    } catch (err) {
      setError(getApiError(err, 'Could not load the admin workspace.'));
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => { loadAll(); }, []);

  const stats = useMemo(() => ({
    products: products.length,
    categories: categories.length,
    orders: orders.length,
    revenue: orders.reduce((sum, order) => sum + Number(order.totalAmount || 0), 0),
  }), [products, categories, orders]);

  const updateProductForm = (event) => setProductForm((current) => ({ ...current, [event.target.name]: event.target.value }));

  const saveProduct = async (event) => {
    event.preventDefault();
    setSaving(true);
    setError('');
    setMessage('');
    const payload = {
      name: productForm.name.trim(),
      description: productForm.description.trim(),
      price: Number(productForm.price),
      stock: Number(productForm.stock),
      categoryId: Number(productForm.categoryId),
    };
    try {
      if (editingProductId) {
        await api.put(`/products/${editingProductId}`, payload);
        setMessage('Product updated.');
      } else {
        await api.post('/products', payload);
        setMessage('Product created.');
      }
      setProductForm(blankProduct);
      setEditingProductId(null);
      await loadAll();
    } catch (err) {
      setError(getApiError(err, 'Could not save product.'));
    } finally {
      setSaving(false);
    }
  };

  const beginEdit = (product) => {
    setEditingProductId(product.id);
    setProductForm({
      name: product.name,
      description: product.description || '',
      price: String(product.price),
      stock: String(product.stock),
      categoryId: String(product.categoryId),
    });
    setTab('products');
    window.scrollTo({ top: 0, behavior: 'smooth' });
  };

  const deleteProduct = async (product) => {
    if (!window.confirm(`Delete ${product.name}? Products used in order history cannot be deleted.`)) return;
    setError('');
    setMessage('');
    try {
      await api.delete(`/products/${product.id}`);
      setMessage('Product deleted.');
      await loadAll();
    } catch (err) {
      setError(getApiError(err, 'Could not delete product.'));
    }
  };

  const saveCategory = async (event) => {
    event.preventDefault();
    setSaving(true);
    setError('');
    try {
      if (editingCategoryId) {
        await api.put(`/categories/${editingCategoryId}`, { categoryName: categoryName.trim() });
        setMessage('Category updated.');
      } else {
        await api.post('/categories', { categoryName: categoryName.trim() });
        setMessage('Category created.');
      }
      setCategoryName('');
      setEditingCategoryId(null);
      await loadAll();
    } catch (err) {
      setError(getApiError(err, 'Could not create category.'));
    } finally {
      setSaving(false);
    }
  };

  const deleteCategory = async (category) => {
    if (!window.confirm(`Delete category ${category.categoryName}? It must not contain products.`)) return;
    setError('');
    try {
      await api.delete(`/categories/${category.id}`);
      setMessage('Category deleted.');
      await loadAll();
    } catch (err) {
      setError(getApiError(err, 'Could not delete category.'));
    }
  };

  const updateReconciliationField = (paymentAttemptId, field, value) => {
    setReconciliationFields((current) => ({
      ...current,
      [paymentAttemptId]: {
        ...(current[paymentAttemptId] || { razorpayPaymentId: '', localOrderId: '' }),
        [field]: value,
      },
    }));
  };

  const reconcilePayment = async (event, payment) => {
    event.preventDefault();
    const fields = reconciliationFields[payment.paymentAttemptId] || {};
    const razorpayPaymentId = (fields.razorpayPaymentId || '').trim();
    const localOrderId = Number(fields.localOrderId);
    if (!razorpayPaymentId || !Number.isInteger(localOrderId) || localOrderId < 1) {
      setError('Enter the Razorpay Payment ID and the existing Veyora Order ID.');
      return;
    }
    const confirmed = window.confirm(
      `Verify Razorpay payment ${razorpayPaymentId} and link it to existing Veyora Order #${localOrderId}? This will not create another order or change stock.`
    );
    if (!confirmed) return;

    setError('');
    setMessage('');
    setSaving(true);
    try {
      const { data: result } = await api.post(`/payments/admin/${payment.paymentAttemptId}/reconcile`, {
        razorpayPaymentId,
        localOrderId,
      });
      setMessage(`Payment attempt #${result.paymentAttemptId} verified and linked to Veyora Order #${result.localOrderId}.`);
      setReconciliationFields((current) => ({ ...current, [payment.paymentAttemptId]: { razorpayPaymentId: '', localOrderId: '' } }));
      await loadAll();
    } catch (err) {
      setError(getApiError(err, 'Could not reconcile the captured payment. No order was created.'));
    } finally {
      setSaving(false);
    }
  };

  const issueRefund = async (payment) => {
    const confirmed = window.confirm(`Issue a full refund for payment attempt #${payment.paymentAttemptId}?`);
    if (!confirmed) return;
    setError('');
    try {
      await api.post(`/payments/admin/${payment.paymentAttemptId}/refund`);
      setMessage(`Refund requested for payment attempt #${payment.paymentAttemptId}.`);
      await loadAll();
    } catch (err) {
      setError(getApiError(err, 'Could not issue the refund.'));
    }
  };

  const updateStatus = async (order, status) => {
    setError('');
    try {
      await api.patch(`/orders/admin/${order.orderId}/status`, { status });
      setMessage(`Order #${order.orderId} updated to ${status}.`);
      await loadAll();
    } catch (err) {
      setError(getApiError(err, 'Could not update order status.'));
    }
  };

  if (loading) return <div className="page-wrap"><div className="loading-state">Opening admin studio…</div></div>;

  return (
    <div className="page-wrap admin-wrap">
      <div className="section-heading admin-heading">
        <div><p className="eyebrow">STORE OPERATIONS</p><h1>Admin studio</h1><p className="muted">A clear view of the catalogue and customer orders.</p></div>
        <span className="admin-badge">ADMIN ACCESS</span>
      </div>

      <div className="stats-grid">
        <div className="stat-card"><span>Products</span><strong>{stats.products}</strong><small>In the catalogue</small></div>
        <div className="stat-card"><span>Categories</span><strong>{stats.categories}</strong><small>Product groups</small></div>
        <div className="stat-card"><span>Orders</span><strong>{stats.orders}</strong><small>Customer purchases</small></div>
        <div className="stat-card"><span>Order value</span><strong>{money(stats.revenue)}</strong><small>Placed order totals</small></div>
      </div>

      {message && <div className="alert alert-success">{message}</div>}
      {error && <div className="alert alert-error" role="alert">{error}</div>}

      <div className="tab-bar" role="tablist" aria-label="Admin sections">
        <button className={tab === 'products' ? 'tab active' : 'tab'} onClick={() => setTab('products')}>Products</button>
        <button className={tab === 'categories' ? 'tab active' : 'tab'} onClick={() => setTab('categories')}>Categories</button>
        <button className={tab === 'orders' ? 'tab active' : 'tab'} onClick={() => setTab('orders')}>Orders</button>
        <button className={tab === 'payments' ? 'tab active' : 'tab'} onClick={() => setTab('payments')}>Payments</button>
      </div>

      {tab === 'products' && (
        <div className="admin-grid">
          <section className="panel-card">
            <div className="panel-heading"><div><p className="eyebrow">CATALOGUE</p><h2>{editingProductId ? 'Edit product' : 'Add a product'}</h2></div></div>
            <form className="form-stack" onSubmit={saveProduct}>
              <label>Product name<input name="name" value={productForm.name} onChange={updateProductForm} required maxLength="150" /></label>
              <label>Description<textarea name="description" value={productForm.description} onChange={updateProductForm} rows="3" maxLength="1000" /></label>
              <div className="form-two-col">
                <label>Price (INR)<input name="price" type="number" min="0.01" step="0.01" value={productForm.price} onChange={updateProductForm} required /></label>
                <label>Stock<input name="stock" type="number" min="0" step="1" value={productForm.stock} onChange={updateProductForm} required /></label>
              </div>
              <label>Category<select name="categoryId" value={productForm.categoryId} onChange={updateProductForm} required><option value="">Select a category</option>{categories.map((category) => <option key={category.id} value={category.id}>{category.categoryName}</option>)}</select></label>
              <div className="form-actions"><button className="button button-primary" disabled={saving || categories.length === 0}>{saving ? 'Saving…' : editingProductId ? 'Save changes' : 'Create product'}</button>{editingProductId && <button type="button" className="button button-outline" onClick={() => { setEditingProductId(null); setProductForm(blankProduct); }}>Cancel edit</button>}</div>
              {categories.length === 0 && <p className="micro-copy">Create a category before adding products.</p>}
            </form>
          </section>
          <section className="panel-card table-panel">
            <div className="panel-heading"><div><p className="eyebrow">INVENTORY</p><h2>Current products</h2></div><span className="count-chip">{products.length}</span></div>
            <div className="table-scroll"><table><thead><tr><th>Product</th><th>Price</th><th>Stock</th><th>Actions</th></tr></thead><tbody>
              {products.map((product) => <tr key={product.id}><td><strong>{product.name}</strong><small>{product.categoryName}</small></td><td>{money(product.price)}</td><td>{product.stock}</td><td><div className="row-actions"><button className="text-action" onClick={() => beginEdit(product)}>Edit</button><button className="text-action danger-text" onClick={() => deleteProduct(product)}>Delete</button></div></td></tr>)}
              {products.length === 0 && <tr><td colSpan="4" className="table-empty">No products yet.</td></tr>}
            </tbody></table></div>
          </section>
        </div>
      )}

      {tab === 'categories' && (
        <div className="admin-grid category-admin-grid">
          <section className="panel-card">
            <p className="eyebrow">PRODUCT GROUPS</p><h2>{editingCategoryId ? 'Edit category' : 'Add a category'}</h2>
            <form className="form-stack" onSubmit={saveCategory}>
              <label>Category name<input value={categoryName} onChange={(event) => setCategoryName(event.target.value)} required maxLength="100" placeholder="e.g. Home & Living" /></label>
              <div className="form-actions"><button className="button button-primary" disabled={saving}>{saving ? 'Saving…' : editingCategoryId ? 'Save category' : 'Create category'}</button>{editingCategoryId && <button type="button" className="button button-outline" onClick={() => { setEditingCategoryId(null); setCategoryName(''); }}>Cancel</button>}</div>
            </form>
          </section>
          <section className="panel-card">
            <div className="panel-heading"><div><p className="eyebrow">CATEGORIES</p><h2>Current groups</h2></div><span className="count-chip">{categories.length}</span></div>
            <div className="category-list">{categories.map((category) => <div className="category-row" key={category.id}><div><strong>{category.categoryName}</strong><small>Category #{category.id}</small></div><div className="row-actions"><button className="text-action" onClick={() => { setEditingCategoryId(category.id); setCategoryName(category.categoryName); }}>Edit</button><button className="text-action danger-text" onClick={() => deleteCategory(category)}>Delete</button></div></div>)}{categories.length === 0 && <p className="muted">No categories created yet.</p>}</div>
          </section>
        </div>
      )}

      {tab === 'orders' && (
        <section className="panel-card table-panel">
          <div className="panel-heading"><div><p className="eyebrow">CUSTOMER PURCHASES</p><h2>All orders</h2></div><span className="count-chip">{orders.length}</span></div>
          {orders.length === 0 ? <div className="empty-state compact-empty"><p>No customer orders yet.</p></div> : (
            <div className="admin-orders-list">{orders.map((order) => {
              const transitions = statusTransitions[order.status] || [];
              return <article className="admin-order-card" key={order.orderId}>
                <div className="admin-order-main"><div><span className="muted small-label">ORDER #{order.orderId}</span><h3>{order.items.map((item) => `${item.productName} × ${item.quantity}`).join(', ')}</h3><small>{new Date(order.orderDate).toLocaleString('en-IN', { dateStyle: 'medium', timeStyle: 'short' })}</small></div><div className="admin-order-total"><strong>{money(order.totalAmount)}</strong><span className={`status-pill status-${order.status.toLowerCase()}`}>{order.status}</span></div></div>
                <div className="admin-order-controls"><span className="muted">Update status</span><select value="" disabled={transitions.length === 0} onChange={(event) => event.target.value && updateStatus(order, event.target.value)}><option value="">{transitions.length ? 'Choose next status' : 'No further changes'}</option>{transitions.map((status) => <option key={status} value={status}>{status}</option>)}</select></div>
              </article>;
            })}</div>
          )}
        </section>
      )}

      {tab === 'payments' && (
        <div className="admin-grid">
          <section className="panel-card table-panel">
            <div className="panel-heading"><div><p className="eyebrow">CAPTURED PAYMENT MATCHING</p><h2>Pending reconciliation</h2></div><span className="count-chip">{pendingPayments.length}</span></div>
            <p className="muted">Use this only when Razorpay shows a captured payment but Veyora did not complete the checkout callback. Veyora fetches the payment directly from Razorpay and checks its order ID, captured status, amount, currency, customer and existing order before linking it.</p>
            {pendingPayments.length === 0 ? <div className="empty-state compact-empty"><p>No unlinked payment attempts are waiting for reconciliation.</p></div> : (
              <div className="admin-orders-list">{pendingPayments.map((payment) => {
                const fields = reconciliationFields[payment.paymentAttemptId] || { razorpayPaymentId: '', localOrderId: '' };
                return (
                  <article className="admin-order-card" key={payment.paymentAttemptId}>
                    <div className="admin-order-main"><div><span className="muted small-label">PAYMENT ATTEMPT #{payment.paymentAttemptId}</span><h3>{payment.customerEmail}</h3><small>Razorpay Order: {payment.razorpayOrderId}</small></div><div className="admin-order-total"><strong>{money(payment.amountPaise / 100)}</strong><span className="status-pill">{payment.status}</span></div></div>
                    <form className="form-stack" onSubmit={(event) => reconcilePayment(event, payment)}>
                      <div className="form-two-col">
                        <label>Razorpay Payment ID<input value={fields.razorpayPaymentId} onChange={(event) => updateReconciliationField(payment.paymentAttemptId, 'razorpayPaymentId', event.target.value)} placeholder="pay_..." required /></label>
                        <label>Existing Veyora Order ID<input type="number" min="1" step="1" value={fields.localOrderId} onChange={(event) => updateReconciliationField(payment.paymentAttemptId, 'localOrderId', event.target.value)} placeholder="e.g. 2" required /></label>
                      </div>
                      <div className="form-actions"><button className="button button-primary button-small" disabled={saving}>{saving ? 'Verifying with Razorpay…' : 'Verify & link existing order'}</button></div>
                      <small className="micro-copy">This action never creates a new order, changes inventory or manually marks a payment as paid; it only links the order after Razorpay's server-side payment data passes all checks.</small>
                    </form>
                  </article>
                );
              })}</div>
            )}
          </section>

          <section className="panel-card table-panel">
            <div className="panel-heading"><div><p className="eyebrow">PAYMENT RECONCILIATION</p><h2>Refund review</h2></div><span className="count-chip">{refunds.length}</span></div>
            {refunds.length === 0 ? <div className="empty-state compact-empty"><p>No payments require refund review.</p><small>Captured payments that cannot be safely linked remain available for review here.</small></div> : (
              <div className="admin-orders-list">{refunds.map((payment) => (
                <article className="admin-order-card" key={payment.paymentAttemptId}>
                  <div className="admin-order-main"><div><span className="muted small-label">PAYMENT ATTEMPT #{payment.paymentAttemptId}</span><h3>{payment.customerEmail}</h3><small>{payment.razorpayPaymentId || payment.razorpayOrderId}</small></div><div className="admin-order-total"><strong>{money(payment.amountPaise / 100)}</strong><span className="status-pill status-cancelled">{payment.status}</span></div></div>
                  <div className="admin-order-controls"><span className="muted">Payment captured but order needs reconciliation</span><button className="button button-outline button-small" onClick={() => issueRefund(payment)}>Issue full refund</button></div>
                </article>
              ))}</div>
            )}
          </section>
        </div>
      )}
    </div>
  );
}

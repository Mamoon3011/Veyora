import { useEffect, useState } from 'react';
import { Link, useLocation } from 'react-router-dom';
import api, { getApiError } from '../api/client';

const money = (value) => new Intl.NumberFormat('en-IN', { style: 'currency', currency: 'INR' }).format(Number(value || 0));
const prettyStatus = (status) => status?.toLowerCase().replaceAll('_', ' ').replace(/\b\w/g, (letter) => letter.toUpperCase());

export default function OrdersPage() {
  const location = useLocation();
  const [orders, setOrders] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    let active = true;
    api.get('/orders/my-orders')
      .then(({ data }) => { if (active) setOrders(data); })
      .catch((err) => { if (active) setError(getApiError(err, 'Could not load your orders.')); })
      .finally(() => { if (active) setLoading(false); });
    return () => { active = false; };
  }, []);

  return (
    <div className="page-wrap narrow-page">
      <div className="section-heading"><div><p className="eyebrow">YOUR PURCHASES</p><h1>Order history</h1><p className="muted">A clear record of the things you chose.</p></div><Link to="/products" className="text-link">Shop more ↗</Link></div>
      {location.state?.newOrderId && <div className="alert alert-success">Order #{location.state.newOrderId} has been placed successfully.</div>}
      {location.state?.paymentMode === 'demo' && <div className="alert alert-warning">Demo checkout: no payment was collected. Configure Razorpay test keys to enable online payments.</div>}
      {error && <div className="alert alert-error" role="alert">{error}</div>}
      {loading ? <div className="loading-state">Loading your orders…</div> : orders.length === 0 ? (
        <div className="empty-state"><span className="empty-icon">▤</span><h2>No orders yet</h2><p>Your completed checkouts will appear here.</p><Link to="/products" className="button button-primary">Explore products ↗</Link></div>
      ) : (
        <div className="orders-list">
          {orders.map((order) => (
            <article className="order-card" key={order.orderId}>
              <div className="order-card-top">
                <div><span className="muted small-label">ORDER #{order.orderId}</span><h3>{new Date(order.orderDate).toLocaleString('en-IN', { dateStyle: 'medium', timeStyle: 'short' })}</h3></div>
                <span className={`status-pill status-${order.status?.toLowerCase()}`}>{prettyStatus(order.status)}</span>
              </div>
              <div className="order-items-preview">
                {order.items.map((item) => <div className="order-item-line" key={`${order.orderId}-${item.productId}`}><span>{item.productName} <small>× {item.quantity}</small></span><strong>{money(item.subtotal)}</strong></div>)}
              </div>
              <div className="order-card-bottom"><span className="muted">{order.items.reduce((sum, item) => sum + item.quantity, 0)} item(s)</span><strong>{money(order.totalAmount)}</strong></div>
            </article>
          ))}
        </div>
      )}
    </div>
  );
}

import { useEffect, useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import api, { getApiError } from '../api/client';

const money = (value) => new Intl.NumberFormat('en-IN', { style: 'currency', currency: 'INR' }).format(Number(value || 0));

function loadRazorpayScript() {
  return new Promise((resolve) => {
    if (window.Razorpay) return resolve(true);
    const script = document.createElement('script');
    script.src = 'https://checkout.razorpay.com/v1/checkout.js';
    script.onload = () => resolve(true);
    script.onerror = () => resolve(false);
    document.body.appendChild(script);
  });
}

export default function CartPage() {
  const navigate = useNavigate();
  const [items, setItems] = useState([]);
  const [total, setTotal] = useState({ totalItems: 0, totalAmount: 0 });
  const [loading, setLoading] = useState(true);
  const [busyId, setBusyId] = useState(null);
  const [checkoutLoading, setCheckoutLoading] = useState(false);
  const [error, setError] = useState('');
  const [message, setMessage] = useState('');

  const loadCart = async () => {
    setLoading(true);
    setError('');
    try {
      const [itemsResponse, totalResponse] = await Promise.all([
        api.get('/cart/items'),
        api.get('/cart/total'),
      ]);
      setItems(itemsResponse.data);
      setTotal(totalResponse.data);
    } catch (err) {
      setError(getApiError(err, 'Could not load your shopping bag.'));
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => { loadCart(); }, []);

  const updateQuantity = async (item, quantity) => {
    const next = Number(quantity);
    if (!Number.isInteger(next) || next < 1) return;
    setBusyId(item.cartItemId);
    setError('');
    try {
      await api.put(`/cart/items/${item.cartItemId}`, null, { params: { quantity: next } });
      await loadCart();
    } catch (err) {
      setError(getApiError(err, 'Could not update quantity.'));
    } finally {
      setBusyId(null);
    }
  };

  const removeItem = async (item) => {
    setBusyId(item.cartItemId);
    setError('');
    try {
      await api.delete(`/cart/items/${item.cartItemId}`);
      await loadCart();
      setMessage(`${item.productName} removed from your bag.`);
    } catch (err) {
      setError(getApiError(err, 'Could not remove this item.'));
    } finally {
      setBusyId(null);
    }
  };

  const checkout = async () => {
    setCheckoutLoading(true);
    setError('');
    setMessage('');
    try {
      const { data: paymentOrder } = await api.post('/payments/create-order');
      const scriptLoaded = await loadRazorpayScript();
      if (!scriptLoaded) throw new Error('Could not load the Razorpay checkout script. Check your internet connection.');

      const options = {
        key: paymentOrder.razorpayKeyId,
        amount: paymentOrder.amountPaise,
        currency: paymentOrder.currency,
        name: paymentOrder.merchantName || 'Veyora',
        description: `Payment for ${total.totalItems} item(s)`,
        order_id: paymentOrder.razorpayOrderId,
        theme: { color: '#292621' },
        handler: async (gatewayResponse) => {
          try {
            const { data: order } = await api.post('/payments/verify', {
              razorpayOrderId: gatewayResponse.razorpay_order_id,
              razorpayPaymentId: gatewayResponse.razorpay_payment_id,
              razorpaySignature: gatewayResponse.razorpay_signature,
            });
            navigate('/orders', { state: { newOrderId: order.orderId } });
          } catch (verificationError) {
            setError(getApiError(verificationError, 'Payment verification failed. Please contact support before retrying.'));
            await loadCart();
          } finally {
            setCheckoutLoading(false);
          }
        },
        modal: {
          ondismiss: () => setCheckoutLoading(false),
        },
        notes: { paymentAttemptId: String(paymentOrder.paymentAttemptId) },
      };
      const checkoutWindow = new window.Razorpay(options);
      checkoutWindow.on('payment.failed', (failure) => {
        setError(failure?.error?.description || 'Payment was not completed. You can try again.');
        setCheckoutLoading(false);
      });
      checkoutWindow.open();
    } catch (err) {
      const gatewayMessage = err?.response?.data?.message || '';
      const gatewayNotConfigured = err?.response?.status === 503 && /payment gateway is not configured/i.test(gatewayMessage);
      if (gatewayNotConfigured) {
        try {
          const { data: order } = await api.post('/orders/checkout');
          navigate('/orders', { state: { newOrderId: order.orderId, paymentMode: 'demo' } });
        } catch (demoError) {
          setError(getApiError(demoError, 'Demo checkout could not be completed.'));
        }
      } else {
        setError(getApiError(err, 'Checkout could not be started.'));
      }
      setCheckoutLoading(false);
    }
  };

  if (loading) return <div className="page-wrap"><div className="loading-state">Loading your bag…</div></div>;

  return (
    <div className="page-wrap narrow-page">
      <div className="section-heading"><div><p className="eyebrow">YOUR PICKS</p><h1>Shopping bag</h1><p className="muted">A good choice, waiting for you.</p></div><Link to="/products" className="text-link">Continue shopping ↗</Link></div>
      {message && <div className="alert alert-success">{message}</div>}
      {error && <div className="alert alert-error" role="alert">{error}</div>}
      {items.length === 0 ? (
        <div className="empty-state cart-empty"><span className="empty-icon">⌑</span><h2>Your bag is taking a break</h2><p>Add something from the collection and it will show up here.</p><Link to="/products" className="button button-primary">Explore products ↗</Link></div>
      ) : (
        <div className="cart-layout">
          <section className="cart-list">
            {items.map((item, index) => (
              <article className="cart-row" key={item.cartItemId}>
                <div className={`cart-thumb cart-thumb-${index % 4}`}>{['◉', '⌁', '◌', '✳'][index % 4]}</div>
                <div className="cart-item-main">
                  <h3>{item.productName}</h3>
                  <span className="muted">{money(item.price)} each</span>
                  <button className="remove-button" onClick={() => removeItem(item)} disabled={busyId === item.cartItemId}>Remove</button>
                </div>
                <div className="quantity-control">
                  <button aria-label="Decrease quantity" disabled={item.quantity <= 1 || busyId === item.cartItemId} onClick={() => updateQuantity(item, item.quantity - 1)}>−</button>
                  <span>{item.quantity}</span>
                  <button aria-label="Increase quantity" disabled={busyId === item.cartItemId} onClick={() => updateQuantity(item, item.quantity + 1)}>+</button>
                </div>
                <strong className="cart-line-total">{money(item.subtotal)}</strong>
              </article>
            ))}
          </section>
          <aside className="summary-card">
            <p className="eyebrow">ORDER SUMMARY</p>
            <div className="summary-line"><span>Items</span><strong>{total.totalItems}</strong></div>
            <div className="summary-line"><span>Subtotal</span><strong>{money(total.totalAmount)}</strong></div>
            <div className="summary-line"><span>Delivery</span><strong className="free-label">Calculated at dispatch</strong></div>
            <div className="summary-total"><span>Order total</span><strong>{money(total.totalAmount)}</strong></div>
            <button className="button button-primary button-full" onClick={checkout} disabled={checkoutLoading || items.length === 0}>{checkoutLoading ? 'Opening secure checkout…' : 'Pay securely ↗'}</button>
            <p className="micro-copy">When Razorpay test keys are configured, payment is verified on the server. Without keys, local development uses a clearly marked demo checkout with no payment collected.</p>
          </aside>
        </div>
      )}
    </div>
  );
}

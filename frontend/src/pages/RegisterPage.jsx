import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../auth/AuthContext';
import { getApiError } from '../api/client';
import BrandLogo from '../components/BrandLogo';

export default function RegisterPage() {
  const { signUp } = useAuth();
  const navigate = useNavigate();
  const [form, setForm] = useState({ name: '', email: '', password: '' });
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  const update = (event) => setForm((current) => ({ ...current, [event.target.name]: event.target.value }));

  const submit = async (event) => {
    event.preventDefault();
    setError('');
    setLoading(true);
    try {
      await signUp(form);
      navigate('/login', { replace: true, state: { registered: true } });
    } catch (err) {
      setError(getApiError(err, 'Unable to create your account. Please try again.'));
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="auth-layout auth-layout-register">
      <section className="auth-story">
        <BrandLogo tagline />
        <div className="story-copy">
          <p className="eyebrow">A MORE CONSIDERED ROUTINE</p>
          <h1>Make room for<br /><em>better choices.</em></h1>
          <p>Create an account to keep your favourites close, manage your bag and follow every order.</p>
          <div className="auth-story-note"><span>02</span><span>A little more thought in every choice</span></div>
        </div>
        <div className="story-foot"><span>CURATED FINDS</span><span>SECURE SHOPPING</span><span>ORDER JOURNEYS</span></div>
      </section>
      <section className="auth-panel">
        <div className="auth-card">
          <p className="eyebrow">JOIN THE VEYORA EDIT</p>
          <h2>A better everyday starts here.</h2>
          <p className="muted">Registration creates a customer account. Administrator access is assigned separately.</p>
          {error && <div className="alert alert-error" role="alert">{error}</div>}
          <form onSubmit={submit} className="form-stack">
            <label>Full name<input name="name" value={form.name} onChange={update} placeholder="Your name" required minLength="2" maxLength="100" autoComplete="name" /></label>
            <label>Email address<input type="email" name="email" value={form.email} onChange={update} placeholder="you@example.com" required autoComplete="email" /></label>
            <label>Password<input type="password" name="password" value={form.password} onChange={update} placeholder="At least 8 characters" required minLength="8" maxLength="72" autoComplete="new-password" /></label>
            <button className="button button-primary button-full" disabled={loading}>{loading ? 'Creating account…' : 'Create account'} <span aria-hidden="true">↗</span></button>
          </form>
          <p className="auth-switch">Already have an account? <Link to="/login">Sign in</Link></p>
        </div>
      </section>
    </div>
  );
}

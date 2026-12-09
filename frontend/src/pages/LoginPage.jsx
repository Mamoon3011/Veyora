import { useState } from 'react';
import { Link, useLocation, useNavigate } from 'react-router-dom';
import { useAuth } from '../auth/AuthContext';
import { getApiError } from '../api/client';
import BrandLogo from '../components/BrandLogo';

export default function LoginPage() {
  const { signIn } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();
  const [form, setForm] = useState({ email: '', password: '' });
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  const update = (event) => setForm((current) => ({ ...current, [event.target.name]: event.target.value }));

  const submit = async (event) => {
    event.preventDefault();
    setError('');
    setLoading(true);
    try {
      const signedInUser = await signIn(form);
      const destination = location.state?.from?.pathname || (signedInUser.role === 'ADMIN' ? '/admin' : '/products');
      navigate(destination, { replace: true });
    } catch (err) {
      setError(getApiError(err, 'Unable to sign in. Check your email and password.'));
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="auth-layout">
      <section className="auth-story">
        <BrandLogo tagline />
        <div className="story-copy">
          <p className="eyebrow">THE VEYORA EDIT</p>
          <h1>Designed for<br /><em>your everyday.</em></h1>
          <p>Thoughtful essentials, considered details and a calmer way to discover the things you love.</p>
          <div className="auth-story-note"><span>01</span><span>Curated for everyday living</span></div>
        </div>
        <div className="story-foot"><span>THOUGHTFUL FINDS</span><span>SECURE SHOPPING</span><span>PERSONAL SERVICE</span></div>
      </section>
      <section className="auth-panel">
        <div className="auth-card">
          <p className="eyebrow">YOUR VEYORA ACCOUNT</p>
          <h2>Welcome back.</h2>
          <p className="muted">Sign in to continue discovering thoughtful everyday essentials.</p>
          {error && <div className="alert alert-error" role="alert">{error}</div>}
          <form onSubmit={submit} className="form-stack">
            <label>Email address<input type="email" name="email" value={form.email} onChange={update} placeholder="you@example.com" required autoComplete="email" /></label>
            <label>Password<input type="password" name="password" value={form.password} onChange={update} placeholder="Your password" required autoComplete="current-password" /></label>
            <button className="button button-primary button-full" disabled={loading}>{loading ? 'Signing in…' : 'Sign in'} <span aria-hidden="true">↗</span></button>
          </form>
          <p className="auth-switch">New to Veyora? <Link to="/register">Create an account</Link></p>
          <p className="micro-copy">Your session stays in this browser tab and ends when you sign out or close the tab.</p>
        </div>
      </section>
    </div>
  );
}

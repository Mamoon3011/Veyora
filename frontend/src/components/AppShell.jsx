import { NavLink, Outlet, useNavigate } from 'react-router-dom';
import { useAuth } from '../auth/AuthContext';
import BrandLogo from './BrandLogo';

export default function AppShell() {
  const { user, signOut } = useAuth();
  const navigate = useNavigate();

  const logout = () => {
    signOut();
    navigate('/login', { replace: true });
  };

  return (
    <div className="app-shell">
      <div className="announcement-bar">
        <span>AN EDIT OF THOUGHTFUL EVERYDAY ESSENTIALS</span>
        <span className="announcement-tagline">DESIGNED FOR YOUR EVERYDAY.</span>
      </div>
      <header className="topbar">
        <div className="topbar-inner">
          <NavLink to="/products" className="brand-link" aria-label="Veyora home">
            <BrandLogo />
          </NavLink>
          <nav className="main-nav" aria-label="Main navigation">
            <NavLink to="/products">Discover</NavLink>
            {user?.role === 'CUSTOMER' && <NavLink to="/cart">My bag</NavLink>}
            {user?.role === 'CUSTOMER' && <NavLink to="/orders">Orders</NavLink>}
            {user?.role === 'ADMIN' && <NavLink to="/admin">Studio</NavLink>}
          </nav>
          <div className="user-menu">
            <div className="user-chip">
              <span className="avatar">{user?.email?.slice(0, 1).toUpperCase() || 'V'}</span>
              <span className="user-meta"><strong>{user?.email}</strong><small>{user?.role === 'ADMIN' ? 'STORE ADMINISTRATOR' : 'CUSTOMER ACCOUNT'}</small></span>
            </div>
            <button className="button button-quiet button-small" onClick={logout}>Sign out <span aria-hidden="true">↗</span></button>
          </div>
        </div>
      </header>
      <main className="main-content"><Outlet /></main>
      <footer className="footer">
        <BrandLogo compact />
        <span>© {new Date().getFullYear()} Veyora · Designed for your everyday.</span>
      </footer>
    </div>
  );
}

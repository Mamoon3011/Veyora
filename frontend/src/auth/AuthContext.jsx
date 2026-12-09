import { createContext, useContext, useEffect, useMemo, useState } from 'react';
import api from '../api/client';

const AuthContext = createContext(null);

function readStoredUser() {
  try {
    const value = sessionStorage.getItem('veyoraUser');
    return value ? JSON.parse(value) : null;
  } catch {
    return null;
  }
}

export function AuthProvider({ children }) {
  const [user, setUser] = useState(readStoredUser);

  const signOut = () => {
    sessionStorage.removeItem('veyoraToken');
    sessionStorage.removeItem('veyoraUser');
    setUser(null);
  };

  useEffect(() => {
    const handleExpired = () => setUser(null);
    window.addEventListener('veyora:session-expired', handleExpired);
    return () => window.removeEventListener('veyora:session-expired', handleExpired);
  }, []);

  const signIn = async ({ email, password }) => {
    const { data } = await api.post('/auth/login', { email, password });
    const nextUser = { email: data.email, role: data.role };
    sessionStorage.setItem('veyoraToken', data.token);
    sessionStorage.setItem('veyoraUser', JSON.stringify(nextUser));
    setUser(nextUser);
    return nextUser;
  };

  const signUp = async (payload) => {
    const { data } = await api.post('/auth/register', payload);
    return data;
  };

  const value = useMemo(() => ({ user, signIn, signUp, signOut }), [user]);
  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  const context = useContext(AuthContext);
  if (!context) throw new Error('useAuth must be used inside AuthProvider');
  return context;
}

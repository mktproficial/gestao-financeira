import { createContext, useCallback, useContext, useEffect, useState, type ReactNode } from 'react';
import { api, encodeBasicAuth, getStoredAuthToken, setStoredAuthToken, setUnauthorizedHandler } from '../lib/api';
import type { Perfil } from '../types/finance';

interface AuthContextValue {
  perfil: Perfil | null;
  checking: boolean;
  authenticated: boolean;
  login: (username: string, password: string) => Promise<void>;
  logout: () => void;
  refreshPerfil: () => Promise<void>;
}

const AuthContext = createContext<AuthContextValue | null>(null);

export function AuthProvider({ children }: { children: ReactNode }) {
  const [perfil, setPerfil] = useState<Perfil | null>(null);
  const [checking, setChecking] = useState(true);

  const logout = useCallback(() => {
    setStoredAuthToken(null);
    setPerfil(null);
  }, []);

  useEffect(() => {
    setUnauthorizedHandler(() => {
      setStoredAuthToken(null);
      setPerfil(null);
    });
    return () => setUnauthorizedHandler(null);
  }, []);

  useEffect(() => {
    const token = getStoredAuthToken();
    if (!token) {
      setChecking(false);
      return;
    }
    api.auth
      .me(token)
      .then((data) => setPerfil(data))
      .catch(() => {
        setStoredAuthToken(null);
        setPerfil(null);
      })
      .finally(() => setChecking(false));
  }, []);

  const login = useCallback(async (username: string, password: string) => {
    const token = encodeBasicAuth(username.trim(), password);
    const data = await api.auth.me(token);
    setStoredAuthToken(token);
    setPerfil(data);
  }, []);

  const refreshPerfil = useCallback(async () => {
    const data = await api.auth.getPerfil();
    setPerfil(data);
  }, []);

  return (
    <AuthContext.Provider
      value={{
        perfil,
        checking,
        authenticated: Boolean(perfil),
        login,
        logout,
        refreshPerfil,
      }}
    >
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth(): AuthContextValue {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error('useAuth deve ser usado dentro de AuthProvider.');
  return ctx;
}

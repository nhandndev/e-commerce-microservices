import { createContext, useContext, useEffect, useMemo, useState, type ReactNode } from "react";
import { authApi } from "../lib/api";
import { restoreSession, setAccessToken } from "../lib/http";
import type { User } from "../lib/types";

interface AuthState {
  user: User | null;
  loading: boolean;
  login: (email: string, password: string) => Promise<void>;
  register: (data: { username: string; fullName: string; email: string; password: string }) => Promise<void>;
  logout: () => Promise<void>;
}

const AuthContext = createContext<AuthState | null>(null);

export function AuthProvider({ children }: { children: ReactNode }) {
  const [user, setUser] = useState<User | null>(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    let active = true;
    restoreSession()
      .then(async restored => restored ? authApi.me() : null)
      .then(profile => { if (active) setUser(profile); })
      .catch(() => { if (active) setUser(null); })
      .finally(() => { if (active) setLoading(false); });
    return () => { active = false; };
  }, []);

  async function signIn(email: string, password: string) {
    const tokens = await authApi.login(email, password);
    setAccessToken(tokens.accessToken);
    setUser(await authApi.me());
  }

  const value = useMemo<AuthState>(() => ({
    user,
    loading,
    login: signIn,
    async register(data) {
      await authApi.register(data);
      await signIn(data.email, data.password);
    },
    async logout() {
      try { await authApi.logout(); }
      finally { setAccessToken(null); setUser(null); }
    },
  }), [user, loading]);

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  const context = useContext(AuthContext);
  if (!context) throw new Error("AuthProvider is missing.");
  return context;
}

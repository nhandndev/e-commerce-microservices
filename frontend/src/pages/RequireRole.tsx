import { Navigate, Outlet, useLocation } from "react-router-dom";
import { useAuth } from "../auth/AuthProvider";
import { Loading } from "../components/States";
import type { Role } from "../lib/types";

export function RequireRole({ roles }: { roles: Role[] }) {
  const { user, loading } = useAuth();
  const location = useLocation();
  if (loading) return <Loading label="Checking your session…" />;
  if (!user) return <Navigate to={`/login?next=${encodeURIComponent(location.pathname)}`} replace />;
  if (!roles.some(role => user.roles.includes(role))) return <div className="page-container"><h1>Access denied</h1><p>This account cannot use this feature.</p></div>;
  return <Outlet />;
}

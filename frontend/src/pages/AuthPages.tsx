import { useState, type FormEvent } from "react";
import { Link, Navigate, useNavigate, useSearchParams } from "react-router-dom";
import { useAuth } from "../auth/AuthProvider";
import { ErrorNotice } from "../components/States";

export function LoginPage() {
  const { user, login } = useAuth();
  const navigate = useNavigate();
  const [params] = useSearchParams();
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [error, setError] = useState<unknown>(null);
  const [busy, setBusy] = useState(false);
  if (user) return <Navigate to="/" replace />;
  async function submit(event: FormEvent) {
    event.preventDefault(); setBusy(true); setError(null);
    try { await login(email, password); const next = params.get("next"); navigate(next?.startsWith("/") && !next.startsWith("//") ? next : "/"); }
    catch (reason) { setError(reason); }
    finally { setBusy(false); }
  }
  return <div className="auth-layout page-container"><div className="auth-intro"><h1>Welcome<br />back.</h1><p>Sign in to save your cart, track orders and view notifications.</p></div><form className="form-panel" onSubmit={submit}><h2>Sign in</h2><label>Email<input type="email" required autoComplete="email" value={email} onChange={event => setEmail(event.target.value)} /></label><label>Password<input type="password" required autoComplete="current-password" value={password} onChange={event => setPassword(event.target.value)} /></label>{Boolean(error) && <ErrorNotice error={error} />}<button className="button button-dark full-width" disabled={busy}>{busy ? "Signing in…" : "Sign in"}</button><p>New here? <Link to="/register">Create account</Link></p></form></div>;
}

export function RegisterPage() {
  const { user, register } = useAuth();
  const navigate = useNavigate();
  const [form, setForm] = useState({ username: "", fullName: "", email: "", password: "" });
  const [error, setError] = useState<unknown>(null);
  const [busy, setBusy] = useState(false);
  if (user) return <Navigate to="/" replace />;
  async function submit(event: FormEvent) {
    event.preventDefault(); setBusy(true); setError(null);
    try { await register(form); navigate("/"); }
    catch (reason) { setError(reason); }
    finally { setBusy(false); }
  }
  return <div className="auth-layout page-container"><div className="auth-intro"><h1>Start<br />here.</h1><p>One account for your cart and every order.</p></div><form className="form-panel" onSubmit={submit}><h2>Create account</h2><label>Username<input required maxLength={50} autoComplete="username" value={form.username} onChange={event => setForm({ ...form, username: event.target.value })} /></label><label>Full name<input required maxLength={100} autoComplete="name" value={form.fullName} onChange={event => setForm({ ...form, fullName: event.target.value })} /></label><label>Email<input type="email" required autoComplete="email" value={form.email} onChange={event => setForm({ ...form, email: event.target.value })} /></label><label>Password<input type="password" required minLength={8} autoComplete="new-password" value={form.password} onChange={event => setForm({ ...form, password: event.target.value })} /></label>{Boolean(error) && <ErrorNotice error={error} />}<button className="button button-dark full-width" disabled={busy}>{busy ? "Creating account…" : "Create account"}</button><p>Already have an account? <Link to="/login">Sign in</Link></p></form></div>;
}

export function AccountPage() {
  const { user } = useAuth();
  return <div className="page-container content-page"><div className="page-heading"><h1>Account</h1><p>Your Shopcore account details.</p></div><div className="account-details"><div><span>Full name</span><strong>{user?.fullName}</strong></div><div><span>Email</span><strong>{user?.email}</strong></div><div><span>Username</span><strong>{user?.username}</strong></div></div></div>;
}

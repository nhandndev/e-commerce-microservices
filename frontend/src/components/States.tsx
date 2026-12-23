import { Link } from "react-router-dom";
import { ApiError } from "../lib/http";

export function Loading({ label = "Loading…" }: { label?: string }) { return <div className="state-panel" role="status">{label}</div>; }
export function Empty({ title, description, href, action }: { title: string; description: string; href?: string; action?: string }) {
  return <div className="state-panel"><h2>{title}</h2><p>{description}</p>{href && action && <Link className="button button-dark" to={href}>{action}</Link>}</div>;
}
export function ErrorNotice({ error }: { error: unknown }) {
  let message = error instanceof Error ? error.message : "Could not load data. Please try again.";
  if (error instanceof ApiError) {
    if (error.code === "AUTH-1003") message = "This username is already taken. Choose another.";
    if (error.code === "AUTH-1004") message = "This email is already registered. Sign in or use another.";
    if (error.code === "AUTH-1009") message = "Incorrect email or password.";
    if (error.status >= 500) message = "The service is busy. Please try again.";
  }
  if (error instanceof TypeError) message = "Could not reach the server. Check the backend connection.";
  return <div className="error-notice" role="alert">{message}</div>;
}

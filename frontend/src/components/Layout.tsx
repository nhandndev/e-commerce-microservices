import { NavLink, Outlet, useLocation, useNavigate } from "react-router-dom";
import { useEffect, useRef, useState, type FormEvent } from "react";
import { useAuth } from "../auth/AuthProvider";
import { Icon } from "./Icons";

export function Layout() {
  const { user, logout } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();
  const [search, setSearch] = useState("");
  const [accountOpen, setAccountOpen] = useState(false);
  const accountRef = useRef<HTMLDivElement>(null);
  const isAdmin = user?.roles.includes("ADMIN") || user?.roles.includes("PRODUCT_MANAGER");

  useEffect(() => {
    if (location.pathname === "/") setSearch(new URLSearchParams(location.search).get("name") || "");
  }, [location.pathname, location.search]);

  useEffect(() => {
    function closeOutside(event: MouseEvent) {
      if (accountRef.current && !accountRef.current.contains(event.target as Node)) setAccountOpen(false);
    }
    function closeOnEscape(event: KeyboardEvent) { if (event.key === "Escape") setAccountOpen(false); }
    document.addEventListener("mousedown", closeOutside);
    document.addEventListener("keydown", closeOnEscape);
    return () => { document.removeEventListener("mousedown", closeOutside); document.removeEventListener("keydown", closeOnEscape); };
  }, []);

  function submitSearch(event: FormEvent) {
    event.preventDefault();
    const query = new URLSearchParams(location.pathname === "/" ? location.search : "");
    if (search.trim()) query.set("name", search.trim());
    else query.delete("name");
    query.delete("page");
    navigate(query.size ? `/?${query}` : "/");
  }

  async function signOut() {
    setAccountOpen(false);
    try { await logout(); } catch { /* The local session is already cleared. */ }
    navigate("/");
  }

  return <div className="app-shell">
    <header className="site-header"><div className="page-container header-inner">
      <NavLink to="/" className="brand"><span className="brand-symbol">S</span><span>shopcore<span className="brand-period">.</span></span></NavLink>
      <form className="header-search" role="search" onSubmit={submitSearch}><input aria-label="Search products" placeholder="Search products" value={search} onChange={event => setSearch(event.target.value)} /><button type="submit" aria-label="Search"><Icon name="search" /></button></form>
      <div className="header-actions">
        {user?.roles.includes("USER") && <NavLink className="icon-button" to="/cart" aria-label="Shopping cart"><Icon name="bag" /></NavLink>}
        <div className="account-control" ref={accountRef}>
          <button className="account-trigger" type="button" aria-label="Account menu" aria-expanded={accountOpen} aria-controls="account-menu" onClick={() => setAccountOpen(open => !open)}><Icon name="user" /><span>{user ? (user.fullName || user.username) : "Account"}</span><span aria-hidden="true">⌄</span></button>
          {accountOpen && <div className="account-dropdown" id="account-menu" role="menu">
            {user ? <>
              <div className="account-dropdown-name">{user.fullName || user.username}<small>{user.email}</small></div>
              <NavLink role="menuitem" to="/account" onClick={() => setAccountOpen(false)}>My account</NavLink>
              {user.roles.includes("USER") && <><NavLink role="menuitem" to="/orders" onClick={() => setAccountOpen(false)}>My orders</NavLink><NavLink role="menuitem" to="/notifications" onClick={() => setAccountOpen(false)}>Notifications</NavLink></>}
              {isAdmin && <NavLink role="menuitem" to="/admin" onClick={() => setAccountOpen(false)}>Manage shop</NavLink>}
              <button role="menuitem" type="button" onClick={signOut}>Sign out</button>
            </> : <><NavLink role="menuitem" to="/login" onClick={() => setAccountOpen(false)}>Sign in</NavLink><NavLink role="menuitem" to="/register" onClick={() => setAccountOpen(false)}>Create account</NavLink></>}
          </div>}
        </div>
      </div>
    </div></header>
    <main id="main-content"><Outlet /></main>
    <footer className="site-footer"><div><strong>shopcore.</strong><p>Find products, check stock and place orders in one place.</p></div><span>© {new Date().getFullYear()} Shopcore</span></footer>
  </div>;
}

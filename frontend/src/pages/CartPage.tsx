import { useEffect, useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import { Empty, ErrorNotice, Loading } from "../components/States";
import { cartApi, catalogApi } from "../lib/api";
import { money, type Cart, type Id, type Product } from "../lib/types";

export const selectionKey = "shopcore.checkout.selection";

export function CartPage() {
  const navigate = useNavigate();
  const [cart, setCart] = useState<Cart | null>(null);
  const [products, setProducts] = useState<Record<Id, Product>>({});
  const [selected, setSelected] = useState<Id[]>([]);
  const [error, setError] = useState<unknown>(null);
  const [busy, setBusy] = useState(false);

  async function loadCart() {
    const current = await cartApi.get();
    const items = current.items || [];
    setCart({ ...current, items });
    setSelected(previous => previous.filter(id => items.some(item => item.id === id)));
    const entries = await Promise.all(items.map(async item => {
      try { return [item.productId, await catalogApi.product(item.productId)] as const; }
      catch { return null; }
    }));
    setProducts(Object.fromEntries(entries.filter(entry => entry !== null)));
  }

  useEffect(() => { loadCart().catch(setError); }, []);

  async function mutate(action: () => Promise<unknown>) {
    setBusy(true); setError(null);
    try { await action(); await loadCart(); }
    catch (reason) { setError(reason); }
    finally { setBusy(false); }
  }

  const items = cart?.items || [];
  const chosen = items.filter(item => selected.includes(item.id));
  const total = chosen.reduce((sum, item) => sum + (products[item.productId]?.priceVnd || 0) * item.quantity, 0);
  const canCheckout = chosen.length > 0 && chosen.every(item => products[item.productId]);

  function openCheckout() {
    if (!canCheckout) return;
    sessionStorage.setItem(selectionKey, JSON.stringify(selected));
    navigate("/checkout");
  }

  if (!cart && !error) return <Loading />;
  return <div className="page-container cart-page">
    <div className="shop-breadcrumb"><Link to="/">Home</Link><span>/</span><strong>Shopping cart</strong></div>
    <div className="page-heading"><h1>Shopping cart</h1><p>Select the items you want to order. The rest will stay in your cart.</p></div>
    {Boolean(error) && <ErrorNotice error={error} />}
    {items.length === 0 ? <Empty title="Your cart is empty" description="Browse products and add something you like." href="/" action="Browse products" /> : <>
      <div className="cart-table-head"><label><input type="checkbox" checked={selected.length === items.length} onChange={event => setSelected(event.target.checked ? items.map(item => item.id) : [])} /> Product</label><span>Unit price</span><span>Quantity</span><span>Total</span><span>Action</span></div>
      <div className="cart-table-body">{items.map(item => {
        const product = products[item.productId];
        return <div className="cart-table-row" key={item.id}>
          <div className="cart-product-cell"><input type="checkbox" aria-label={`Select ${product?.name || item.productId}`} checked={selected.includes(item.id)} onChange={event => setSelected(event.target.checked ? [...selected, item.id] : selected.filter(id => id !== item.id))} /><div className="cart-thumb">{product?.name.slice(0, 1) || "S"}</div><Link to={`/products/${item.productId}`}>{product?.name || "Product unavailable"}</Link></div>
          <span className="cart-unit-price">{product ? money(product.priceVnd) : "—"}</span>
          <div className="quantity-control" aria-label={`Quantity for ${product?.name || "product"}`}><button type="button" aria-label="Decrease quantity" disabled={busy || item.quantity <= 1} onClick={() => mutate(() => cartApi.update(item.productId, item.quantity - 1))}>−</button><span>{item.quantity}</span><button type="button" aria-label="Increase quantity" disabled={busy || item.quantity >= 99} onClick={() => mutate(() => cartApi.update(item.productId, item.quantity + 1))}>+</button></div>
          <strong>{product ? money(product.priceVnd * item.quantity) : "—"}</strong>
          <button className="text-button" type="button" disabled={busy} onClick={() => mutate(() => cartApi.remove(item.productId))}>Remove</button>
        </div>;
      })}</div>
      <div className="cart-checkout-bar"><label><input type="checkbox" checked={selected.length === items.length} onChange={event => setSelected(event.target.checked ? items.map(item => item.id) : [])} /> Select all ({items.length})</label><div className="cart-checkout-actions"><span>Total ({chosen.length} items): <strong>{money(total)}</strong></span><button className="button button-dark" type="button" disabled={busy || !canCheckout} onClick={openCheckout}>Check out</button></div></div>
    </>}
  </div>;
}

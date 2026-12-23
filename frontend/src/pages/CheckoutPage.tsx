import { useEffect, useRef, useState, type FormEvent } from "react";
import { Link, useNavigate } from "react-router-dom";
import { Empty, ErrorNotice, Loading } from "../components/States";
import { cartApi, catalogApi, orderApi } from "../lib/api";
import { ApiError } from "../lib/http";
import { money, type Cart, type CartItem, type Id, type Product } from "../lib/types";
import { selectionKey } from "./CartPage";

function selectedIds(): Id[] {
  try {
    const saved = JSON.parse(sessionStorage.getItem(selectionKey) || "[]");
    return Array.isArray(saved) ? saved.filter((id): id is string => typeof id === "string") : [];
  } catch { return []; }
}

export function CheckoutPage() {
  const navigate = useNavigate();
  const [cart, setCart] = useState<Cart | null>(null);
  const [items, setItems] = useState<CartItem[]>([]);
  const [products, setProducts] = useState<Record<Id, Product>>({});
  const [form, setForm] = useState({ recipientName: "", phone: "", addressLine: "" });
  const [error, setError] = useState<unknown>(null);
  const [busy, setBusy] = useState(false);
  const [placedOrderId, setPlacedOrderId] = useState<Id | null>(null);
  const checkoutKey = useRef(crypto.randomUUID());

  async function loadCheckout() {
    const current = await cartApi.get();
    const chosen = (current.items || []).filter(item => selectedIds().includes(item.id));
    setCart(current); setItems(chosen);
    const entries = await Promise.all(chosen.map(async item => {
      try { return [item.productId, await catalogApi.product(item.productId)] as const; }
      catch { return null; }
    }));
    setProducts(Object.fromEntries(entries.filter(entry => entry !== null)));
  }

  useEffect(() => { loadCheckout().catch(setError); }, []);

  function changeForm(field: keyof typeof form, value: string) {
    checkoutKey.current = crypto.randomUUID();
    setForm(previous => ({ ...previous, [field]: value }));
  }

  async function placeOrder(event: FormEvent) {
    event.preventDefault();
    if (!cart || cart.version === null || !items.length) return;
    setBusy(true); setError(null);

    // Start audio in the click handler so browsers allow the confirmation sound.
    const audio = window.AudioContext ? new AudioContext() : null;
    void audio?.resume().catch(() => {});

    try {
      const result = await orderApi.checkout({ cartItemIds: items.map(item => item.id), cartVersion: cart.version, ...form, paymentMethod: "COD" }, checkoutKey.current);
      sessionStorage.removeItem(selectionKey);
      if (audio && audio.state === "running") {
        const tone = audio.createOscillator();
        const volume = audio.createGain();
        tone.type = "sine";
        tone.frequency.setValueAtTime(660, audio.currentTime);
        tone.frequency.setValueAtTime(880, audio.currentTime + 0.12);
        volume.gain.setValueAtTime(0.0001, audio.currentTime);
        volume.gain.exponentialRampToValueAtTime(0.08, audio.currentTime + 0.02);
        volume.gain.exponentialRampToValueAtTime(0.0001, audio.currentTime + 0.32);
        tone.connect(volume).connect(audio.destination);
        tone.start(); tone.stop(audio.currentTime + 0.33);
      }
      setPlacedOrderId(result.orderId);
    } catch (reason) {
      setError(reason);
      if (reason instanceof ApiError && reason.status === 409) await loadCheckout();
    } finally {
      setBusy(false);
      if (audio) window.setTimeout(() => void audio.close().catch(() => {}), 500);
    }
  }

  if (!cart && !error) return <Loading />;
  if (!items.length) return <div className="page-container content-page"><Empty title="No items selected" description="Select the products you want in your cart before checking out." href="/cart" action="Back to cart" /></div>;
  const total = items.reduce((sum, item) => sum + (products[item.productId]?.priceVnd || 0) * item.quantity, 0);
  const unavailable = items.some(item => !products[item.productId]);
  return <div className="page-container checkout-page">
    <div className="shop-breadcrumb"><Link to="/cart">Shopping cart</Link><span>/</span><strong>Checkout</strong></div>
    <div className="page-heading"><h1>Checkout</h1><p>Review your selected items and delivery details before placing the order.</p></div>
    {Boolean(error) && <ErrorNotice error={error} />}
    <form onSubmit={placeOrder} className="checkout-flow">
      <section className="checkout-section"><h2>Delivery address</h2><div className="checkout-fields"><label>Recipient name<input required maxLength={100} autoComplete="name" value={form.recipientName} onChange={event => changeForm("recipientName", event.target.value)} /></label><label>Phone number<input required maxLength={20} inputMode="tel" autoComplete="tel" value={form.phone} onChange={event => changeForm("phone", event.target.value)} /></label><label className="field-wide">Address<textarea required maxLength={300} rows={3} autoComplete="street-address" value={form.addressLine} onChange={event => changeForm("addressLine", event.target.value)} /></label></div></section>
      <section className="checkout-section"><h2>Products ordered</h2><div className="checkout-product-head"><span>Product</span><span>Unit price</span><span>Quantity</span><span>Subtotal</span></div>{items.map(item => { const product = products[item.productId]; return <div className="checkout-product-row" key={item.id}><div><div className="cart-thumb">{product?.name.slice(0, 1) || "S"}</div><span>{product?.name || "Product unavailable"}</span></div><span>{product ? money(product.priceVnd) : "—"}</span><span>{item.quantity}</span><strong>{product ? money(product.priceVnd * item.quantity) : "—"}</strong></div>; })}</section>
      <section className="checkout-section checkout-payment"><div><h2>Payment method</h2><p>Cash on delivery</p></div><strong>COD</strong></section>
      <section className="checkout-section checkout-final"><div><span>Items total</span><strong>{money(total)}</strong></div><p>The final total is calculated by the server when you place your order.</p><div><strong>Order total</strong><strong>{money(total)}</strong></div><button type="submit" className="button button-dark" disabled={busy || unavailable}>{busy ? "Placing order…" : "Place order"}</button></section>
    </form>
    {placedOrderId && <div className="confirmation-backdrop" role="presentation"><div className="confirmation-dialog" role="dialog" aria-modal="true" aria-labelledby="order-confirmation-title"><div className="confirmation-mark" aria-hidden="true">✓</div><h2 id="order-confirmation-title">Order placed</h2><p>Your order has been created. You can follow its progress in My orders.</p><strong>Order #{placedOrderId.slice(0, 8)}</strong><button className="button button-dark full-width" type="button" onClick={() => navigate(`/orders/${placedOrderId}`, { replace: true, state: { justPlaced: true } })}>View order details</button></div></div>}
  </div>;
}

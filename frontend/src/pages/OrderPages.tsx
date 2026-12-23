import { useEffect, useState } from "react";
import { Link, useLocation, useParams } from "react-router-dom";
import { Empty, ErrorNotice, Loading } from "../components/States";
import { notificationApi, orderApi } from "../lib/api";
import { dateTime, money, type Notification, type OrderDetail, type OrderSummary, type PageResponse } from "../lib/types";

const statusLabel: Record<string, string> = { PENDING: "Pending", CONFIRMED: "Confirmed", SHIPPED: "Shipped", DELIVERED: "Delivered", CANCELLED: "Cancelled" };

export function OrdersPage() {
  const [page, setPage] = useState(0);
  const [result, setResult] = useState<PageResponse<OrderSummary> | null>(null);
  const [error, setError] = useState<unknown>(null);
  useEffect(() => { orderApi.list(page).then(setResult).catch(setError); }, [page]);
  return <div className="page-container content-page"><div className="page-heading"><h1>My orders</h1><p>Track the status and details of your orders.</p></div>{error ? <ErrorNotice error={error} /> : !result ? <Loading /> : !result.content.length ? <Empty title="No orders yet" description="Your orders will appear here." href="/" action="Browse products" /> : <><div className="list-table">{result.content.map(order => <Link className="list-row" key={order.orderId} to={`/orders/${order.orderId}`}><span><strong>Order #{order.orderId.slice(0, 8)}</strong><small>{dateTime(order.createdAt)}</small></span><span className="status-pill">{statusLabel[order.status]}</span><strong>{money(order.totalVnd)}</strong></Link>)}</div>{result.totalPages > 1 && <div className="pagination"><button disabled={page === 0} onClick={() => setPage(page - 1)}>Previous</button><span>{page + 1} / {result.totalPages}</span><button disabled={page + 1 >= result.totalPages} onClick={() => setPage(page + 1)}>Next</button></div>}</>}</div>;
}

export function OrderDetailPage() {
  const { id } = useParams();
  const location = useLocation();
  const [order, setOrder] = useState<OrderDetail | null>(null);
  const [error, setError] = useState<unknown>(null);
  const [busy, setBusy] = useState(false);
  useEffect(() => { if (id) orderApi.detail(id).then(setOrder).catch(setError); }, [id]);
  async function cancel() {
    if (!id || !window.confirm("Cancel this order? The items will not return to your cart.")) return;
    setBusy(true); setError(null);
    try { setOrder(await orderApi.cancel(id)); }
    catch (reason) { setError(reason); }
    finally { setBusy(false); }
  }
  if (error && !order) return <div className="page-container"><ErrorNotice error={error} /></div>;
  if (!order) return <Loading />;
  return <div className="page-container content-page"><div className="breadcrumb"><Link to="/orders">My orders</Link><span>/</span><span>{order.orderId.slice(0, 8)}</span></div>{location.state?.justPlaced && <div className="success-banner">Order placed. Your inbox notification may arrive shortly.</div>}<div className="page-heading heading-with-action"><div><h1>Order #{order.orderId.slice(0, 8)}</h1><p>Placed on {dateTime(order.createdAt)}</p></div><span className="status-pill">{statusLabel[order.status]}</span></div><div className="order-layout"><section className="order-main"><h2>Items ordered</h2>{order.items.map(item => <div className="order-item" key={item.productId}><div className="cart-thumb">{item.nameSnapshot.slice(0, 1)}</div><div><strong>{item.nameSnapshot}</strong><small>{item.skuSnapshot} · Quantity {item.quantity}</small></div><strong>{money(item.unitPriceSnapshotVnd * item.quantity)}</strong></div>)}<div className="order-total"><span>Total</span><strong>{money(order.totalVnd)}</strong></div></section><aside className="order-side"><h2>Delivery</h2><p><strong>{order.recipientName}</strong><br />{order.phone}<br />{order.addressLine}</p><div className="side-rule" /><h2>Payment</h2><p>Cash on delivery<br /><span>{order.paymentStatus === "PAID" ? "Paid" : "Unpaid"}</span></p>{["PENDING", "CONFIRMED"].includes(order.status) && <button className="button button-outline full-width" disabled={busy} onClick={cancel}>{busy ? "Cancelling…" : "Cancel order"}</button>}{Boolean(error) && <ErrorNotice error={error} />}</aside></div></div>;
}

export function NotificationsPage() {
  const [result, setResult] = useState<PageResponse<Notification> | null>(null);
  const [error, setError] = useState<unknown>(null);
  useEffect(() => { notificationApi.list().then(setResult).catch(setError); }, []);
  return <div className="page-container content-page"><div className="page-heading"><h1>Notifications</h1><p>Updates about your orders.</p></div>{error ? <ErrorNotice error={error} /> : !result ? <Loading /> : !result.content.length ? <Empty title="No notifications yet" description="Order updates will appear here when available." /> : <div className="list-table">{result.content.map(notification => <Link key={notification.id} className="list-row" to={`/orders/${notification.orderId}`}><span><strong>{notification.message}</strong><small>{dateTime(notification.createdAt)}</small></span><span>View order</span></Link>)}</div>}</div>;
}

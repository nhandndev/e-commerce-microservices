import { useEffect, useState, type FormEvent } from "react";
import { Link, useParams } from "react-router-dom";
import { useAuth } from "../auth/AuthProvider";
import { Empty, ErrorNotice, Loading } from "../components/States";
import { catalogApi, inventoryApi, orderApi } from "../lib/api";
import { dateTime, money, type AdminProduct, type Category, type OrderStatus, type OrderSummary, type PageResponse, type OrderDetail, type StockAdjustment } from "../lib/types";

type Tab = "products" | "categories" | "stock" | "orders";
const emptyProduct = { sku: "", name: "", description: "", categoryId: "", priceVnd: 0, initialStock: 0 };
const nextStatus: Partial<Record<OrderStatus, OrderStatus>> = { PENDING: "CONFIRMED", CONFIRMED: "SHIPPED", SHIPPED: "DELIVERED" };

export function AdminPage() {
  const { user } = useAuth();
  const isAdmin = user?.roles.includes("ADMIN") || false;
  const [tab, setTab] = useState<Tab>("products");
  const [products, setProducts] = useState<AdminProduct[] | null>(null);
  const [categories, setCategories] = useState<Category[]>([]);
  const [orders, setOrders] = useState<PageResponse<OrderSummary> | null>(null);
  const [orderPage, setOrderPage] = useState(0);
  const [editingId, setEditingId] = useState<string | null>(null);
  const [form, setForm] = useState(emptyProduct);
  const [categoryName, setCategoryName] = useState("");
  const [editingCategoryId, setEditingCategoryId] = useState<string | null>(null);
  const [stockForm, setStockForm] = useState({ productId: "", delta: 0, reason: "" });
  const [stockHistory, setStockHistory] = useState<PageResponse<StockAdjustment> | null>(null);
  const [error, setError] = useState<unknown>(null);
  const [message, setMessage] = useState("");
  const [busy, setBusy] = useState(false);

  async function reload() {
    const [newProducts, newCategories] = await Promise.all([catalogApi.adminProducts(), catalogApi.adminCategories()]);
    setProducts(newProducts); setCategories(newCategories);
  }
  useEffect(() => { reload().catch(setError); }, []);
  useEffect(() => { if (tab === "orders" && isAdmin) orderApi.adminList(orderPage).then(setOrders).catch(setError); }, [tab, isAdmin, orderPage]);
  useEffect(() => {
    if (tab === "stock" && stockForm.productId) inventoryApi.history(stockForm.productId).then(setStockHistory).catch(setError);
  }, [tab, stockForm.productId, products]);

  async function act(task: () => Promise<unknown>, success: string) {
    setBusy(true); setError(null); setMessage("");
    try { await task(); await reload(); setMessage(success); return true; }
    catch (reason) { setError(reason); return false; }
    finally { setBusy(false); }
  }

  async function saveProduct(event: FormEvent) {
    event.preventDefault();
    const saved = await act(async () => {
      if (editingId) await catalogApi.updateProduct(editingId, { sku: form.sku, name: form.name, description: form.description, categoryId: form.categoryId, priceVnd: Number(form.priceVnd) });
      else await catalogApi.createProduct({ ...form, priceVnd: Number(form.priceVnd), initialStock: isAdmin ? Number(form.initialStock) : 0 });
    }, editingId ? "Product updated." : "Product created.");
    if (saved) { setEditingId(null); setForm(emptyProduct); }
  }

  async function saveCategory(event: FormEvent) {
    event.preventDefault();
    const saved = await act(() => editingCategoryId ? catalogApi.updateCategory(editingCategoryId, categoryName) : catalogApi.createCategory(categoryName), editingCategoryId ? "Category updated." : "Category created.");
    if (saved) { setCategoryName(""); setEditingCategoryId(null); }
  }

  if (!products && !error) return <Loading />;
  return <div className="page-container content-page admin-page"><div className="page-heading"><h1>Shop management</h1><p>Manage products, categories, stock and orders in one place.</p></div><div className="admin-tabs" role="tablist" aria-label="Management sections">{(["products", "categories", ...(isAdmin ? ["stock", "orders"] : [])] as Tab[]).map(value => <button role="tab" aria-selected={tab === value} className={tab === value ? "active" : ""} key={value} onClick={() => { setTab(value); setError(null); setMessage(""); }}>{({ products: "Products", categories: "Categories", stock: "Stock", orders: "Orders" })[value]}</button>)}</div>{message && <div className="success-banner" role="status">{message}</div>}{Boolean(error) && <ErrorNotice error={error} />}
    {tab === "products" && <div className="admin-layout"><div><div className="admin-section-title"><h2>Product list</h2><button className="button button-outline" onClick={() => { setEditingId(null); setForm(emptyProduct); }}>Add product</button></div>{!products?.length ? <Empty title="No products yet" description="Create your first product with the form." /> : <div className="admin-list">{products.map(product => <div key={product.id} className="admin-list-row"><div><strong>{product.name}</strong><small>{product.sku} · {money(product.priceVnd)} · Stock {product.stock}{!product.active && " · Hidden"}</small></div><div><button className="text-button" onClick={() => { setEditingId(product.id); setForm({ sku: product.sku, name: product.name, description: product.description || "", categoryId: product.categoryId, priceVnd: product.priceVnd, initialStock: 0 }); }}>Edit</button>{product.active && <button className="text-button" disabled={busy} onClick={() => { if (window.confirm(`Hide ${product.name}?`)) act(() => catalogApi.deactivateProduct(product.id), "Product hidden."); }}>Hide</button>}</div></div>)}</div>}</div><form className="form-panel admin-form" onSubmit={saveProduct}><h2>{editingId ? "Edit product" : "Add product"}</h2><label>SKU<input required maxLength={64} value={form.sku} onChange={event => setForm({ ...form, sku: event.target.value })} /></label><label>Product name<input required maxLength={200} value={form.name} onChange={event => setForm({ ...form, name: event.target.value })} /></label><label>Categories<select required value={form.categoryId} onChange={event => setForm({ ...form, categoryId: event.target.value })}><option value="">Select category</option>{categories.filter(category => category.active).map(category => <option key={category.id} value={category.id}>{category.name}</option>)}</select></label><label>Price (VND)<input type="number" min="1" required value={form.priceVnd || ""} onChange={event => setForm({ ...form, priceVnd: Number(event.target.value) })} /></label>{!editingId && isAdmin && <label>Initial stock<input type="number" min="0" value={form.initialStock} onChange={event => setForm({ ...form, initialStock: Number(event.target.value) })} /></label>}<label>Description<textarea rows={4} maxLength={2000} value={form.description} onChange={event => setForm({ ...form, description: event.target.value })} /></label><button className="button button-dark full-width" disabled={busy || !categories.length}>{editingId ? "Save changes" : "Add product"}</button></form></div>}
    {tab === "categories" && <div className="admin-layout"><div><h2>Categories</h2><div className="admin-list">{categories.map(category => <div className="admin-list-row" key={category.id}><div><strong>{category.name}</strong><small>{category.active ? "Visible" : "Hidden"}</small></div><div><button className="text-button" disabled={busy} onClick={() => { setEditingCategoryId(category.id); setCategoryName(category.name); }}>Edit</button>{category.active && <button className="text-button" disabled={busy} onClick={() => { if (window.confirm(`Hide category ${category.name}?`)) act(() => catalogApi.deactivateCategory(category.id), "Category hidden."); }}>Hide</button>}</div></div>)}</div></div><form className="form-panel admin-form" onSubmit={saveCategory}><h2>{editingCategoryId ? "Edit category" : "Add category"}</h2><label>Category name<input required maxLength={100} value={categoryName} onChange={event => setCategoryName(event.target.value)} /></label><button className="button button-dark full-width" disabled={busy}>{editingCategoryId ? "Save category" : "Add category"}</button>{editingCategoryId && <button type="button" className="text-button" onClick={() => { setEditingCategoryId(null); setCategoryName(""); }}>Cancel edit</button>}</form></div>}
    {tab === "stock" && isAdmin && <div className="admin-layout"><div><h2>Adjust stock</h2><p>Use a positive number to add stock or a negative number to remove it.</p><div className="admin-list">{products?.map(product => <div className="admin-list-row" key={product.id}><div><strong>{product.name}</strong><small>{product.sku} · Stock {product.stock}</small></div><button className="text-button" onClick={() => setStockForm({ ...stockForm, productId: product.id })}>Select</button></div>)}</div>{stockForm.productId && <><h2 className="stock-history-heading">Stock history</h2><div className="admin-list">{stockHistory?.content.map(entry => <div className="admin-list-row" key={entry.id}><div><strong>{entry.delta > 0 ? "+" : ""}{entry.delta} items</strong><small>{entry.reason} · {dateTime(entry.createdAt)}</small></div></div>)}{stockHistory && !stockHistory.content.length && <p>No adjustments yet.</p>}</div></>}</div><form className="form-panel admin-form" onSubmit={async event => { event.preventDefault(); const saved = await act(() => inventoryApi.adjust(stockForm.productId, Number(stockForm.delta), stockForm.reason), "Stock updated."); if (saved) setStockForm({ ...stockForm, delta: 0, reason: "" }); }}><h2>Record adjustment</h2><label>Products<select required value={stockForm.productId} onChange={event => setStockForm({ ...stockForm, productId: event.target.value })}><option value="">Select a product</option>{products?.filter(product => product.active).map(product => <option key={product.id} value={product.id}>{product.name}</option>)}</select></label><label>Quantity change<input type="number" required value={stockForm.delta} onChange={event => setStockForm({ ...stockForm, delta: Number(event.target.value) })} /></label><label>Reason<input required maxLength={200} value={stockForm.reason} onChange={event => setStockForm({ ...stockForm, reason: event.target.value })} /></label><button className="button button-dark full-width" disabled={busy || stockForm.delta === 0}>Save changes</button></form></div>}
    {tab === "orders" && isAdmin && <div><div className="admin-section-title"><h2>Orders</h2><button className="button button-outline" onClick={() => orderApi.adminList(orderPage).then(setOrders).catch(setError)}>Refresh</button></div>{!orders ? <Loading /> : !orders.content.length ? <Empty title="No orders yet" description="New orders will appear here." /> : <div className="admin-list">{orders.content.map(order => <div className="admin-list-row" key={order.orderId}><div><strong>Order #{order.orderId.slice(0, 8)}</strong><small>{dateTime(order.createdAt)} · {money(order.totalVnd)} · {order.status}</small></div><div>{nextStatus[order.status] && <button className="button button-outline" disabled={busy} onClick={async () => { setBusy(true); setError(null); try { await orderApi.adminStatus(order.orderId, nextStatus[order.status]!); setOrders(await orderApi.adminList(orderPage)); } catch (reason) { setError(reason); } finally { setBusy(false); } }}>Move to {nextStatus[order.status]}</button>}<Link className="text-button" to={`/admin/orders/${order.orderId}`}>Details</Link></div></div>)}</div>}{orders && orders.totalPages > 1 && <div className="pagination"><button disabled={orderPage === 0} onClick={() => setOrderPage(orderPage - 1)}>Previous</button><span>{orderPage + 1} / {orders.totalPages}</span><button disabled={orderPage + 1 >= orders.totalPages} onClick={() => setOrderPage(orderPage + 1)}>Next</button></div>}</div>}
  </div>;
}

export function AdminOrderDetailPage() {
  const { id } = useParams();
  const [order, setOrder] = useState<OrderDetail | null>(null);
  const [error, setError] = useState<unknown>(null);

  useEffect(() => {
    if (id) orderApi.adminDetail(id).then(setOrder).catch(setError);
  }, [id]);

  return <div className="page-container content-page">
    <Link className="admin-back" to="/admin">← Back to management</Link>
    {Boolean(error) && <ErrorNotice error={error} />}
    {!order ? (!error && <Loading />) : <>
      <div className="page-heading heading-with-action"><div><h1>Order #{order.orderId.slice(0, 8)}</h1><p>Placed on {dateTime(order.createdAt)}</p></div><span className="status-pill">{order.status}</span></div>
      <div className="order-layout"><section className="order-main"><h2>Products</h2>
        {order.items.map(item => <div className="order-item" key={item.productId}><div className="cart-thumb">{item.nameSnapshot.slice(0, 1)}</div><div><strong>{item.nameSnapshot}</strong><small>{item.skuSnapshot} · Quantity {item.quantity}</small></div><strong>{money(item.unitPriceSnapshotVnd * item.quantity)}</strong></div>)}
        <div className="order-total"><span>Total</span><strong>{money(order.totalVnd)}</strong></div>
      </section><aside className="order-side"><h2>Delivery</h2><p><strong>{order.recipientName}</strong><br />{order.phone}<br />{order.addressLine}</p><div className="side-rule" /><h2>Payment</h2><p>{order.paymentMethod} · {order.paymentStatus}</p></aside></div>
    </>}
  </div>;
}

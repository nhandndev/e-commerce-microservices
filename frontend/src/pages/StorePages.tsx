import { useEffect, useState } from "react";
import { Link, useNavigate, useParams, useSearchParams } from "react-router-dom";
import { useAuth } from "../auth/AuthProvider";
import { ProductCard } from "../components/ProductCard";
import { Empty, ErrorNotice, Loading } from "../components/States";
import { cartApi, catalogApi } from "../lib/api";
import { money, type Category, type PageResponse, type Product } from "../lib/types";

const sorts = [
  { value: "name,asc", label: "Name A–Z" },
  { value: "priceVnd,asc", label: "Price: low to high" },
  { value: "priceVnd,desc", label: "Price: high to low" },
  { value: "createdAt,desc", label: "Newest" },
];

export function StorePage() {
  const [params, setParams] = useSearchParams();
  const name = params.get("name") || "";
  const categoryId = params.get("categoryId") || "";
  const sort = params.get("sort") || "name,asc";
  const page = Math.max(0, Number(params.get("page")) || 0);
  const [products, setProducts] = useState<PageResponse<Product> | null>(null);
  const [categories, setCategories] = useState<Category[]>([]);
  const [categoryError, setCategoryError] = useState<unknown>(null);
  const [error, setError] = useState<unknown>(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    catalogApi.categories().then(setCategories).catch(setCategoryError);
  }, []);

  useEffect(() => {
    let active = true;
    setLoading(true);
    catalogApi.products(name, categoryId || undefined, page, sort)
      .then(data => { if (active) { setProducts(data); setError(null); } })
      .catch(reason => { if (active) setError(reason); })
      .finally(() => { if (active) setLoading(false); });
    return () => { active = false; };
  }, [name, categoryId, page, sort]);

  const changeParams = (changes: Record<string, string>) => {
    const next = new URLSearchParams(params);
    Object.entries(changes).forEach(([key, value]) => value ? next.set(key, value) : next.delete(key));
    setLoading(true);
    setParams(next);
  };

  return <>
    <section className="page-container category-section" aria-labelledby="category-heading">
      <div className="category-heading"><h2 id="category-heading">Find by category</h2></div>
      {categoryError ? <ErrorNotice error={categoryError} /> : <div className="category-grid">
        <button className={categoryId ? "category-tile" : "category-tile active"} type="button" aria-pressed={!categoryId} onClick={() => changeParams({ categoryId: "", page: "" })}><span className="category-symbol">All</span><span>All products</span></button>
        {categories.map(category => <button className={categoryId === category.id ? "category-tile active" : "category-tile"} type="button" key={category.id} aria-pressed={categoryId === category.id} onClick={() => changeParams({ categoryId: category.id, page: "" })}><span className="category-symbol">{category.imageUrl ? <img src={category.imageUrl} alt="" loading="lazy" /> : category.name.trim().slice(0, 1).toLocaleUpperCase("en-US")}</span><span>{category.name}</span></button>)}
      </div>}
    </section>
    <section id="catalog" className="page-container catalog-section">
      <div className="section-heading"><div><h1>{name ? `Search results for “${name}”` : categoryId ? categories.find(category => category.id === categoryId)?.name || "Products" : "Browse products"}</h1><p>{products ? `${products.totalElements} products` : "Shopcore catalog"}</p></div><label className="sort-field">Sort by <select value={sort} onChange={event => changeParams({ sort: event.target.value, page: "" })}>{sorts.map(option => <option key={option.value} value={option.value}>{option.label}</option>)}</select></label></div>
      {error ? <ErrorNotice error={error} /> : loading ? <Loading /> : !products?.content.length ? <Empty title="No matching products" description={name || categoryId ? "Try another search or category." : "Products will appear when the store adds them."} /> : <>
        <div className="product-grid">{products.content.map(product => <ProductCard key={product.id} product={product} />)}</div>
        {products.totalPages > 1 && <div className="pagination"><button disabled={page === 0} onClick={() => changeParams({ page: String(page - 1) })}>Previous</button><span>Page {page + 1} / {products.totalPages}</span><button disabled={page + 1 >= products.totalPages} onClick={() => changeParams({ page: String(page + 1) })}>Next</button></div>}
      </>}
    </section>
  </>;
}

export function ProductPage() {
  const { id } = useParams();
  const { user } = useAuth();
  const navigate = useNavigate();
  const [product, setProduct] = useState<Product | null>(null);
  const [error, setError] = useState<unknown>(null);
  const [quantity, setQuantity] = useState(1);
  const [busy, setBusy] = useState(false);
  const [added, setAdded] = useState(false);

  useEffect(() => {
    if (!id) return;
    catalogApi.product(id).then(setProduct).catch(setError);
  }, [id]);

  async function addToCart() {
    if (!product) return;
    if (!user) { navigate(`/login?next=${encodeURIComponent(`/products/${product.id}`)}`); return; }
    if (!user.roles.includes("USER")) return;
    setBusy(true); setError(null);
    try { await cartApi.add(product.id, quantity); setAdded(true); }
    catch (reason) { setError(reason); }
    finally { setBusy(false); }
  }

  if (error && !product) return <div className="page-container"><ErrorNotice error={error} /><Link to="/">Back to products</Link></div>;
  if (!product) return <Loading />;
  return <div className="page-container product-detail">
    <div className="breadcrumb"><Link to="/">Products</Link><span>/</span><span>{product.name}</span></div>
    <div className="detail-grid"><div className="detail-art"><span>{product.name.slice(0, 1).toLocaleUpperCase("en-US")}</span>{product.imageUrl && <img className="product-image" src={product.imageUrl} alt={product.name} />}</div><div className="detail-copy"><span className="product-code">SKU: {product.sku}</span><h1>{product.name}</h1><p className="detail-price">{money(product.priceVnd)}</p><p className="detail-description">{product.description || "Product details are being updated."}</p><p className="stock-line">{product.stock > 0 ? `${product.stock} available` : "Out of stock"}</p><div className="purchase-row"><label>Quantity <input type="number" min="1" max={Math.min(99, product.stock)} value={quantity} onChange={event => setQuantity(Number(event.target.value))} /></label><button className="button button-dark" disabled={busy || (user !== null && !user.roles.includes("USER")) || product.stock < 1 || quantity < 1 || quantity > product.stock} onClick={addToCart}>{busy ? "Adding…" : "Add to cart"}</button></div>{user && !user.roles.includes("USER") && <p className="stock-line">Admin accounts do not have a shopping cart.</p>}{added && <p className="success-line">Added to cart. <Link to="/cart">View cart</Link></p>}{Boolean(error) && <ErrorNotice error={error} />}</div></div>
  </div>;
}

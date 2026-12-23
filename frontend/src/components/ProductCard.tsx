import { Link } from "react-router-dom";
import { money, type Product } from "../lib/types";

export function ProductCard({ product }: { product: Product }) {
  return <article className="product-card">
    <Link className="product-art" to={`/products/${product.id}`} aria-label={`View ${product.name}`}>
      <span className="product-art-mark">{product.name.trim().slice(0, 1).toLocaleUpperCase("en-US")}</span>
      {product.imageUrl && <img className="product-image" src={product.imageUrl} alt={product.name} loading="lazy" />}
    </Link>
    <div className="product-card-meta">
      <div><Link to={`/products/${product.id}`} className="product-name">{product.name}</Link><p>{product.stock > 0 ? `${product.stock} available` : "Out of stock"}</p></div>
      <strong>{money(product.priceVnd)}</strong>
    </div>
  </article>;
}

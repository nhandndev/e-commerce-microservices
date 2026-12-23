import { jsonBody, request } from "./http";
import type { AdminProduct, Cart, Category, CheckoutRequest, CheckoutResult, Id, Notification, OrderDetail, OrderStatus, OrderSummary, PageResponse, Product, StockAdjustment, Tokens, User } from "./types";

const query = (values: Record<string, string | number | undefined>) => {
  const params = new URLSearchParams();
  Object.entries(values).forEach(([key, value]) => { if (value !== undefined && value !== "") params.set(key, String(value)); });
  return `?${params}`;
};

export const authApi = {
  login: (email: string, password: string) => request<Tokens>("/auth/login", { method: "POST", body: jsonBody({ email, password }) }),
  register: (data: { username: string; fullName: string; email: string; password: string }) => request<User>("/auth/register", { method: "POST", body: jsonBody(data) }),
  me: () => request<User>("/auth/me"),
  logout: () => request<void>("/auth/logout", { method: "POST" }),
};

export const catalogApi = {
  categories: () => request<Category[]>("/categories"),
  products: (name: string, categoryId: Id | undefined, page: number, sort: string) => request<PageResponse<Product>>(`/products${query({ name, categoryId, page, size: 30, sort })}`),
  product: (id: Id) => request<Product>(`/products/${id}`),
  adminProducts: () => request<AdminProduct[]>("/admin/products"),
  createProduct: (data: { sku: string; name: string; description: string; categoryId: Id; priceVnd: number; initialStock: number }) => request<AdminProduct>("/admin/products", { method: "POST", body: jsonBody(data) }),
  updateProduct: (id: Id, data: { sku: string; name: string; description: string; categoryId: Id; priceVnd: number }) => request<AdminProduct>(`/admin/products/${id}`, { method: "PUT", body: jsonBody(data) }),
  deactivateProduct: (id: Id) => request<void>(`/admin/products/${id}`, { method: "DELETE" }),
  createCategory: (name: string) => request<Category>("/admin/categories", { method: "POST", body: jsonBody({ name }) }),
  adminCategories: () => request<Category[]>("/admin/categories"),
  updateCategory: (id: Id, name: string) => request<Category>(`/admin/categories/${id}`, { method: "PUT", body: jsonBody({ name }) }),
  deactivateCategory: (id: Id) => request<void>(`/admin/categories/${id}`, { method: "DELETE" }),
};

export const inventoryApi = {
  adjust: (productId: Id, delta: number, reason: string) => request<unknown>(`/admin/stock-adjustments/products/${productId}`, { method: "POST", body: jsonBody({ delta, reason }) }),
  history: (productId: Id, page = 0) => request<PageResponse<StockAdjustment>>(`/admin/stock-adjustments/products/${productId}${query({ page, size: 20 })}`),
};

export const cartApi = {
  get: () => request<Cart>("/cart"),
  add: (productId: Id, quantity: number) => request<unknown>("/cart/items", { method: "POST", body: jsonBody({ productId, quantity }) }),
  update: (productId: Id, quantity: number) => request<unknown>(`/cart/items/${productId}`, { method: "PUT", body: jsonBody({ quantity }) }),
  remove: (productId: Id) => request<unknown>(`/cart/items/${productId}`, { method: "DELETE" }),
  clear: () => request<unknown>("/cart", { method: "DELETE" }),
};

export const orderApi = {
  checkout: (data: CheckoutRequest, key: string) => request<CheckoutResult>("/orders/checkout", { method: "POST", headers: { "Idempotency-Key": key }, body: jsonBody(data) }),
  list: (page = 0, status?: OrderStatus) => request<PageResponse<OrderSummary>>(`/orders${query({ page, size: 10, status })}`),
  detail: (id: Id) => request<OrderDetail>(`/orders/${id}`),
  cancel: (id: Id) => request<OrderDetail>(`/orders/${id}/cancel`, { method: "POST" }),
  adminList: (page = 0, status?: OrderStatus) => request<PageResponse<OrderSummary>>(`/admin/orders${query({ page, size: 10, status })}`),
  adminDetail: (id: Id) => request<OrderDetail>(`/admin/orders/${id}`),
  adminStatus: (id: Id, status: OrderStatus) => request<OrderDetail>(`/admin/orders/${id}/status`, { method: "PATCH", body: jsonBody({ status }) }),
};

export const notificationApi = { list: (page = 0) => request<PageResponse<Notification>>(`/notifications${query({ page, size: 20 })}`) };

export type Id = string;
export type Role = "USER" | "PRODUCT_MANAGER" | "ADMIN";
export type OrderStatus = "PENDING" | "CONFIRMED" | "SHIPPED" | "DELIVERED" | "CANCELLED";
export type PaymentStatus = "UNPAID" | "PAID";

export interface ApiResponse<T> { success: boolean; message?: string; data: T }
export interface PageResponse<T> {
  page: number; size: number; sort?: string; totalPages: number;
  totalElements: number; content: T[];
}
export interface User { id: Id; username: string; fullName: string; email: string; roles: Role[] }
export interface Tokens { accessToken: string; authenticated: boolean }
export interface Category { id: Id; name: string; active: boolean; imageUrl?: string | null }
export interface Product { id: Id; sku: string; name: string; description?: string; categoryId: Id; priceVnd: number; stock: number; imageUrl?: string }
export interface AdminProduct extends Product { active: boolean; version: number }
export interface CartItem { id: Id; productId: Id; quantity: number }
export interface Cart { version: number | null; items: CartItem[] }
export interface CheckoutRequest {
  cartItemIds: Id[]; cartVersion: number; recipientName: string;
  phone: string; addressLine: string; paymentMethod: "COD";
}
export interface CheckoutResult { orderId: Id; status: OrderStatus; paymentMethod: "COD"; paymentStatus: PaymentStatus; totalVnd: number }
export interface OrderSummary extends CheckoutResult { createdAt: string }
export interface OrderItem { productId: Id; skuSnapshot: string; nameSnapshot: string; unitPriceSnapshotVnd: number; quantity: number }
export interface OrderDetail extends OrderSummary { recipientName: string; phone: string; addressLine: string; items: OrderItem[] }
export interface Notification { id: Id; orderId: Id; type: "ORDER_CREATED" | "ORDER_CANCELLED"; message: string; createdAt: string }
export interface StockAdjustment { id: Id; productId: Id; delta: number; reason: string; createdAt: string; actorId: Id }

export const money = (value: number) => new Intl.NumberFormat("en-US", { style: "currency", currency: "VND", maximumFractionDigits: 0 }).format(value);
export const dateTime = (value: string) => new Intl.DateTimeFormat("en-US", { dateStyle: "medium", timeStyle: "short" }).format(new Date(value));

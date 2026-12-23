import React from "react";
import ReactDOM from "react-dom/client";
import { BrowserRouter, Route, Routes } from "react-router-dom";
import { AuthProvider } from "./auth/AuthProvider";
import { Layout } from "./components/Layout";
import { StorePage, ProductPage } from "./pages/StorePages";
import { LoginPage, RegisterPage, AccountPage } from "./pages/AuthPages";
import { CartPage } from "./pages/CartPage";
import { CheckoutPage } from "./pages/CheckoutPage";
import { OrdersPage, OrderDetailPage, NotificationsPage } from "./pages/OrderPages";
import { AdminPage, AdminOrderDetailPage } from "./pages/AdminPage";
import { RequireRole } from "./pages/RequireRole";
import "./styles.css";

ReactDOM.createRoot(document.getElementById("root")!).render(
  <React.StrictMode><BrowserRouter><AuthProvider><Routes>
    <Route element={<Layout />}>
      <Route index element={<StorePage />} />
      <Route path="products/:id" element={<ProductPage />} />
      <Route path="login" element={<LoginPage />} />
      <Route path="register" element={<RegisterPage />} />
      <Route element={<RequireRole roles={["USER", "ADMIN", "PRODUCT_MANAGER"]} />}><Route path="account" element={<AccountPage />} /></Route>
      <Route element={<RequireRole roles={["USER"]} />}>
        <Route path="cart" element={<CartPage />} />
        <Route path="checkout" element={<CheckoutPage />} />
        <Route path="orders" element={<OrdersPage />} />
        <Route path="orders/:id" element={<OrderDetailPage />} />
        <Route path="notifications" element={<NotificationsPage />} />
      </Route>
      <Route element={<RequireRole roles={["ADMIN", "PRODUCT_MANAGER"]} />}><Route path="admin" element={<AdminPage />} /></Route>
      <Route element={<RequireRole roles={["ADMIN"]} />}><Route path="admin/orders/:id" element={<AdminOrderDetailPage />} /></Route>
      <Route path="*" element={<div className="page-container"><h1>Page not found</h1><a href="/">Back to products</a></div>} />
    </Route>
  </Routes></AuthProvider></BrowserRouter></React.StrictMode>
);

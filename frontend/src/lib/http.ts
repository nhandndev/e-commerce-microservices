import type { ApiResponse } from "./types";

const baseUrl = (import.meta.env.VITE_API_BASE_URL || "/api/v1").replace(/\/$/, "");
let accessToken: string | null = null;
let refreshPromise: Promise<boolean> | null = null;

export class ApiError extends Error {
  constructor(public status: number, public code: string, message: string) { super(message); }
}

export function setAccessToken(token: string | null) { accessToken = token; }

async function readResponse<T>(response: Response): Promise<T> {
  if (response.status === 204) return undefined as T;
  const body = await response.json().catch(() => null);
  if (!response.ok) {
    throw new ApiError(response.status, body?.code || "HTTP_ERROR", body?.detail || body?.message || `Request failed (${response.status}).`);
  }
  return (body as ApiResponse<T>).data;
}

async function refreshToken(): Promise<boolean> {
  if (!refreshPromise) {
    refreshPromise = fetch(`${baseUrl}/auth/refresh`, { method: "POST", credentials: "include" })
      .then(async response => {
        if (!response.ok) return false;
        const data = await readResponse<{ accessToken: string }>(response);
        setAccessToken(data.accessToken);
        return true;
      })
      .catch(() => false)
      .finally(() => { refreshPromise = null; });
  }
  return refreshPromise;
}

export async function restoreSession() { return refreshToken(); }

export async function request<T>(path: string, options: RequestInit = {}, retry = true): Promise<T> {
  const headers = new Headers(options.headers);
  if (options.body && !(options.body instanceof FormData)) headers.set("Content-Type", "application/json");
  if (accessToken) headers.set("Authorization", `Bearer ${accessToken}`);
  const response = await fetch(`${baseUrl}${path}`, { ...options, credentials: "include", headers });
  if (response.status === 401 && retry && !path.startsWith("/auth/")) {
    if (await refreshToken()) return request<T>(path, options, false);
    setAccessToken(null);
  }
  return readResponse<T>(response);
}

export const jsonBody = (value: unknown) => JSON.stringify(value);

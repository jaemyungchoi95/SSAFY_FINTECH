// src/lib/pushRegister.ts
import { loadToken } from "@/lib/token";

const API_BASE = import.meta.env.VITE_SERVER_BASE_URL ?? '';
const KEY = "fcm_token";

function authHeaders(extra?: Record<string, string>) {
  const jwt = loadToken();  
  return {
    ...(extra || {}),
    ...(jwt ? { Authorization: jwt } : {}),  
  };
}

export async function registerFcmToken(token: string) {
  if (!loadToken()) return;

  const prev = localStorage.getItem(KEY);
  if (prev === token) return;

  try {
    const res = await fetch(`${API_BASE}/api/fcm/tokens`, {
      method: "POST",
      headers: authHeaders({ "Content-Type": "application/json", Accept: "application/json" }),
      body: JSON.stringify({ token }), 
    });

    if (!res.ok) {
      const txt = await res.text().catch(() => "");
      if (res.status === 409) {
        localStorage.setItem(KEY, token);
        console.warn("FCM already registered (409). Cached locally.", txt);
        return;
      }
      console.warn("FCM register non-200:", res.status, txt);
      return;
    }

    localStorage.setItem(KEY, token);
  } catch (e) {
    console.warn("FCM register request failed:", e);
    // 실패 시 캐시 저장하지 않음
  }
}

export async function removeFcmToken(token?: string) {
  if (!loadToken()) return;

  const t = token ?? localStorage.getItem(KEY) ?? "";
  if (!t) return;

  const res = await fetch(`${API_BASE}/api/fcm/tokens/${encodeURIComponent(t)}`, {
    method: "DELETE",
    headers: authHeaders(),
  });

  if (!res.ok) console.warn("FCM delete non-200:", res.status);
  if (!token) localStorage.removeItem(KEY);
}

export async function removeAllFcmTokens() {
  if (!loadToken()) return;

  const res = await fetch(`${API_BASE}/api/fcm/tokens`, {
    method: "DELETE",
    headers: authHeaders(),
  });

  if (!res.ok) console.warn("FCM delete-all non-200:", res.status);
  localStorage.removeItem(KEY);
}

export async function listFcmTokens(): Promise<string[]> {
  if (!loadToken()) return [];
  const res = await fetch(`${API_BASE}/api/fcm/tokens`, {
    method: "GET",
    headers: authHeaders(),
  });
  if (!res.ok) return [];
  const data = await res.json();
  return Array.isArray(data) ? data : (data.tokens ?? []);
}

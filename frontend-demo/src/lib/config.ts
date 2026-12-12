export const API_BASE_URL =
  process.env.NEXT_PUBLIC_API_BASE_URL || "http://localhost:8080/api/v1";

export const BACKEND_ORIGIN = API_BASE_URL.replace(/\/api\/v1\/?$/, "");

export const DEMO_MODE_STORAGE_KEY = "ht_demo_mode";
export const ACCESS_TOKEN_KEY = "ht_access_token";
export const REFRESH_TOKEN_KEY = "ht_refresh_token";
export const USER_STORAGE_KEY = "ht_user";

export function isDemoModeEnabled(): boolean {
  if (typeof window !== "undefined") {
    const stored = window.localStorage.getItem(DEMO_MODE_STORAGE_KEY);
    if (stored === "true") return true;
    if (stored === "false") return false;
  }
  return process.env.NEXT_PUBLIC_DEMO_MODE !== "false";
}

export function setDemoModeEnabled(enabled: boolean): void {
  if (typeof window !== "undefined") {
    window.localStorage.setItem(DEMO_MODE_STORAGE_KEY, String(enabled));
  }
}

import { demoStore } from "@/data/demoStore";
import { apiRequest, clearTokens, getRefreshToken, setTokens } from "@/lib/apiClient";
import { BACKEND_ORIGIN, isDemoModeEnabled, USER_STORAGE_KEY } from "@/lib/config";
import { AuthResponse, LoginRequest, RegisterRequest, UpdateProfileRequest, UserResponse } from "@/types/api";

export const authService = {
  async login(payload: LoginRequest, recaptchaToken?: string): Promise<AuthResponse> {
    if (isDemoModeEnabled()) {
      const normalized = payload.email.trim().toLowerCase();
      if (!payload.password || payload.password.length < 6) {
        throw new Error("Invalid email or password.");
      }
      const demoAccounts = Object.values(demoStore.users);
      const matched = demoAccounts.find(
        (u) => u.email.toLowerCase() === normalized
      );
      if (!matched) {
        throw new Error("Invalid email or password.");
      }
      const auth: AuthResponse = {
        accessToken: "demo-jwt-token",
        refreshToken: "demo-refresh-token",
        tokenType: "Bearer",
        expiresInMs: 86400000,
        user: matched,
      };
      setTokens(auth.accessToken, auth.refreshToken);
      if (typeof window !== "undefined") {
        window.localStorage.setItem(USER_STORAGE_KEY, JSON.stringify(auth.user));
      }
      return auth;
    }

    const res = await apiRequest<AuthResponse>("/auth/login", {
      method: "POST",
      auth: false,
      recaptchaToken: recaptchaToken || "demo-bypass",
      body: JSON.stringify(payload),
    });
    setTokens(res.accessToken, res.refreshToken);
    if (typeof window !== "undefined") {
      window.localStorage.setItem(USER_STORAGE_KEY, JSON.stringify(res.user));
    }
    return res;
  },

  async register(payload: RegisterRequest, recaptchaToken?: string): Promise<AuthResponse> {
    if (isDemoModeEnabled()) {
      const newUser: UserResponse = {
        id: demoStore.genId(),
        fullName: payload.fullName,
        email: payload.email.toLowerCase(),
        phone: payload.phone,
        provider: "LOCAL",
        role: payload.role || "VOLUNTEER",
        skills: payload.skills,
        city: payload.city,
        availableForRescue: Boolean(payload.availableForRescue),
        createdAt: new Date().toISOString(),
      };
      const auth: AuthResponse = {
        accessToken: "demo-jwt-token",
        refreshToken: "demo-refresh-token",
        tokenType: "Bearer",
        expiresInMs: 86400000,
        user: newUser,
      };
      demoStore.users[`user_${newUser.id}`] = newUser;
      setTokens(auth.accessToken, auth.refreshToken);
      if (typeof window !== "undefined") {
        window.localStorage.setItem(USER_STORAGE_KEY, JSON.stringify(newUser));
      }
      return auth;
    }

    const res = await apiRequest<AuthResponse>("/auth/register", {
      method: "POST",
      auth: false,
      recaptchaToken: recaptchaToken || "demo-bypass",
      body: JSON.stringify(payload),
    });
    setTokens(res.accessToken, res.refreshToken);
    if (typeof window !== "undefined") {
      window.localStorage.setItem(USER_STORAGE_KEY, JSON.stringify(res.user));
    }
    return res;
  },

  async getCurrentUser(): Promise<UserResponse> {
    if (isDemoModeEnabled()) {
      if (typeof window !== "undefined") {
        const raw = window.localStorage.getItem(USER_STORAGE_KEY);
        if (raw) return JSON.parse(raw) as UserResponse;
      }
      return demoStore.users.volunteer;
    }
    const user = await apiRequest<UserResponse>("/auth/me");
    if (typeof window !== "undefined") {
      window.localStorage.setItem(USER_STORAGE_KEY, JSON.stringify(user));
    }
    return user;
  },

  async updateProfile(payload: UpdateProfileRequest): Promise<UserResponse> {
    if (isDemoModeEnabled()) {
      const current = await this.getCurrentUser();
      const updated: UserResponse = {
        ...current,
        fullName: payload.fullName,
        phone: payload.phone,
        city: payload.city,
        skills: payload.skills,
        availableForRescue: Boolean(payload.availableForRescue),
      };
      if (typeof window !== "undefined") {
        window.localStorage.setItem(USER_STORAGE_KEY, JSON.stringify(updated));
      }
      return updated;
    }
    const updated = await apiRequest<UserResponse>("/auth/me", {
      method: "PUT",
      body: JSON.stringify(payload),
    });
    if (typeof window !== "undefined") {
      window.localStorage.setItem(USER_STORAGE_KEY, JSON.stringify(updated));
    }
    return updated;
  },

  async getOAuth2Status(): Promise<{ googleEnabled: boolean }> {
    if (isDemoModeEnabled()) {
      return { googleEnabled: false };
    }
    try {
      return await apiRequest<{ googleEnabled: boolean }>("/auth/oauth2/status", {
        auth: false,
      });
    } catch {
      return { googleEnabled: false };
    }
  },

  async logout(): Promise<void> {
    const refreshToken = getRefreshToken();
    if (!isDemoModeEnabled() && refreshToken) {
      try {
        await apiRequest<void>("/auth/logout", {
          method: "POST",
          auth: false,
          body: JSON.stringify({ refreshToken }),
        });
      } catch {
        // Ignore network errors during logout cleanup
      }
    }
    clearTokens();
    if (typeof window !== "undefined") {
      window.localStorage.removeItem(USER_STORAGE_KEY);
    }
  },

  getGoogleOAuthUrl(): string {
    return `${BACKEND_ORIGIN}/oauth2/authorization/google`;
  },
};

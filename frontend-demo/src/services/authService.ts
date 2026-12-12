import { apiRequest, clearTokens, getRefreshToken, setTokens } from "@/lib/apiClient";
import { BACKEND_ORIGIN, USER_STORAGE_KEY } from "@/lib/config";
import {
  AuthResponse,
  LoginRequest,
  RegisterRequest,
  UpdateProfileRequest,
  UserResponse,
} from "@/types/api";

export const authService = {
  async login(payload: LoginRequest, recaptchaToken?: string): Promise<AuthResponse> {
    const res = await apiRequest<AuthResponse>("/auth/login", {
      method: "POST",
      auth: false,
      recaptchaToken: recaptchaToken || "bypass",
      body: JSON.stringify(payload),
    });
    setTokens(res.accessToken, res.refreshToken);
    if (typeof window !== "undefined") {
      window.localStorage.setItem(USER_STORAGE_KEY, JSON.stringify(res.user));
    }
    return res;
  },

  async register(payload: RegisterRequest, recaptchaToken?: string): Promise<AuthResponse> {
    const res = await apiRequest<AuthResponse>("/auth/register", {
      method: "POST",
      auth: false,
      recaptchaToken: recaptchaToken || "bypass",
      body: JSON.stringify(payload),
    });
    setTokens(res.accessToken, res.refreshToken);
    if (typeof window !== "undefined") {
      window.localStorage.setItem(USER_STORAGE_KEY, JSON.stringify(res.user));
    }
    return res;
  },

  async getCurrentUser(): Promise<UserResponse> {
    const user = await apiRequest<UserResponse>("/auth/me");
    if (typeof window !== "undefined") {
      window.localStorage.setItem(USER_STORAGE_KEY, JSON.stringify(user));
    }
    return user;
  },

  async updateProfile(payload: UpdateProfileRequest): Promise<UserResponse> {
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
    if (refreshToken) {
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

  async getSecurityQuestion(email: string): Promise<{ email: string; securityQuestion: string }> {
    return apiRequest<{ email: string; securityQuestion: string }>(
      `/auth/forgot-password/question?email=${encodeURIComponent(email.trim())}`,
      { auth: false }
    );
  },

  async resetPasswordWithSecurityQuestion(
    email: string,
    securityAnswer: string,
    newPassword: string
  ): Promise<{ message: string }> {
    return apiRequest<{ message: string }>("/auth/forgot-password/reset", {
      method: "POST",
      auth: false,
      body: JSON.stringify({ email, securityAnswer, newPassword }),
    });
  },
};

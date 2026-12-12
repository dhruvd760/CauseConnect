import { demoStore } from "@/data/demoStore";
import { apiRequest, setTokens } from "@/lib/apiClient";
import { isDemoModeEnabled, USER_STORAGE_KEY } from "@/lib/config";
import {
  NgoProfileResponse,
  NgoRegisterRequest,
  NgoRegistrationResponse,
  PageResponse,
} from "@/types/api";

export const ngoService = {
  async registerNgo(
    payload: NgoRegisterRequest,
    recaptchaToken?: string
  ): Promise<NgoRegistrationResponse> {
    if (isDemoModeEnabled()) {
      const adminId = demoStore.genId();
      const ngoId = demoStore.genId();
      const ngo: NgoProfileResponse = {
        id: ngoId,
        organizationName: payload.organizationName,
        registrationNumber: payload.registrationNumber,
        missionStatement: payload.missionStatement,
        description: payload.description,
        contactEmail: payload.contactEmail,
        contactPhone: payload.contactPhone || payload.adminPhone,
        websiteUrl: payload.websiteUrl,
        address: payload.address,
        city: payload.city,
        verified: true,
        adminUserId: adminId,
        createdAt: new Date().toISOString(),
        updatedAt: new Date().toISOString(),
      };
      demoStore.ngos.unshift(ngo);
      const user = {
        id: adminId,
        fullName: payload.adminFullName,
        email: payload.adminEmail.toLowerCase(),
        phone: payload.adminPhone,
        provider: "LOCAL" as const,
        role: "NGO_ADMIN" as const,
        city: payload.city,
        availableForRescue: false,
        createdAt: new Date().toISOString(),
      };
      demoStore.users[`user_${adminId}`] = user;
      setTokens("demo-jwt-token", "demo-refresh-token");
      if (typeof window !== "undefined") {
        window.localStorage.setItem(USER_STORAGE_KEY, JSON.stringify(user));
      }
      return {
        accessToken: "demo-jwt-token",
        refreshToken: "demo-refresh-token",
        tokenType: "Bearer",
        expiresInMs: 86400000,
        user,
        ngo,
      };
    }

    const res = await apiRequest<NgoRegistrationResponse>("/ngos/register", {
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

  async getVerifiedNgos(page = 0, size = 12): Promise<PageResponse<NgoProfileResponse>> {
    if (isDemoModeEnabled()) {
      return {
        content: demoStore.ngos,
        totalElements: demoStore.ngos.length,
        totalPages: 1,
        number: 0,
        size,
      };
    }
    return apiRequest<PageResponse<NgoProfileResponse>>(`/ngos?page=${page}&size=${size}`, {
      auth: false,
    });
  },

  async getMyNgo(): Promise<NgoProfileResponse> {
    if (isDemoModeEnabled()) {
      if (typeof window !== "undefined") {
        const rawUser = window.localStorage.getItem(USER_STORAGE_KEY);
        if (rawUser) {
          const user = JSON.parse(rawUser) as { id?: number };
          const matched = demoStore.ngos.find((n) => n.adminUserId === user.id);
          if (matched) return matched;
        }
      }
      return demoStore.ngos[0];
    }
    return apiRequest<NgoProfileResponse>("/ngos/me");
  },

  async updateNgo(
    id: number,
    payload: Partial<NgoProfileResponse>
  ): Promise<NgoProfileResponse> {
    if (isDemoModeEnabled()) {
      const idx = demoStore.ngos.findIndex((n) => n.id === id);
      if (idx !== -1) {
        demoStore.ngos[idx] = { ...demoStore.ngos[idx], ...payload };
        return demoStore.ngos[idx];
      }
      return demoStore.ngos[0];
    }
    return apiRequest<NgoProfileResponse>(`/ngos/${id}`, {
      method: "PUT",
      body: JSON.stringify(payload),
    });
  },
};

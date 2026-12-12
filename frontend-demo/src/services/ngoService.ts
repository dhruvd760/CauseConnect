import { apiRequest, setTokens } from "@/lib/apiClient";
import { USER_STORAGE_KEY } from "@/lib/config";
import {
  NgoProfileResponse,
  NgoRegisterRequest,
  NgoRegistrationResponse,
  OpportunityResponse,
  PageResponse,
  VolunteerApplicationResponse,
} from "@/types/api";

export const ngoService = {
  async registerNgo(
    payload: NgoRegisterRequest,
    recaptchaToken?: string
  ): Promise<NgoRegistrationResponse> {
    const res = await apiRequest<NgoRegistrationResponse>("/ngos/register", {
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

  async getVerifiedNgos(page = 0, size = 12): Promise<PageResponse<NgoProfileResponse>> {
    return apiRequest<PageResponse<NgoProfileResponse>>(`/ngos?page=${page}&size=${size}`, {
      auth: false,
    });
  },

  async getMyNgo(): Promise<NgoProfileResponse> {
    return apiRequest<NgoProfileResponse>("/ngos/me");
  },

  async updateNgo(
    id: number,
    payload: Partial<NgoProfileResponse>
  ): Promise<NgoProfileResponse> {
    return apiRequest<NgoProfileResponse>(`/ngos/${id}`, {
      method: "PUT",
      body: JSON.stringify(payload),
    });
  },

  async getMyOpportunities(page = 0, size = 20): Promise<PageResponse<OpportunityResponse>> {
    return apiRequest<PageResponse<OpportunityResponse>>(`/ngos/me/opportunities?page=${page}&size=${size}`);
  },

  async getMyApplications(page = 0, size = 20): Promise<PageResponse<VolunteerApplicationResponse>> {
    return apiRequest<PageResponse<VolunteerApplicationResponse>>(`/ngos/me/applications?page=${page}&size=${size}`);
  },
};

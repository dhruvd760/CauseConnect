import { apiRequest } from "@/lib/apiClient";
import {
  PageResponse,
  RescueCaseRequest,
  RescueCaseResponse,
  RescueCaseStatus,
} from "@/types/api";

export const emergencyService = {
  async createCase(
    payload: RescueCaseRequest,
    recaptchaToken?: string
  ): Promise<RescueCaseResponse> {
    return apiRequest<RescueCaseResponse>("/cases", {
      method: "POST",
      auth: true,
      recaptchaToken: recaptchaToken || "bypass",
      body: JSON.stringify(payload),
    });
  },

  async getCases(page = 0, size = 20): Promise<PageResponse<RescueCaseResponse>> {
    return apiRequest<PageResponse<RescueCaseResponse>>(
      `/cases?page=${page}&size=${size}`
    );
  },

  async updateCaseStatus(
    id: number,
    status: RescueCaseStatus,
    assignedNgoId?: number
  ): Promise<RescueCaseResponse> {
    return apiRequest<RescueCaseResponse>(`/cases/${id}/status`, {
      method: "PATCH",
      body: JSON.stringify({ status, assignedNgoId }),
    });
  },
};

import { demoStore } from "@/data/demoStore";
import { apiRequest } from "@/lib/apiClient";
import { isDemoModeEnabled } from "@/lib/config";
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
    if (isDemoModeEnabled()) {
      const created: RescueCaseResponse = {
        id: demoStore.genId(),
        animalType: payload.animalType,
        description: payload.description,
        locationAddress: payload.locationAddress,
        city: payload.city,
        contactName: payload.contactName,
        contactPhone: payload.contactPhone,
        urgency: payload.urgency || "HIGH",
        status: "REPORTED",
        imageUrl: payload.imageUrl || null,
        createdAt: new Date().toISOString(),
        updatedAt: new Date().toISOString(),
      };
      demoStore.rescueCases.unshift(created);
      return created;
    }
    return apiRequest<RescueCaseResponse>("/cases", {
      method: "POST",
      auth: true,
      recaptchaToken: recaptchaToken || "demo-bypass",
      body: JSON.stringify(payload),
    });
  },

  async getCases(page = 0, size = 20): Promise<PageResponse<RescueCaseResponse>> {
    if (isDemoModeEnabled()) {
      return {
        content: [...demoStore.rescueCases],
        totalElements: demoStore.rescueCases.length,
        totalPages: 1,
        number: 0,
        size,
      };
    }
    return apiRequest<PageResponse<RescueCaseResponse>>(
      `/cases?page=${page}&size=${size}`
    );
  },

  async updateCaseStatus(
    id: number,
    status: RescueCaseStatus,
    assignedNgoId?: number
  ): Promise<RescueCaseResponse> {
    if (isDemoModeEnabled()) {
      return demoStore.updateRescueCaseStatus(id, status);
    }
    return apiRequest<RescueCaseResponse>(`/cases/${id}/status`, {
      method: "PATCH",
      body: JSON.stringify({ status, assignedNgoId }),
    });
  },
};

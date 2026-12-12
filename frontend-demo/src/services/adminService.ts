import { apiRequest } from "@/lib/apiClient";
import {
  AdminDashboardResponse,
  NgoProfileResponse,
  NgoVerificationStatus,
  OpportunityResponse,
  PageResponse,
  UserResponse,
} from "@/types/api";

export const adminService = {
  async getDashboard(): Promise<AdminDashboardResponse> {
    return apiRequest<AdminDashboardResponse>("/admin/dashboard");
  },

  async getNgos(
    status?: NgoVerificationStatus,
    page = 0,
    size = 20
  ): Promise<PageResponse<NgoProfileResponse>> {
    const q = status ? `&status=${status}` : "";
    return apiRequest<PageResponse<NgoProfileResponse>>(`/admin/ngos?page=${page}&size=${size}${q}`);
  },

  async verifyNgo(ngoId: number): Promise<NgoProfileResponse> {
    return apiRequest<NgoProfileResponse>(`/admin/ngos/${ngoId}/verify`, { method: "PUT" });
  },

  async rejectNgo(ngoId: number, reason: string): Promise<NgoProfileResponse> {
    return apiRequest<NgoProfileResponse>(`/admin/ngos/${ngoId}/reject`, {
      method: "PUT",
      body: JSON.stringify({ reason }),
    });
  },

  async getUsers(page = 0, size = 20): Promise<PageResponse<UserResponse>> {
    return apiRequest<PageResponse<UserResponse>>(`/admin/users?page=${page}&size=${size}`);
  },

  async updateUserStatus(userId: number, active: boolean): Promise<UserResponse> {
    return apiRequest<UserResponse>(`/admin/users/${userId}/status`, {
      method: "PATCH",
      body: JSON.stringify({ active }),
    });
  },

  async getAllEvents(page = 0, size = 20): Promise<PageResponse<OpportunityResponse>> {
    return apiRequest<PageResponse<OpportunityResponse>>(`/admin/events?page=${page}&size=${size}`);
  },
};

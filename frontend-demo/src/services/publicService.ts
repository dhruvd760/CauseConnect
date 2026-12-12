import { apiRequest } from "@/lib/apiClient";
import { PublicStatsResponse } from "@/types/api";

export const publicService = {
  async getStats(): Promise<PublicStatsResponse> {
    return apiRequest<PublicStatsResponse>("/public/stats", { auth: false });
  },
};

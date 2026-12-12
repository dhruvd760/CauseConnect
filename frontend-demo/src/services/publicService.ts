import { demoStore } from "@/data/demoStore";
import { apiRequest } from "@/lib/apiClient";
import { isDemoModeEnabled } from "@/lib/config";
import { PublicStatsResponse } from "@/types/api";

export const publicService = {
  async getStats(): Promise<PublicStatsResponse> {
    if (isDemoModeEnabled()) {
      return demoStore.stats;
    }
    return apiRequest<PublicStatsResponse>("/public/stats", { auth: false });
  },
};

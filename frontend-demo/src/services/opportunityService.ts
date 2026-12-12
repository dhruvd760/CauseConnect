import { apiRequest } from "@/lib/apiClient";
import {
  CompletedOpportunityResponse,
  OpportunityCategory,
  OpportunityRequest,
  OpportunityResponse,
  OpportunityStatus,
  PageResponse,
  UrgencyLevel,
} from "@/types/api";

export interface OpportunityFilters {
  status?: OpportunityStatus;
  category?: OpportunityCategory;
  city?: string;
  urgency?: UrgencyLevel;
  ngoId?: number;
  keyword?: string;
  page?: number;
  size?: number;
}

export const opportunityService = {
  async search(filters: OpportunityFilters = {}): Promise<PageResponse<OpportunityResponse>> {
    const params = new URLSearchParams();
    if (filters.status) params.set("status", filters.status);
    if (filters.category) params.set("category", filters.category);
    if (filters.city) params.set("city", filters.city);
    if (filters.urgency) params.set("urgency", filters.urgency);
    if (filters.ngoId) params.set("ngoId", String(filters.ngoId));
    if (filters.keyword) params.set("keyword", filters.keyword);
    params.set("page", String(filters.page ?? 0));
    params.set("size", String(filters.size ?? 12));

    return apiRequest<PageResponse<OpportunityResponse>>(
      `/opportunities?${params.toString()}`,
      { auth: false }
    );
  },

  async getUpcoming(page = 0, size = 12): Promise<PageResponse<OpportunityResponse>> {
    return apiRequest<PageResponse<OpportunityResponse>>(
      `/opportunities/upcoming?page=${page}&size=${size}`,
      { auth: false }
    );
  },

  async getCompleted(page = 0, size = 12): Promise<PageResponse<CompletedOpportunityResponse>> {
    return apiRequest<PageResponse<CompletedOpportunityResponse>>(
      `/opportunities/completed?page=${page}&size=${size}`,
      { auth: false }
    );
  },

  async getById(id: number): Promise<OpportunityResponse> {
    return apiRequest<OpportunityResponse>(`/opportunities/${id}`, { auth: false });
  },

  async create(payload: OpportunityRequest): Promise<OpportunityResponse> {
    return apiRequest<OpportunityResponse>("/opportunities", {
      method: "POST",
      body: JSON.stringify(payload),
    });
  },

  async complete(
    id: number,
    verifiedHours?: number,
    feedback?: string
  ): Promise<OpportunityResponse> {
    return apiRequest<OpportunityResponse>(`/opportunities/${id}/complete`, {
      method: "PATCH",
      body: JSON.stringify({ verifiedHours, feedback }),
    });
  },

  async publish(id: number): Promise<OpportunityResponse> {
    return apiRequest<OpportunityResponse>(`/opportunities/${id}/publish`, {
      method: "PATCH",
    });
  },

  async delete(id: number): Promise<void> {
    return apiRequest<void>(`/opportunities/${id}`, {
      method: "DELETE",
    });
  },
};

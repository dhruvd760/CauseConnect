import { demoStore } from "@/data/demoStore";
import { apiRequest } from "@/lib/apiClient";
import { isDemoModeEnabled } from "@/lib/config";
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
    if (isDemoModeEnabled()) {
      let list = [...demoStore.opportunities];
      if (filters.status) list = list.filter((o) => o.status === filters.status);
      if (filters.category) list = list.filter((o) => o.category === filters.category);
      if (filters.city) {
        const c = filters.city.toLowerCase();
        list = list.filter((o) => o.city.toLowerCase().includes(c));
      }
      if (filters.urgency) list = list.filter((o) => o.urgency === filters.urgency);
      if (filters.ngoId) list = list.filter((o) => o.ngoId === filters.ngoId);
      if (filters.keyword) {
        const kw = filters.keyword.toLowerCase();
        list = list.filter(
          (o) =>
            o.title.toLowerCase().includes(kw) ||
            o.description.toLowerCase().includes(kw) ||
            o.city.toLowerCase().includes(kw)
        );
      }
      return {
        content: list,
        totalElements: list.length,
        totalPages: 1,
        number: 0,
        size: filters.size || 12,
      };
    }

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
    if (isDemoModeEnabled()) {
      const list = demoStore.opportunities.filter((o) => o.status === "UPCOMING");
      return { content: list, totalElements: list.length, totalPages: 1, number: 0, size };
    }
    return apiRequest<PageResponse<OpportunityResponse>>(
      `/opportunities/upcoming?page=${page}&size=${size}`,
      { auth: false }
    );
  },

  async getCompleted(page = 0, size = 12): Promise<PageResponse<CompletedOpportunityResponse>> {
    if (isDemoModeEnabled()) {
      return {
        content: demoStore.completedOpportunities,
        totalElements: demoStore.completedOpportunities.length,
        totalPages: 1,
        number: 0,
        size,
      };
    }
    return apiRequest<PageResponse<CompletedOpportunityResponse>>(
      `/opportunities/completed?page=${page}&size=${size}`,
      { auth: false }
    );
  },

  async getById(id: number): Promise<OpportunityResponse> {
    if (isDemoModeEnabled()) {
      const found = demoStore.opportunities.find((o) => o.id === id);
      if (!found) throw new Error("Opportunity not found");
      return found;
    }
    return apiRequest<OpportunityResponse>(`/opportunities/${id}`, { auth: false });
  },

  async create(payload: OpportunityRequest): Promise<OpportunityResponse> {
    if (isDemoModeEnabled()) {
      const ngo = demoStore.ngos[0];
      const created: OpportunityResponse = {
        id: demoStore.genId(),
        ngoId: ngo.id,
        ngoName: ngo.organizationName,
        ngoCity: ngo.city,
        title: payload.title,
        description: payload.description,
        category: payload.category,
        urgency: payload.urgency || "NORMAL",
        locationAddress: payload.locationAddress,
        city: payload.city,
        startDateTime: payload.startDateTime,
        endDateTime: payload.endDateTime,
        applicationDeadline: payload.applicationDeadline,
        maxVolunteers: payload.maxVolunteers,
        acceptedVolunteersCount: 0,
        creditedHours: payload.creditedHours,
        status: payload.status || "UPCOMING",
        bannerImageUrl: payload.bannerImageUrl || "/images/shelter-care.jpg",
        createdAt: new Date().toISOString(),
        updatedAt: new Date().toISOString(),
      };
      demoStore.opportunities.unshift(created);
      return created;
    }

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
    if (isDemoModeEnabled()) {
      const opp = demoStore.opportunities.find((o) => o.id === id);
      if (!opp) throw new Error("Opportunity not found");
      opp.status = "COMPLETED";
      demoStore.participations.forEach((p) => {
        if (p.opportunityId === id && p.attendanceStatus !== "COMPLETED") {
          p.attendanceStatus = "COMPLETED";
          p.hoursLogged = verifiedHours ?? opp.creditedHours;
          p.completedAt = new Date().toISOString();
          if (feedback) p.ngoFeedback = feedback;
        }
      });
      return opp;
    }

    return apiRequest<OpportunityResponse>(`/opportunities/${id}/complete`, {
      method: "PATCH",
      body: JSON.stringify({ verifiedHours, feedback }),
    });
  },
};

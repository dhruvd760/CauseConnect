import { demoStore } from "@/data/demoStore";
import { apiRequest } from "@/lib/apiClient";
import { isDemoModeEnabled, USER_STORAGE_KEY } from "@/lib/config";
import {
  ApplicationStatus,
  PageResponse,
  UserResponse,
  VolunteerApplicationResponse,
} from "@/types/api";

export const applicationService = {
  async apply(
    opportunityId: number,
    motivationNote: string
  ): Promise<VolunteerApplicationResponse> {
    if (isDemoModeEnabled()) {
      const rawUser =
        typeof window !== "undefined" ? window.localStorage.getItem(USER_STORAGE_KEY) : null;
      const user: UserResponse = rawUser
        ? JSON.parse(rawUser)
        : demoStore.users.volunteer;
      const existing = demoStore.applications.find(
        (a) => a.opportunityId === opportunityId && a.volunteerId === user.id
      );
      if (existing) {
        throw new Error("You have already applied to this opportunity.");
      }
      const opp = demoStore.opportunities.find((o) => o.id === opportunityId);
      if (!opp) throw new Error("Opportunity not found.");

      const created: VolunteerApplicationResponse = {
        id: demoStore.genId(),
        opportunityId,
        opportunityTitle: opp.title,
        ngoId: opp.ngoId,
        ngoName: opp.ngoName,
        volunteerId: user.id,
        volunteerName: user.fullName,
        volunteerEmail: user.email,
        status: "PENDING",
        motivationNote,
        appliedAt: new Date().toISOString(),
      };
      demoStore.applications.unshift(created);
      return created;
    }

    return apiRequest<VolunteerApplicationResponse>(
      `/opportunities/${opportunityId}/apply`,
      {
        method: "POST",
        body: JSON.stringify({ motivationNote }),
      }
    );
  },

  async getMyApplications(
    page = 0,
    size = 20
  ): Promise<PageResponse<VolunteerApplicationResponse>> {
    if (isDemoModeEnabled()) {
      const rawUser =
        typeof window !== "undefined" ? window.localStorage.getItem(USER_STORAGE_KEY) : null;
      const user: UserResponse = rawUser
        ? JSON.parse(rawUser)
        : demoStore.users.volunteer;
      const list = demoStore.applications.filter((a) => a.volunteerId === user.id);
      return { content: list, totalElements: list.length, totalPages: 1, number: 0, size };
    }
    return apiRequest<PageResponse<VolunteerApplicationResponse>>(
      `/volunteers/me/applications?page=${page}&size=${size}`
    );
  },

  async getOpportunityApplications(
    opportunityId: number,
    page = 0,
    size = 20
  ): Promise<PageResponse<VolunteerApplicationResponse>> {
    if (isDemoModeEnabled()) {
      const list = demoStore.applications.filter((a) => a.opportunityId === opportunityId);
      return { content: list, totalElements: list.length, totalPages: 1, number: 0, size };
    }
    return apiRequest<PageResponse<VolunteerApplicationResponse>>(
      `/opportunities/${opportunityId}/applications?page=${page}&size=${size}`
    );
  },

  async withdraw(applicationId: number): Promise<VolunteerApplicationResponse> {
    if (isDemoModeEnabled()) {
      const app = demoStore.applications.find((a) => a.id === applicationId);
      if (!app) throw new Error("Application not found.");
      app.status = "WITHDRAWN";
      return { ...app };
    }
    return apiRequest<VolunteerApplicationResponse>(
      `/applications/${applicationId}/withdraw`,
      { method: "PATCH" }
    );
  },

  async decide(
    applicationId: number,
    decision: "ACCEPTED" | "REJECTED",
    notes?: string
  ): Promise<VolunteerApplicationResponse> {
    if (isDemoModeEnabled()) {
      return demoStore.decideApplication(applicationId, decision as ApplicationStatus, notes);
    }
    return apiRequest<VolunteerApplicationResponse>(
      `/applications/${applicationId}/decision`,
      {
        method: "PATCH",
        body: JSON.stringify({ decision, notes }),
      }
    );
  },
};

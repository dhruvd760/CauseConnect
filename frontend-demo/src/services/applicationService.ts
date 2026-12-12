import { apiRequest } from "@/lib/apiClient";
import { PageResponse, VolunteerApplicationResponse } from "@/types/api";

export const applicationService = {
  async apply(
    opportunityId: number,
    motivationNote: string
  ): Promise<VolunteerApplicationResponse> {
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
    return apiRequest<PageResponse<VolunteerApplicationResponse>>(
      `/volunteers/me/applications?page=${page}&size=${size}`
    );
  },

  async getOpportunityApplications(
    opportunityId: number,
    page = 0,
    size = 20
  ): Promise<PageResponse<VolunteerApplicationResponse>> {
    return apiRequest<PageResponse<VolunteerApplicationResponse>>(
      `/opportunities/${opportunityId}/applications?page=${page}&size=${size}`
    );
  },

  async withdraw(applicationId: number): Promise<VolunteerApplicationResponse> {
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
    return apiRequest<VolunteerApplicationResponse>(
      `/applications/${applicationId}/decision`,
      {
        method: "PATCH",
        body: JSON.stringify({ decision, notes }),
      }
    );
  },
};

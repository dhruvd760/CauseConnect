import { demoStore } from "@/data/demoStore";
import { apiRequest } from "@/lib/apiClient";
import { isDemoModeEnabled, USER_STORAGE_KEY } from "@/lib/config";
import {
  AttendanceStatus,
  PageResponse,
  ParticipationRecordResponse,
  UserResponse,
  VolunteerDashboardResponse,
} from "@/types/api";

export const participationService = {
  async getVolunteerDashboard(): Promise<VolunteerDashboardResponse> {
    if (isDemoModeEnabled()) {
      const rawUser =
        typeof window !== "undefined" ? window.localStorage.getItem(USER_STORAGE_KEY) : null;
      const user: UserResponse = rawUser
        ? JSON.parse(rawUser)
        : demoStore.users.volunteer;
      return demoStore.getDashboardForUser(user);
    }
    return apiRequest<VolunteerDashboardResponse>("/volunteers/me/dashboard");
  },

  async getMyParticipations(
    page = 0,
    size = 20
  ): Promise<PageResponse<ParticipationRecordResponse>> {
    if (isDemoModeEnabled()) {
      const rawUser =
        typeof window !== "undefined" ? window.localStorage.getItem(USER_STORAGE_KEY) : null;
      const user: UserResponse = rawUser
        ? JSON.parse(rawUser)
        : demoStore.users.volunteer;
      const list = demoStore.participations.filter((p) => p.volunteerId === user.id);
      return { content: list, totalElements: list.length, totalPages: 1, number: 0, size };
    }
    return apiRequest<PageResponse<ParticipationRecordResponse>>(
      `/volunteers/me/participations?page=${page}&size=${size}`
    );
  },

  async getNgoParticipations(
    page = 0,
    size = 20
  ): Promise<PageResponse<ParticipationRecordResponse>> {
    if (isDemoModeEnabled()) {
      let targetNgo = demoStore.ngos[0];
      if (typeof window !== "undefined") {
        const rawUser = window.localStorage.getItem(USER_STORAGE_KEY);
        if (rawUser) {
          const user = JSON.parse(rawUser) as UserResponse;
          const matched = demoStore.ngos.find((n) => n.adminUserId === user.id);
          if (matched) targetNgo = matched;
        }
      }
      const ngoOppIds = new Set(
        demoStore.opportunities
          .filter((o) => o.ngoId === targetNgo.id)
          .map((o) => o.id)
      );
      const list = demoStore.participations.filter(
        (p) =>
          ngoOppIds.has(p.opportunityId) ||
          p.ngoName === targetNgo.organizationName
      );
      return {
        content: list,
        totalElements: list.length,
        totalPages: 1,
        number: 0,
        size,
      };
    }
    return apiRequest<PageResponse<ParticipationRecordResponse>>(
      `/ngos/me/participations?page=${page}&size=${size}`
    );
  },

  async updateHours(
    id: number,
    hours: number,
    feedback?: string
  ): Promise<ParticipationRecordResponse> {
    if (isDemoModeEnabled()) {
      const rec = demoStore.participations.find((p) => p.id === id);
      if (!rec) throw new Error("Participation record not found");
      rec.hoursLogged = hours;
      if (feedback) rec.ngoFeedback = feedback;
      return rec;
    }
    return apiRequest<ParticipationRecordResponse>(`/participations/${id}/hours`, {
      method: "PATCH",
      body: JSON.stringify({ hours, feedback }),
    });
  },

  async updateAttendance(
    id: number,
    attendanceStatus: AttendanceStatus,
    feedback?: string
  ): Promise<ParticipationRecordResponse> {
    if (isDemoModeEnabled()) {
      const rec = demoStore.participations.find((p) => p.id === id);
      if (!rec) throw new Error("Participation record not found");
      rec.attendanceStatus = attendanceStatus;
      if (attendanceStatus === "COMPLETED" && !rec.completedAt) {
        rec.completedAt = new Date().toISOString();
      }
      if (feedback) rec.ngoFeedback = feedback;
      return rec;
    }
    return apiRequest<ParticipationRecordResponse>(`/participations/${id}/attendance`, {
      method: "PATCH",
      body: JSON.stringify({ attendanceStatus, feedback }),
    });
  },
};

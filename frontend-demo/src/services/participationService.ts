import { apiRequest } from "@/lib/apiClient";
import {
  AttendanceStatus,
  PageResponse,
  ParticipationRecordResponse,
  VolunteerDashboardResponse,
} from "@/types/api";

export const participationService = {
  async getVolunteerDashboard(): Promise<VolunteerDashboardResponse> {
    return apiRequest<VolunteerDashboardResponse>("/volunteers/me/dashboard");
  },

  async getMyParticipations(
    page = 0,
    size = 20
  ): Promise<PageResponse<ParticipationRecordResponse>> {
    return apiRequest<PageResponse<ParticipationRecordResponse>>(
      `/volunteers/me/participations?page=${page}&size=${size}`
    );
  },

  async getNgoParticipations(
    page = 0,
    size = 20
  ): Promise<PageResponse<ParticipationRecordResponse>> {
    return apiRequest<PageResponse<ParticipationRecordResponse>>(
      `/ngos/me/participations?page=${page}&size=${size}`
    );
  },

  async updateHours(
    id: number,
    hours: number,
    feedback?: string
  ): Promise<ParticipationRecordResponse> {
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
    return apiRequest<ParticipationRecordResponse>(`/participations/${id}/attendance`, {
      method: "PATCH",
      body: JSON.stringify({ attendanceStatus, feedback }),
    });
  },

  async markAttendanceByApplication(
    applicationId: number,
    attendanceStatus: AttendanceStatus,
    feedback?: string
  ): Promise<ParticipationRecordResponse> {
    return apiRequest<ParticipationRecordResponse>(`/applications/${applicationId}/attendance`, {
      method: "POST",
      body: JSON.stringify({ attendanceStatus, feedback }),
    });
  },
};

import {
  DEMO_APPLICATIONS,
  DEMO_COMPLETED_OPPORTUNITIES,
  DEMO_DASHBOARD,
  DEMO_NGOS,
  DEMO_OPPORTUNITIES,
  DEMO_PARTICIPATIONS,
  DEMO_PUBLIC_STATS,
  DEMO_RESCUE_CASES,
  DEMO_USERS,
} from "./mockData";
import {
  ApplicationStatus,
  AttendanceStatus,
  NgoProfileResponse,
  OpportunityResponse,
  ParticipationRecordResponse,
  RescueCaseResponse,
  RescueCaseStatus,
  UserResponse,
  VolunteerApplicationResponse,
} from "@/types/api";

class DemoStore {
  users: Record<string, UserResponse> = { ...DEMO_USERS };
  ngos: NgoProfileResponse[] = [...DEMO_NGOS];
  opportunities: OpportunityResponse[] = [...DEMO_OPPORTUNITIES];
  completedOpportunities = [...DEMO_COMPLETED_OPPORTUNITIES];
  applications: VolunteerApplicationResponse[] = [...DEMO_APPLICATIONS];
  participations: ParticipationRecordResponse[] = [...DEMO_PARTICIPATIONS];
  rescueCases: RescueCaseResponse[] = [...DEMO_RESCUE_CASES];
  stats = { ...DEMO_PUBLIC_STATS };
  dashboard = { ...DEMO_DASHBOARD };

  nextId = 500;

  genId(): number {
    this.nextId += 1;
    return this.nextId;
  }

  getDashboardForUser(user: UserResponse) {
    const completed = this.participations.filter(
      (p) => p.volunteerId === user.id && p.attendanceStatus === "COMPLETED"
    );
    const totalHours = completed.reduce((acc, p) => acc + p.hoursLogged, 0);
    const upcomingCount = this.participations.filter(
      (p) =>
        p.volunteerId === user.id &&
        (p.attendanceStatus === "REGISTERED" || p.attendanceStatus === "ATTENDED")
    ).length;
    const pendingApps = this.applications.filter(
      (a) => a.volunteerId === user.id && a.status === "PENDING"
    ).length;

    const hoursByCategory = { ...this.dashboard.hoursByCategory };
    Object.keys(hoursByCategory).forEach((k) => {
      hoursByCategory[k as keyof typeof hoursByCategory] = 0;
    });
    completed.forEach((p) => {
      hoursByCategory[p.opportunityCategory] =
        (hoursByCategory[p.opportunityCategory] || 0) + p.hoursLogged;
    });

    const impactTier =
      totalHours >= 50
        ? "GUARDIAN_ANGEL"
        : totalHours >= 10
        ? "COMMUNITY_HERO"
        : "NEWCOMER";

    return {
      ...this.dashboard,
      totalHoursContributed: totalHours,
      completedActivitiesCount: completed.length,
      upcomingActivitiesCount: upcomingCount,
      pendingApplicationsCount: pendingApps,
      impactTier: impactTier as "NEWCOMER" | "COMMUNITY_HERO" | "GUARDIAN_ANGEL",
      hoursByCategory,
      recentCompletedActivities: completed.slice(0, 5).map((p) => ({
        opportunityId: p.opportunityId,
        opportunityTitle: p.opportunityTitle,
        ngoName: p.ngoName,
        completedAt: p.completedAt || p.updatedAt,
        hoursContributed: p.hoursLogged,
        ngoFeedback: p.ngoFeedback,
        category: p.opportunityCategory,
      })),
    };
  }

  decideApplication(
    applicationId: number,
    decision: ApplicationStatus,
    notes?: string
  ): VolunteerApplicationResponse {
    const idx = this.applications.findIndex((a) => a.id === applicationId);
    if (idx === -1) throw new Error("Application not found");
    const app = this.applications[idx];
    const updated: VolunteerApplicationResponse = {
      ...app,
      status: decision,
      reviewedAt: new Date().toISOString(),
      reviewedByNgoNotes: notes,
    };
    this.applications[idx] = updated;

    if (decision === "ACCEPTED") {
      const opp = this.opportunities.find((o) => o.id === app.opportunityId);
      if (opp) {
        opp.acceptedVolunteersCount += 1;
        this.participations.unshift({
          id: this.genId(),
          applicationId: app.id,
          volunteerId: app.volunteerId,
          volunteerName: app.volunteerName,
          volunteerEmail: app.volunteerEmail,
          opportunityId: opp.id,
          opportunityTitle: opp.title,
          opportunityCategory: opp.category,
          ngoId: opp.ngoId,
          ngoName: opp.ngoName,
          hoursLogged: 0,
          attendanceStatus: "REGISTERED" as AttendanceStatus,
          createdAt: new Date().toISOString(),
          updatedAt: new Date().toISOString(),
        });
      }
    }
    return updated;
  }

  updateRescueCaseStatus(
    id: number,
    status: RescueCaseStatus
  ): RescueCaseResponse {
    const idx = this.rescueCases.findIndex((c) => c.id === id);
    if (idx === -1) throw new Error("Rescue case not found");
    const updated = {
      ...this.rescueCases[idx],
      status,
      updatedAt: new Date().toISOString(),
    };
    this.rescueCases[idx] = updated;
    return updated;
  }
}

export const demoStore = new DemoStore();

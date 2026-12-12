"use client";

import React, { useEffect, useState } from "react";
import Link from "next/link";
import {
  LayoutDashboard,
  Building2,
  PlusCircle,
  Calendar,
  ClipboardList,
  UserCheck,
  BarChart3,
  CheckCircle2,
  XCircle,
  Trash2,
  Send,
  AlertCircle,
} from "lucide-react";
import { useAuth } from "@/hooks/useAuth";
import { useToast } from "@/hooks/useToast";
import { ngoService } from "@/services/ngoService";
import { opportunityService } from "@/services/opportunityService";
import { applicationService } from "@/services/applicationService";
import { participationService } from "@/services/participationService";
import {
  AttendanceStatus,
  NgoProfileResponse,
  OpportunityCategory,
  OpportunityResponse,
  OpportunityStatus,
  ParticipationRecordResponse,
  UrgencyLevel,
  VolunteerApplicationResponse,
} from "@/types/api";
import { DashboardShell, SidebarItem } from "@/components/DashboardShell";
import { StatusBadge } from "@/components/StatusBadge";
import { LoadingSpinner } from "@/components/LoadingSpinner";
import { EmptyState } from "@/components/EmptyState";
import { ConfirmDialog } from "@/components/ConfirmDialog";

export default function NgoDashboardPage() {
  const { user, loading: authLoading } = useAuth();
  const { showToast } = useToast();

  const [activeTab, setActiveTab] = useState("overview");
  const [ngo, setNgo] = useState<NgoProfileResponse | null>(null);
  const [opportunities, setOpportunities] = useState<OpportunityResponse[]>([]);
  const [applications, setApplications] = useState<VolunteerApplicationResponse[]>([]);
  const [participations, setParticipations] = useState<ParticipationRecordResponse[]>([]);
  const [loading, setLoading] = useState(true);
  const [hoursDraft, setHoursDraft] = useState<Record<number, string>>({});

  const [ngoEdit, setNgoEdit] = useState({
    organizationName: "",
    missionStatement: "",
    contactEmail: "",
    contactPhone: "",
    city: "",
  });

  const [newEvent, setNewEvent] = useState({
    title: "",
    description: "",
    category: "SHELTER_CARE" as OpportunityCategory,
    urgency: "NORMAL" as UrgencyLevel,
    locationAddress: "",
    city: "Mumbai",
    startDateTime: "2026-12-20T09:00",
    endDateTime: "2026-12-20T13:00",
    applicationDeadline: "2026-12-19T18:00",
    maxVolunteers: 10,
    creditedHours: 4,
    requirements: "",
    status: "UPCOMING" as OpportunityStatus,
  });

  const [confirmState, setConfirmState] = useState<{
    open: boolean;
    title: string;
    description: string;
    destructive?: boolean;
    onConfirm: () => void;
  }>({
    open: false,
    title: "",
    description: "",
    onConfirm: () => {},
  });

  const loadData = async () => {
    setLoading(true);
    try {
      const [ngoRes, oppRes, appRes, partRes] = await Promise.all([
        ngoService.getMyNgo(),
        ngoService.getMyOpportunities(0, 50),
        ngoService.getMyApplications(0, 50),
        participationService.getNgoParticipations(0, 50),
      ]);
      setNgo(ngoRes);
      setNgoEdit({
        organizationName: ngoRes.organizationName || "",
        missionStatement: ngoRes.missionStatement || "",
        contactEmail: ngoRes.contactEmail || "",
        contactPhone: ngoRes.contactPhone || "",
        city: ngoRes.city || "",
      });
      setOpportunities(oppRes.content);
      setApplications(appRes.content);
      setParticipations(partRes.content);
      const draft: Record<number, string> = {};
      partRes.content.forEach((p) => {
        draft[p.id] = String(p.hoursLogged);
      });
      setHoursDraft(draft);
    } catch (err) {
      showToast(
        err instanceof Error ? err.message : "Failed to load NGO dashboard.",
        "error"
      );
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    if (authLoading) return;
    if (user?.role === "NGO_ADMIN") {
      loadData();
    } else {
      setLoading(false);
    }
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [user, authLoading]);

  const verificationStatus =
    ngo?.verificationStatus || (ngo?.verified ? "VERIFIED" : "PENDING");
  const isVerified = verificationStatus === "VERIFIED";

  const handleSaveNgoProfile = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!ngo) return;
    try {
      const updated = await ngoService.updateNgo(ngo.id, ngoEdit);
      setNgo(updated);
      showToast("NGO profile saved.", "success");
    } catch (err) {
      showToast(
        err instanceof Error ? err.message : "Failed to save NGO profile.",
        "error"
      );
    }
  };

  const handleCreateEvent = async (e: React.FormEvent) => {
    e.preventDefault();
    try {
      const created = await opportunityService.create({
        ...newEvent,
        startDateTime: `${newEvent.startDateTime}:00`,
        endDateTime: `${newEvent.endDateTime}:00`,
        applicationDeadline: `${newEvent.applicationDeadline}:00`,
      });
      setOpportunities((prev) => [created, ...prev]);
      showToast(`Event "${created.title}" saved.`, "success");
      setActiveTab("events");
    } catch (err) {
      showToast(
        err instanceof Error ? err.message : "Could not create event.",
        "error"
      );
    }
  };

  const handlePublishEvent = async (oppId: number) => {
    try {
      await opportunityService.publish(oppId);
      showToast("Event published and now visible to volunteers.", "success");
      await loadData();
    } catch (err) {
      showToast(
        err instanceof Error ? err.message : "Could not publish event.",
        "error"
      );
    }
  };

  const handleDeleteEvent = (opp: OpportunityResponse) => {
    setConfirmState({
      open: true,
      title: `Delete "${opp.title}"?`,
      description: "This permanently removes the event if no applications exist.",
      destructive: true,
      onConfirm: async () => {
        setConfirmState((s) => ({ ...s, open: false }));
        try {
          await opportunityService.delete(opp.id);
          showToast("Event deleted.", "info");
          await loadData();
        } catch (err) {
          showToast(
            err instanceof Error ? err.message : "Could not delete event.",
            "error"
          );
        }
      },
    });
  };

  const handleCompleteEvent = (opp: OpportunityResponse) => {
    setConfirmState({
      open: true,
      title: `Complete "${opp.title}"?`,
      description: `Marks event completed and credits ${opp.creditedHours} hours to eligible volunteers.`,
      onConfirm: async () => {
        setConfirmState((s) => ({ ...s, open: false }));
        try {
          await opportunityService.complete(opp.id, opp.creditedHours);
          showToast("Event completed & hours credited.", "success");
          await loadData();
        } catch (err) {
          showToast(
            err instanceof Error ? err.message : "Could not complete event.",
            "error"
          );
        }
      },
    });
  };

  const handleDecision = (appId: number, decision: "ACCEPTED" | "REJECTED") => {
    setConfirmState({
      open: true,
      title: `${decision === "ACCEPTED" ? "Approve" : "Reject"} Volunteer Application?`,
      description:
        decision === "ACCEPTED"
          ? "Approving adds this volunteer to the event roster for attendance."
          : "This application will be marked rejected.",
      destructive: decision === "REJECTED",
      onConfirm: async () => {
        setConfirmState((s) => ({ ...s, open: false }));
        try {
          await applicationService.decide(appId, decision);
          showToast(`Application ${decision.toLowerCase()}.`, "success");
          await loadData();
        } catch (err) {
          showToast(err instanceof Error ? err.message : "Action failed.", "error");
        }
      },
    });
  };

  const handleMarkAttendance = async (
    recordId: number,
    status: AttendanceStatus
  ) => {
    try {
      await participationService.updateAttendance(recordId, status);
      showToast(`Marked as ${status}.`, "success");
      await loadData();
    } catch (err) {
      showToast(
        err instanceof Error ? err.message : "Could not update attendance.",
        "error"
      );
    }
  };

  const handleUpdateHours = async (recordId: number) => {
    const val = Number(hoursDraft[recordId]);
    if (Number.isNaN(val) || val < 0) {
      showToast("Enter valid non-negative hours.", "error");
      return;
    }
    try {
      await participationService.updateHours(recordId, val);
      showToast("Hours saved.", "success");
      await loadData();
    } catch (err) {
      showToast(err instanceof Error ? err.message : "Failed to save hours.", "error");
    }
  };

  if (authLoading || loading) {
    return <LoadingSpinner label="Loading NGO dashboard..." />;
  }

  if (!user || user.role !== "NGO_ADMIN") {
    return (
      <div className="max-w-3xl mx-auto px-4 py-16">
        <EmptyState
          title="NGO Administrator Access Required"
          description="Sign in with an NGO_ADMIN account to manage your organization, events, and volunteers."
          action={
            <Link
              href="/login"
              className="inline-block rounded-xl bg-brand-600 px-5 py-2.5 text-sm font-semibold text-white"
            >
              Sign In
            </Link>
          }
        />
      </div>
    );
  }

  const pendingAppsCount = applications.filter((a) => a.status === "PENDING").length;

  const sidebarItems: SidebarItem[] = [
    { id: "overview", label: "Overview", icon: LayoutDashboard },
    { id: "profile", label: "NGO Profile", icon: Building2 },
    { id: "create", label: "Create Event", icon: PlusCircle },
    { id: "events", label: "Manage Events", icon: Calendar },
    {
      id: "applications",
      label: "Volunteer Applications",
      icon: ClipboardList,
      badge: pendingAppsCount,
    },
    { id: "attendance", label: "Attendance", icon: UserCheck },
    { id: "reports", label: "Reports", icon: BarChart3 },
  ];

  return (
    <>
      <ConfirmDialog
        open={confirmState.open}
        title={confirmState.title}
        description={confirmState.description}
        destructive={confirmState.destructive}
        onConfirm={confirmState.onConfirm}
        onCancel={() => setConfirmState((s) => ({ ...s, open: false }))}
      />

      <DashboardShell
        roleLabel="NGO Portal"
        title={ngo?.organizationName || "NGO Dashboard"}
        subtitle={ngo?.missionStatement || "Manage events, applications, and attendance."}
        items={sidebarItems}
        activeTab={activeTab}
        onTabChange={setActiveTab}
        primaryAction={
          isVerified ? (
            <button
              onClick={() => setActiveTab("create")}
              className="inline-flex items-center gap-1.5 rounded-xl bg-brand-600 px-4 py-2 text-sm font-semibold text-white hover:bg-brand-700"
            >
              <PlusCircle className="h-4 w-4" />
              Create Event
            </button>
          ) : (
            <StatusBadge value={verificationStatus} />
          )
        }
      >
        {/* Verification Status Alert */}
        {!isVerified && (
          <div
            className={`rounded-2xl border p-4 flex items-start gap-3 text-sm ${
              verificationStatus === "REJECTED"
                ? "bg-red-50 border-red-200 text-red-900"
                : "bg-amber-50 border-amber-200 text-amber-900"
            }`}
          >
            <AlertCircle className="h-5 w-5 shrink-0 mt-0.5" />
            <div>
              <p className="font-semibold">
                {verificationStatus === "REJECTED"
                  ? "NGO Verification Rejected"
                  : "Verification Pending Admin Approval"}
              </p>
              <p className="text-xs mt-1">
                {verificationStatus === "REJECTED"
                  ? `Reason: ${ngo?.rejectionReason || "Contact platform admin."}`
                  : "An administrator must verify your NGO before you can create or publish events."}
              </p>
            </div>
          </div>
        )}

        {activeTab === "overview" && (
          <div className="space-y-6">
            <div className="grid grid-cols-1 sm:grid-cols-3 gap-4">
              <div className="bg-white rounded-2xl border border-stone-200/80 p-5 shadow-sm">
                <p className="text-2xl font-extrabold text-stone-900">
                  {opportunities.length}
                </p>
                <p className="text-xs text-stone-500 mt-1">Total Events</p>
              </div>
              <div className="bg-white rounded-2xl border border-stone-200/80 p-5 shadow-sm">
                <p className="text-2xl font-extrabold text-stone-900">
                  {pendingAppsCount}
                </p>
                <p className="text-xs text-stone-500 mt-1">Pending Applications</p>
              </div>
              <div className="bg-white rounded-2xl border border-stone-200/80 p-5 shadow-sm">
                <p className="text-2xl font-extrabold text-stone-900">
                  {participations.length}
                </p>
                <p className="text-xs text-stone-500 mt-1">Approved Volunteers</p>
              </div>
            </div>
          </div>
        )}

        {activeTab === "profile" && (
          <form
            onSubmit={handleSaveNgoProfile}
            className="bg-white rounded-2xl border border-stone-200/80 p-6 shadow-sm space-y-4"
          >
            <div className="flex items-center justify-between">
              <h2 className="text-lg font-bold text-stone-900">NGO Profile</h2>
              <StatusBadge value={verificationStatus} />
            </div>
            <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
              <div>
                <label className="block text-xs font-medium text-stone-700 mb-1">
                  Organization Name *
                </label>
                <input
                  type="text"
                  required
                  value={ngoEdit.organizationName}
                  onChange={(e) =>
                    setNgoEdit({ ...ngoEdit, organizationName: e.target.value })
                  }
                  className="w-full rounded-xl border border-stone-300 px-3 py-2 text-sm"
                />
              </div>
              <div>
                <label className="block text-xs font-medium text-stone-700 mb-1">
                  Contact Email *
                </label>
                <input
                  type="email"
                  required
                  value={ngoEdit.contactEmail}
                  onChange={(e) =>
                    setNgoEdit({ ...ngoEdit, contactEmail: e.target.value })
                  }
                  className="w-full rounded-xl border border-stone-300 px-3 py-2 text-sm"
                />
              </div>
              <div>
                <label className="block text-xs font-medium text-stone-700 mb-1">
                  Phone
                </label>
                <input
                  type="text"
                  value={ngoEdit.contactPhone}
                  onChange={(e) =>
                    setNgoEdit({ ...ngoEdit, contactPhone: e.target.value })
                  }
                  className="w-full rounded-xl border border-stone-300 px-3 py-2 text-sm"
                />
              </div>
              <div>
                <label className="block text-xs font-medium text-stone-700 mb-1">
                  City
                </label>
                <input
                  type="text"
                  value={ngoEdit.city}
                  onChange={(e) => setNgoEdit({ ...ngoEdit, city: e.target.value })}
                  className="w-full rounded-xl border border-stone-300 px-3 py-2 text-sm"
                />
              </div>
            </div>
            <div>
              <label className="block text-xs font-medium text-stone-700 mb-1">
                Mission Statement
              </label>
              <input
                type="text"
                value={ngoEdit.missionStatement}
                onChange={(e) =>
                  setNgoEdit({ ...ngoEdit, missionStatement: e.target.value })
                }
                className="w-full rounded-xl border border-stone-300 px-3 py-2 text-sm"
              />
            </div>
            <button
              type="submit"
              className="rounded-xl bg-brand-600 px-5 py-2.5 text-sm font-semibold text-white hover:bg-brand-700"
            >
              Save Profile
            </button>
          </form>
        )}

        {activeTab === "create" && (
          <form
            onSubmit={handleCreateEvent}
            className="bg-white rounded-2xl border border-stone-200/80 p-6 shadow-sm space-y-4"
          >
            <h2 className="text-lg font-bold text-stone-900">Create Event</h2>
            {!isVerified ? (
              <p className="text-sm text-amber-800">
                Only verified NGOs can create and publish events.
              </p>
            ) : (
              <>
                <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
                  <div>
                    <label className="block text-xs font-medium text-stone-700 mb-1">
                      Title *
                    </label>
                    <input
                      type="text"
                      required
                      value={newEvent.title}
                      onChange={(e) =>
                        setNewEvent({ ...newEvent, title: e.target.value })
                      }
                      className="w-full rounded-xl border border-stone-300 px-3 py-2 text-sm"
                    />
                  </div>
                  <div>
                    <label className="block text-xs font-medium text-stone-700 mb-1">
                      City *
                    </label>
                    <input
                      type="text"
                      required
                      value={newEvent.city}
                      onChange={(e) =>
                        setNewEvent({ ...newEvent, city: e.target.value })
                      }
                      className="w-full rounded-xl border border-stone-300 px-3 py-2 text-sm"
                    />
                  </div>
                </div>
                <div>
                  <label className="block text-xs font-medium text-stone-700 mb-1">
                    Description *
                  </label>
                  <textarea
                    rows={2}
                    required
                    value={newEvent.description}
                    onChange={(e) =>
                      setNewEvent({ ...newEvent, description: e.target.value })
                    }
                    className="w-full rounded-xl border border-stone-300 px-3 py-2 text-sm"
                  />
                </div>
                <div>
                  <label className="block text-xs font-medium text-stone-700 mb-1">
                    Volunteer Requirements (optional)
                  </label>
                  <input
                    type="text"
                    value={newEvent.requirements}
                    onChange={(e) =>
                      setNewEvent({ ...newEvent, requirements: e.target.value })
                    }
                    placeholder="e.g., Basic dog handling, closed-toe shoes"
                    className="w-full rounded-xl border border-stone-300 px-3 py-2 text-sm"
                  />
                </div>
                <div className="grid grid-cols-2 sm:grid-cols-4 gap-3">
                  <div>
                    <label className="block text-xs font-medium text-stone-700 mb-1">
                      Category
                    </label>
                    <select
                      value={newEvent.category}
                      onChange={(e) =>
                        setNewEvent({
                          ...newEvent,
                          category: e.target.value as OpportunityCategory,
                        })
                      }
                      className="w-full rounded-xl border border-stone-300 px-3 py-2 text-sm bg-white"
                    >
                      <option value="RESCUE_OPERATION">Rescue</option>
                      <option value="SHELTER_CARE">Shelter Care</option>
                      <option value="MEDICAL_AID">Medical Aid</option>
                      <option value="ADOPTION_DRIVE">Adoption Drive</option>
                      <option value="AWARENESS">Awareness</option>
                    </select>
                  </div>
                  <div>
                    <label className="block text-xs font-medium text-stone-700 mb-1">
                      Capacity
                    </label>
                    <input
                      type="number"
                      min={1}
                      value={newEvent.maxVolunteers}
                      onChange={(e) =>
                        setNewEvent({
                          ...newEvent,
                          maxVolunteers: Number(e.target.value),
                        })
                      }
                      className="w-full rounded-xl border border-stone-300 px-3 py-2 text-sm"
                    />
                  </div>
                  <div>
                    <label className="block text-xs font-medium text-stone-700 mb-1">
                      Credited Hours
                    </label>
                    <input
                      type="number"
                      min={0}
                      step="0.5"
                      value={newEvent.creditedHours}
                      onChange={(e) =>
                        setNewEvent({
                          ...newEvent,
                          creditedHours: Number(e.target.value),
                        })
                      }
                      className="w-full rounded-xl border border-stone-300 px-3 py-2 text-sm"
                    />
                  </div>
                  <div>
                    <label className="block text-xs font-medium text-stone-700 mb-1">
                      Initial Status
                    </label>
                    <select
                      value={newEvent.status}
                      onChange={(e) =>
                        setNewEvent({
                          ...newEvent,
                          status: e.target.value as OpportunityStatus,
                        })
                      }
                      className="w-full rounded-xl border border-stone-300 px-3 py-2 text-sm bg-white"
                    >
                      <option value="UPCOMING">Publish Immediately</option>
                      <option value="DRAFT">Save as Draft</option>
                    </select>
                  </div>
                </div>
                <div className="grid grid-cols-1 sm:grid-cols-3 gap-3">
                  <div>
                    <label className="block text-xs font-medium text-stone-700 mb-1">
                      Start Date & Time
                    </label>
                    <input
                      type="datetime-local"
                      value={newEvent.startDateTime}
                      onChange={(e) =>
                        setNewEvent({ ...newEvent, startDateTime: e.target.value })
                      }
                      className="w-full rounded-xl border border-stone-300 px-3 py-2 text-sm"
                    />
                  </div>
                  <div>
                    <label className="block text-xs font-medium text-stone-700 mb-1">
                      End Date & Time
                    </label>
                    <input
                      type="datetime-local"
                      value={newEvent.endDateTime}
                      onChange={(e) =>
                        setNewEvent({ ...newEvent, endDateTime: e.target.value })
                      }
                      className="w-full rounded-xl border border-stone-300 px-3 py-2 text-sm"
                    />
                  </div>
                  <div>
                    <label className="block text-xs font-medium text-stone-700 mb-1">
                      Deadline
                    </label>
                    <input
                      type="datetime-local"
                      value={newEvent.applicationDeadline}
                      onChange={(e) =>
                        setNewEvent({
                          ...newEvent,
                          applicationDeadline: e.target.value,
                        })
                      }
                      className="w-full rounded-xl border border-stone-300 px-3 py-2 text-sm"
                    />
                  </div>
                </div>
                <button
                  type="submit"
                  className="rounded-xl bg-brand-600 px-5 py-2.5 text-sm font-semibold text-white hover:bg-brand-700"
                >
                  Save Event
                </button>
              </>
            )}
          </form>
        )}

        {activeTab === "events" && (
          <div className="bg-white rounded-2xl border border-stone-200/80 p-6 shadow-sm space-y-3">
            <h2 className="text-lg font-bold text-stone-900">Manage Events</h2>
            {opportunities.length === 0 ? (
              <EmptyState
                title="No events yet"
                description="Create your first event to start receiving volunteer applications."
              />
            ) : (
              opportunities.map((opp) => (
                <div
                  key={opp.id}
                  className="rounded-xl border border-stone-200 p-4 flex flex-wrap items-center justify-between gap-3"
                >
                  <div>
                    <p className="font-semibold text-sm text-stone-900">
                      {opp.title}
                    </p>
                    <p className="text-xs text-stone-500">
                      {opp.city} • {opp.acceptedVolunteersCount}/{opp.maxVolunteers}{" "}
                      spots • {opp.creditedHours} hrs
                    </p>
                  </div>
                  <div className="flex flex-wrap items-center gap-2">
                    <StatusBadge value={opp.status} />
                    {opp.status === "DRAFT" && isVerified && (
                      <button
                        onClick={() => handlePublishEvent(opp.id)}
                        className="inline-flex items-center gap-1 rounded-lg bg-brand-600 px-3 py-1.5 text-xs font-semibold text-white hover:bg-brand-700"
                      >
                        <Send className="h-3.5 w-3.5" />
                        Publish
                      </button>
                    )}
                    {opp.status === "UPCOMING" && (
                      <button
                        onClick={() => handleCompleteEvent(opp)}
                        className="rounded-lg bg-brand-600 px-3 py-1.5 text-xs font-semibold text-white hover:bg-brand-700"
                      >
                        Complete
                      </button>
                    )}
                    <button
                      onClick={() => handleDeleteEvent(opp)}
                      className="inline-flex items-center gap-1 rounded-lg border border-red-200 bg-red-50 px-2.5 py-1.5 text-xs font-semibold text-red-700 hover:bg-red-100"
                    >
                      <Trash2 className="h-3.5 w-3.5" />
                      Delete
                    </button>
                  </div>
                </div>
              ))
            )}
          </div>
        )}

        {activeTab === "applications" && (
          <div className="bg-white rounded-2xl border border-stone-200/80 p-6 shadow-sm space-y-3">
            <h2 className="text-lg font-bold text-stone-900">
              Volunteer Applications
            </h2>
            {applications.length === 0 ? (
              <EmptyState
                title="No applications received"
                description="Applications from volunteers will appear here for review."
              />
            ) : (
              applications.map((app) => (
                <div
                  key={app.id}
                  className="rounded-xl border border-stone-200 p-4 flex flex-wrap items-center justify-between gap-3"
                >
                  <div>
                    <p className="font-semibold text-sm text-stone-900">
                      {app.volunteerName} —{" "}
                      <span className="text-brand-700">{app.opportunityTitle}</span>
                    </p>
                    <p className="text-xs text-stone-500">{app.volunteerEmail}</p>
                    {app.motivationNote && (
                      <p className="text-xs text-stone-600 mt-1">
                        “{app.motivationNote}”
                      </p>
                    )}
                  </div>
                  <div className="flex items-center gap-2">
                    <StatusBadge value={app.status} />
                    {app.status === "PENDING" && (
                      <>
                        <button
                          onClick={() => handleDecision(app.id, "ACCEPTED")}
                          className="inline-flex items-center gap-1 rounded-lg bg-brand-600 px-3 py-1.5 text-xs font-semibold text-white hover:bg-brand-700"
                        >
                          <CheckCircle2 className="h-3.5 w-3.5" />
                          Approve
                        </button>
                        <button
                          onClick={() => handleDecision(app.id, "REJECTED")}
                          className="inline-flex items-center gap-1 rounded-lg border border-red-200 bg-red-50 px-3 py-1.5 text-xs font-semibold text-red-700 hover:bg-red-100"
                        >
                          <XCircle className="h-3.5 w-3.5" />
                          Reject
                        </button>
                      </>
                    )}
                  </div>
                </div>
              ))
            )}
          </div>
        )}

        {activeTab === "attendance" && (
          <div className="bg-white rounded-2xl border border-stone-200/80 p-6 shadow-sm overflow-x-auto">
            <h2 className="text-lg font-bold text-stone-900 mb-4">
              Mark Volunteer Attendance
            </h2>
            {participations.length === 0 ? (
              <EmptyState
                title="No approved volunteers yet"
                description="Approve volunteer applications first to mark attendance."
              />
            ) : (
              <table className="w-full text-left text-sm">
                <thead>
                  <tr className="border-b border-stone-200 text-xs uppercase text-stone-500">
                    <th className="py-2 pr-4">Volunteer</th>
                    <th className="py-2 pr-4">Event</th>
                    <th className="py-2 pr-4">Status</th>
                    <th className="py-2 pr-4">Hours</th>
                    <th className="py-2">Mark Attendance</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-stone-100">
                  {participations.map((rec) => (
                    <tr key={rec.id}>
                      <td className="py-3 pr-4 font-medium text-stone-900">
                        {rec.volunteerName}
                      </td>
                      <td className="py-3 pr-4 text-stone-600">
                        {rec.opportunityTitle}
                      </td>
                      <td className="py-3 pr-4">
                        <StatusBadge value={rec.attendanceStatus} />
                      </td>
                      <td className="py-3 pr-4">
                        <div className="flex items-center gap-1.5">
                          <input
                            type="number"
                            min={0}
                            step="0.5"
                            value={hoursDraft[rec.id] ?? String(rec.hoursLogged)}
                            onChange={(e) =>
                              setHoursDraft({
                                ...hoursDraft,
                                [rec.id]: e.target.value,
                              })
                            }
                            className="w-16 rounded-lg border border-stone-300 px-2 py-1 text-xs"
                          />
                          <button
                            onClick={() => handleUpdateHours(rec.id)}
                            className="rounded-lg border border-stone-300 px-2 py-1 text-xs font-semibold"
                          >
                            Save
                          </button>
                        </div>
                      </td>
                      <td className="py-3">
                        <div className="flex gap-1.5">
                          <button
                            onClick={() => handleMarkAttendance(rec.id, "PRESENT")}
                            className="rounded-lg bg-brand-600 px-2.5 py-1 text-xs font-semibold text-white hover:bg-brand-700"
                          >
                            Present
                          </button>
                          <button
                            onClick={() => handleMarkAttendance(rec.id, "ABSENT")}
                            className="rounded-lg border border-red-200 bg-red-50 px-2.5 py-1 text-xs font-semibold text-red-700 hover:bg-red-100"
                          >
                            Absent
                          </button>
                        </div>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            )}
          </div>
        )}

        {activeTab === "reports" && (
          <div className="bg-white rounded-2xl border border-stone-200/80 p-6 shadow-sm space-y-4">
            <h2 className="text-lg font-bold text-stone-900">
              Event Participation Report
            </h2>
            <div className="grid grid-cols-1 sm:grid-cols-3 gap-4">
              <div className="rounded-xl bg-cream-50 border border-stone-200 p-4">
                <p className="text-xs text-stone-500">Present / Completed</p>
                <p className="mt-1 text-xl font-bold text-stone-900">
                  {
                    participations.filter(
                      (p) =>
                        p.attendanceStatus === "PRESENT" ||
                        p.attendanceStatus === "COMPLETED"
                    ).length
                  }
                </p>
              </div>
              <div className="rounded-xl bg-cream-50 border border-stone-200 p-4">
                <p className="text-xs text-stone-500">Absent / No Show</p>
                <p className="mt-1 text-xl font-bold text-stone-900">
                  {
                    participations.filter(
                      (p) =>
                        p.attendanceStatus === "ABSENT" ||
                        p.attendanceStatus === "NO_SHOW"
                    ).length
                  }
                </p>
              </div>
              <div className="rounded-xl bg-cream-50 border border-stone-200 p-4">
                <p className="text-xs text-stone-500">Total Hours Logged</p>
                <p className="mt-1 text-xl font-bold text-stone-900">
                  {participations.reduce((s, p) => s + p.hoursLogged, 0)} hrs
                </p>
              </div>
            </div>
          </div>
        )}
      </DashboardShell>
    </>
  );
}

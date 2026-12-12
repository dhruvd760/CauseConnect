"use client";

import React, { useEffect, useState } from "react";
import Link from "next/link";
import {
  Building2,
  Plus,
  CheckCircle2,
  XCircle,
  Users,
  Calendar,
  Award,
  Pencil,
  X,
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
  ParticipationRecordResponse,
  UrgencyLevel,
  VolunteerApplicationResponse,
} from "@/types/api";
import { StatusBadge } from "@/components/StatusBadge";
import { LoadingSpinner } from "@/components/LoadingSpinner";
import { EmptyState } from "@/components/EmptyState";
import { ConfirmDialog } from "@/components/ConfirmDialog";

export default function NgoDashboardPage() {
  const { user, loading: authLoading, demoMode } = useAuth();
  const { showToast } = useToast();

  const [ngo, setNgo] = useState<NgoProfileResponse | null>(null);
  const [opportunities, setOpportunities] = useState<OpportunityResponse[]>([]);
  const [participations, setParticipations] = useState<ParticipationRecordResponse[]>([]);
  const [selectedOppId, setSelectedOppId] = useState<number | null>(null);
  const [oppApplications, setOppApplications] = useState<VolunteerApplicationResponse[]>([]);
  const [loading, setLoading] = useState(true);
  const [showCreateForm, setShowCreateForm] = useState(false);
  const [showEditNgo, setShowEditNgo] = useState(false);
  const [hoursDraft, setHoursDraft] = useState<Record<number, string>>({});

  const [ngoEdit, setNgoEdit] = useState({
    organizationName: "",
    missionStatement: "",
    contactEmail: "",
    contactPhone: "",
    city: "",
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

  const [newOpp, setNewOpp] = useState({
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
  });

  const loadData = async () => {
    setLoading(true);
    try {
      const [ngoRes, oppRes, partRes] = await Promise.all([
        ngoService.getMyNgo(),
        opportunityService.search({ size: 50 }),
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
      const myOpps =
        user?.role === "ADMIN"
          ? oppRes.content
          : oppRes.content.filter((o) => o.ngoId === ngoRes.id);
      setOpportunities(myOpps);
      setParticipations(partRes.content);
      const draft: Record<number, string> = {};
      partRes.content.forEach((p) => {
        draft[p.id] = String(p.hoursLogged);
      });
      setHoursDraft(draft);
      if (myOpps.length > 0 && !selectedOppId) {
        loadApplicationsForOpp(myOpps[0].id);
      } else if (myOpps.length === 0) {
        setSelectedOppId(null);
        setOppApplications([]);
      }
    } catch (err) {
      showToast(
        err instanceof Error ? err.message : "Failed to load NGO dashboard.",
        "error"
      );
    } finally {
      setLoading(false);
    }
  };

  const loadApplicationsForOpp = async (oppId: number) => {
    setSelectedOppId(oppId);
    try {
      const res = await applicationService.getOpportunityApplications(oppId, 0, 50);
      setOppApplications(res.content);
    } catch (err) {
      showToast(
        err instanceof Error ? err.message : "Could not load applications.",
        "error"
      );
    }
  };

  useEffect(() => {
    if (authLoading) return;
    if (user?.role === "NGO_ADMIN" || user?.role === "ADMIN") {
      loadData();
    } else {
      setLoading(false);
    }
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [user, authLoading, demoMode]);

  const handleSaveNgoProfile = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!ngo) return;
    try {
      const updated = await ngoService.updateNgo(ngo.id, ngoEdit);
      setNgo(updated);
      setShowEditNgo(false);
      showToast("NGO profile updated.", "success");
    } catch (err) {
      showToast(
        err instanceof Error ? err.message : "Failed to update NGO profile.",
        "error"
      );
    }
  };

  const handleCreateOpportunity = async (e: React.FormEvent) => {
    e.preventDefault();
    try {
      const created = await opportunityService.create({
        ...newOpp,
        startDateTime: `${newOpp.startDateTime}:00`,
        endDateTime: `${newOpp.endDateTime}:00`,
        applicationDeadline: `${newOpp.applicationDeadline}:00`,
      });
      setOpportunities((prev) => [created, ...prev]);
      setShowCreateForm(false);
      showToast(`Opportunity "${created.title}" published!`, "success");
    } catch (err) {
      showToast(
        err instanceof Error ? err.message : "Failed to create opportunity.",
        "error"
      );
    }
  };

  const handleDecision = (appId: number, decision: "ACCEPTED" | "REJECTED") => {
    setConfirmState({
      open: true,
      title: `${decision === "ACCEPTED" ? "Accept" : "Reject"} Application?`,
      description:
        decision === "ACCEPTED"
          ? "Accepting will create a participation record for this volunteer."
          : "This volunteer's application will be marked as rejected.",
      destructive: decision === "REJECTED",
      onConfirm: async () => {
        setConfirmState((s) => ({ ...s, open: false }));
        try {
          await applicationService.decide(
            appId,
            decision,
            decision === "ACCEPTED" ? "Approved by NGO" : "Not selected this time"
          );
          showToast(`Application ${decision.toLowerCase()}.`, "success");
          if (selectedOppId) await loadApplicationsForOpp(selectedOppId);
          await loadData();
        } catch (err) {
          showToast(
            err instanceof Error ? err.message : "Action failed.",
            "error"
          );
        }
      },
    });
  };

  const handleCompleteOpportunity = (opp: OpportunityResponse) => {
    setConfirmState({
      open: true,
      title: "Complete Opportunity & Credit Hours?",
      description: `This will mark "${opp.title}" as COMPLETED and credit ${opp.creditedHours} verified hours to all eligible accepted volunteers.`,
      onConfirm: async () => {
        setConfirmState((s) => ({ ...s, open: false }));
        try {
          await opportunityService.complete(
            opp.id,
            opp.creditedHours,
            "Completed and verified by NGO."
          );
          showToast("Opportunity completed & hours credited!", "success");
          await loadData();
        } catch (err) {
          showToast(
            err instanceof Error ? err.message : "Could not complete opportunity.",
            "error"
          );
        }
      },
    });
  };

  const handleUpdateHours = async (partId: number) => {
    const val = Number(hoursDraft[partId]);
    if (Number.isNaN(val) || val < 0) {
      showToast("Please enter a valid non-negative number of hours.", "error");
      return;
    }
    try {
      const updated = await participationService.updateHours(partId, val);
      setParticipations((prev) =>
        prev.map((p) => (p.id === partId ? updated : p))
      );
      showToast("Hours updated.", "success");
    } catch (err) {
      showToast(
        err instanceof Error ? err.message : "Failed to update hours.",
        "error"
      );
    }
  };

  const handleUpdateAttendance = async (
    partId: number,
    attendanceStatus: AttendanceStatus
  ) => {
    try {
      const updated = await participationService.updateAttendance(
        partId,
        attendanceStatus
      );
      setParticipations((prev) =>
        prev.map((p) => (p.id === partId ? updated : p))
      );
      showToast("Attendance updated.", "success");
    } catch (err) {
      showToast(
        err instanceof Error ? err.message : "Failed to update attendance.",
        "error"
      );
    }
  };

  if (authLoading || loading) {
    return <LoadingSpinner label="Loading NGO dashboard..." />;
  }

  if (!user || (user.role !== "NGO_ADMIN" && user.role !== "ADMIN")) {
    return (
      <div className="max-w-3xl mx-auto px-4 py-16">
        <EmptyState
          title="NGO Administrator Access Required"
          description="Sign in with an NGO_ADMIN account to manage opportunities, applications, and participation records."
          action={
            <Link
              href="/login"
              className="inline-block rounded-xl bg-brand-600 px-5 py-2.5 text-sm font-semibold text-white hover:bg-brand-700"
            >
              Go to Sign In
            </Link>
          }
        />
      </div>
    );
  }

  return (
    <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-10 space-y-8">
      <ConfirmDialog
        open={confirmState.open}
        title={confirmState.title}
        description={confirmState.description}
        destructive={confirmState.destructive}
        onConfirm={confirmState.onConfirm}
        onCancel={() => setConfirmState((s) => ({ ...s, open: false }))}
      />

      {/* NGO Header */}
      <div className="bg-white rounded-3xl border border-stone-200/80 p-6 sm:p-8 shadow-sm flex flex-col md:flex-row md:items-center justify-between gap-6">
        <div className="flex items-start gap-4">
          <div className="h-12 w-12 rounded-2xl bg-brand-600 text-white flex items-center justify-center shrink-0">
            <Building2 className="h-6 w-6" />
          </div>
          <div>
            <div className="flex items-center gap-2">
              <h1 className="text-2xl font-bold text-stone-900">
                {ngo?.organizationName || "NGO Dashboard"}
              </h1>
              {ngo?.verified && (
                <span className="rounded-full bg-brand-50 border border-brand-200 px-2.5 py-0.5 text-xs font-semibold text-brand-700">
                  Verified NGO
                </span>
              )}
            </div>
            <p className="text-sm text-stone-600 mt-1">
              {ngo?.missionStatement || ngo?.city}
            </p>
          </div>
        </div>

        <div className="flex flex-wrap gap-2.5">
          <button
            onClick={() => setShowEditNgo(!showEditNgo)}
            className="inline-flex items-center gap-1.5 rounded-xl border border-stone-300 bg-white px-4 py-2.5 text-sm font-semibold text-stone-700 hover:bg-stone-50"
          >
            <Pencil className="h-4 w-4" />
            {showEditNgo ? "Cancel Edit" : "Edit NGO Profile"}
          </button>
          <button
            onClick={() => setShowCreateForm(!showCreateForm)}
            className="inline-flex items-center gap-2 rounded-xl bg-brand-600 px-4 py-2.5 text-sm font-semibold text-white hover:bg-brand-700"
          >
            {showCreateForm ? <X className="h-4 w-4" /> : <Plus className="h-4 w-4" />}
            {showCreateForm ? "Close Form" : "Publish Opportunity"}
          </button>
        </div>
      </div>

      {/* Edit NGO Form */}
      {showEditNgo && (
        <form
          onSubmit={handleSaveNgoProfile}
          className="bg-white rounded-2xl border border-brand-200 p-6 shadow-sm space-y-4"
        >
          <h2 className="text-lg font-bold text-stone-900">Edit NGO Profile</h2>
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
                Contact Phone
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
            Save NGO Profile
          </button>
        </form>
      )}

      {/* Stats */}
      <div className="grid grid-cols-1 sm:grid-cols-3 gap-4">
        {[
          { label: "Published Opportunities", value: opportunities.length, icon: Calendar },
          { label: "Participation Records", value: participations.length, icon: Users },
          {
            label: "Completed Initiatives",
            value: opportunities.filter((o) => o.status === "COMPLETED").length,
            icon: Award,
          },
        ].map((stat) => (
          <div
            key={stat.label}
            className="bg-white rounded-2xl border border-stone-200/80 p-5 shadow-sm flex items-center gap-4"
          >
            <div className="h-11 w-11 rounded-xl bg-brand-50 text-brand-700 flex items-center justify-center">
              <stat.icon className="h-5 w-5" />
            </div>
            <div>
              <p className="text-2xl font-extrabold text-stone-900">{stat.value}</p>
              <p className="text-xs font-medium text-stone-500">{stat.label}</p>
            </div>
          </div>
        ))}
      </div>

      {/* Create Opportunity Form */}
      {showCreateForm && (
        <form
          onSubmit={handleCreateOpportunity}
          className="bg-white rounded-2xl border border-brand-200 p-6 shadow-sm space-y-4"
        >
          <h2 className="text-lg font-bold text-stone-900">
            Create New Volunteering Opportunity
          </h2>
          <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
            <div>
              <label className="block text-xs font-medium text-stone-700 mb-1">
                Title *
              </label>
              <input
                type="text"
                required
                value={newOpp.title}
                onChange={(e) => setNewOpp({ ...newOpp, title: e.target.value })}
                placeholder="Weekend Shelter Cleaning"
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
                value={newOpp.city}
                onChange={(e) => setNewOpp({ ...newOpp, city: e.target.value })}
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
              value={newOpp.description}
              onChange={(e) => setNewOpp({ ...newOpp, description: e.target.value })}
              className="w-full rounded-xl border border-stone-300 px-3 py-2 text-sm"
            />
          </div>

          <div className="grid grid-cols-2 sm:grid-cols-4 gap-3">
            <div>
              <label className="block text-xs font-medium text-stone-700 mb-1">
                Category
              </label>
              <select
                value={newOpp.category}
                onChange={(e) =>
                  setNewOpp({ ...newOpp, category: e.target.value as OpportunityCategory })
                }
                className="w-full rounded-xl border border-stone-300 px-3 py-2 text-sm bg-white"
              >
                <option value="RESCUE_OPERATION">Rescue Operation</option>
                <option value="SHELTER_CARE">Shelter Care</option>
                <option value="MEDICAL_AID">Medical Aid</option>
                <option value="ADOPTION_DRIVE">Adoption Drive</option>
                <option value="AWARENESS">Awareness</option>
              </select>
            </div>
            <div>
              <label className="block text-xs font-medium text-stone-700 mb-1">
                Urgency
              </label>
              <select
                value={newOpp.urgency}
                onChange={(e) =>
                  setNewOpp({ ...newOpp, urgency: e.target.value as UrgencyLevel })
                }
                className="w-full rounded-xl border border-stone-300 px-3 py-2 text-sm bg-white"
              >
                <option value="NORMAL">Normal</option>
                <option value="HIGH">High</option>
                <option value="EMERGENCY">Emergency</option>
              </select>
            </div>
            <div>
              <label className="block text-xs font-medium text-stone-700 mb-1">
                Max Volunteers
              </label>
              <input
                type="number"
                min={1}
                value={newOpp.maxVolunteers}
                onChange={(e) =>
                  setNewOpp({ ...newOpp, maxVolunteers: Number(e.target.value) })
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
                value={newOpp.creditedHours}
                onChange={(e) =>
                  setNewOpp({ ...newOpp, creditedHours: Number(e.target.value) })
                }
                className="w-full rounded-xl border border-stone-300 px-3 py-2 text-sm"
              />
            </div>
          </div>

          <div className="grid grid-cols-1 sm:grid-cols-3 gap-3">
            <div>
              <label className="block text-xs font-medium text-stone-700 mb-1">
                Start Date & Time
              </label>
              <input
                type="datetime-local"
                value={newOpp.startDateTime}
                onChange={(e) =>
                  setNewOpp({ ...newOpp, startDateTime: e.target.value })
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
                value={newOpp.endDateTime}
                onChange={(e) => setNewOpp({ ...newOpp, endDateTime: e.target.value })}
                className="w-full rounded-xl border border-stone-300 px-3 py-2 text-sm"
              />
            </div>
            <div>
              <label className="block text-xs font-medium text-stone-700 mb-1">
                Application Deadline
              </label>
              <input
                type="datetime-local"
                value={newOpp.applicationDeadline}
                onChange={(e) =>
                  setNewOpp({ ...newOpp, applicationDeadline: e.target.value })
                }
                className="w-full rounded-xl border border-stone-300 px-3 py-2 text-sm"
              />
            </div>
          </div>

          <button
            type="submit"
            className="rounded-xl bg-brand-600 px-5 py-2.5 text-sm font-semibold text-white hover:bg-brand-700"
          >
            Publish Opportunity
          </button>
        </form>
      )}

      {/* Opportunities + Applications */}
      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
        <div className="bg-white rounded-2xl border border-stone-200/80 p-6 shadow-sm">
          <h2 className="text-lg font-bold text-stone-900 mb-4">
            Our Opportunities
          </h2>
          {opportunities.length === 0 ? (
            <p className="text-sm text-stone-500">No opportunities published yet.</p>
          ) : (
            <div className="space-y-3">
              {opportunities.map((opp) => (
                <div
                  key={opp.id}
                  className={`rounded-xl border p-4 transition-colors ${
                    selectedOppId === opp.id
                      ? "border-brand-400 bg-brand-50/40"
                      : "border-stone-200"
                  }`}
                >
                  <div className="flex items-start justify-between gap-2">
                    <div>
                      <p className="font-semibold text-sm text-stone-900">
                        {opp.title}
                      </p>
                      <p className="text-xs text-stone-500 mt-0.5">
                        {opp.city} • {opp.acceptedVolunteersCount}/{opp.maxVolunteers}{" "}
                        volunteers • {opp.creditedHours} hrs
                      </p>
                    </div>
                    <StatusBadge value={opp.status} />
                  </div>
                  <div className="mt-3 flex flex-wrap gap-2">
                    <button
                      onClick={() => loadApplicationsForOpp(opp.id)}
                      className="rounded-lg border border-stone-300 bg-white px-3 py-1.5 text-xs font-semibold text-stone-700 hover:bg-stone-50"
                    >
                      View Applications
                    </button>
                    {opp.status !== "COMPLETED" && (
                      <button
                        onClick={() => handleCompleteOpportunity(opp)}
                        className="rounded-lg bg-brand-600 px-3 py-1.5 text-xs font-semibold text-white hover:bg-brand-700"
                      >
                        Complete & Credit Hours
                      </button>
                    )}
                  </div>
                </div>
              ))}
            </div>
          )}
        </div>

        <div className="bg-white rounded-2xl border border-stone-200/80 p-6 shadow-sm">
          <h2 className="text-lg font-bold text-stone-900 mb-4">
            Volunteer Applications
          </h2>
          {oppApplications.length === 0 ? (
            <EmptyState
              title="No applications for selected opportunity"
              description="Select an opportunity from Our Opportunities to review incoming volunteer applications."
            />
          ) : (
            <div className="space-y-3">
              {oppApplications.map((app) => (
                <div
                  key={app.id}
                  className="rounded-xl border border-stone-200 p-4 space-y-2"
                >
                  <div className="flex items-start justify-between gap-2">
                    <div>
                      <p className="font-semibold text-sm text-stone-900">
                        {app.volunteerName}
                      </p>
                      <p className="text-xs text-stone-500">{app.volunteerEmail}</p>
                    </div>
                    <StatusBadge value={app.status} />
                  </div>
                  {app.motivationNote && (
                    <p className="text-xs text-stone-600 bg-cream-50 rounded-lg p-2.5">
                      “{app.motivationNote}”
                    </p>
                  )}
                  {app.status === "PENDING" && (
                    <div className="flex gap-2 pt-1">
                      <button
                        onClick={() => handleDecision(app.id, "ACCEPTED")}
                        className="inline-flex items-center gap-1 rounded-lg bg-brand-600 px-3 py-1.5 text-xs font-semibold text-white hover:bg-brand-700"
                      >
                        <CheckCircle2 className="h-3.5 w-3.5" />
                        Accept
                      </button>
                      <button
                        onClick={() => handleDecision(app.id, "REJECTED")}
                        className="inline-flex items-center gap-1 rounded-lg border border-red-200 bg-red-50 px-3 py-1.5 text-xs font-semibold text-red-700 hover:bg-red-100"
                      >
                        <XCircle className="h-3.5 w-3.5" />
                        Reject
                      </button>
                    </div>
                  )}
                </div>
              ))}
            </div>
          )}
        </div>
      </div>

      {/* Participation Records */}
      <div className="bg-white rounded-2xl border border-stone-200/80 p-6 shadow-sm">
        <h2 className="text-lg font-bold text-stone-900 mb-4">
          Participation Records
        </h2>
        {participations.length === 0 ? (
          <p className="text-sm text-stone-500">No participation records yet.</p>
        ) : (
          <div className="overflow-x-auto">
            <table className="w-full text-left text-sm">
              <thead>
                <tr className="border-b border-stone-200 text-xs uppercase text-stone-500">
                  <th className="py-2.5 pr-4">Volunteer</th>
                  <th className="py-2.5 pr-4">Opportunity</th>
                  <th className="py-2.5 pr-4">Hours</th>
                  <th className="py-2.5 pr-4">Status</th>
                  <th className="py-2.5">Update Attendance</th>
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
                      <div className="flex items-center gap-1.5">
                        <input
                          type="number"
                          min={0}
                          step="0.5"
                          value={hoursDraft[rec.id] ?? String(rec.hoursLogged)}
                          onChange={(e) =>
                            setHoursDraft({ ...hoursDraft, [rec.id]: e.target.value })
                          }
                          className="w-20 rounded-lg border border-stone-300 px-2 py-1 text-xs"
                        />
                        <button
                          onClick={() => handleUpdateHours(rec.id)}
                          className="rounded-lg border border-stone-300 px-2 py-1 text-xs font-semibold text-stone-700 hover:bg-stone-50"
                        >
                          Save
                        </button>
                      </div>
                    </td>
                    <td className="py-3 pr-4">
                      <StatusBadge value={rec.attendanceStatus} />
                    </td>
                    <td className="py-3">
                      <select
                        value={rec.attendanceStatus}
                        onChange={(e) =>
                          handleUpdateAttendance(
                            rec.id,
                            e.target.value as AttendanceStatus
                          )
                        }
                        className="rounded-lg border border-stone-300 px-2.5 py-1 text-xs bg-white"
                      >
                        <option value="REGISTERED">REGISTERED</option>
                        <option value="ATTENDED">ATTENDED</option>
                        <option value="COMPLETED">COMPLETED</option>
                        <option value="NO_SHOW">NO_SHOW</option>
                      </select>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>
    </div>
  );
}

"use client";

import React, { useEffect, useState } from "react";
import Link from "next/link";
import {
  LayoutDashboard,
  Calendar,
  Building2,
  ClipboardList,
  Award,
  User,
  Undo2,
  MapPin,
} from "lucide-react";
import { useAuth } from "@/hooks/useAuth";
import { useToast } from "@/hooks/useToast";
import { participationService } from "@/services/participationService";
import { applicationService } from "@/services/applicationService";
import { opportunityService } from "@/services/opportunityService";
import { ngoService } from "@/services/ngoService";
import {
  NgoProfileResponse,
  OpportunityResponse,
  ParticipationRecordResponse,
  VolunteerApplicationResponse,
} from "@/types/api";
import { DashboardShell, SidebarItem } from "@/components/DashboardShell";
import { StatusBadge } from "@/components/StatusBadge";
import { LoadingSpinner } from "@/components/LoadingSpinner";
import { EmptyState } from "@/components/EmptyState";
import { OpportunityCard } from "@/features/opportunities/OpportunityCard";

export default function VolunteerDashboardPage() {
  const { user, loading: authLoading } = useAuth();
  const { showToast } = useToast();

  const [activeTab, setActiveTab] = useState("overview");
  const [applications, setApplications] = useState<VolunteerApplicationResponse[]>([]);
  const [participations, setParticipations] = useState<ParticipationRecordResponse[]>([]);
  const [events, setEvents] = useState<OpportunityResponse[]>([]);
  const [ngos, setNgos] = useState<NgoProfileResponse[]>([]);
  const [loading, setLoading] = useState(true);

  const loadData = async () => {
    setLoading(true);
    try {
      const [appsRes, partRes, oppRes, ngoRes] = await Promise.all([
        applicationService.getMyApplications(0, 30),
        participationService.getMyParticipations(0, 30),
        opportunityService.getUpcoming(0, 12),
        ngoService.getVerifiedNgos(0, 12),
      ]);
      setApplications(appsRes.content);
      setParticipations(partRes.content);
      setEvents(oppRes.content);
      setNgos(ngoRes.content);
    } catch (err) {
      showToast(
        err instanceof Error ? err.message : "Failed to load volunteer dashboard.",
        "error"
      );
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    if (authLoading) return;
    if (user) {
      loadData();
    } else {
      setLoading(false);
    }
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [user, authLoading]);

  const handleWithdraw = async (appId: number) => {
    try {
      const updated = await applicationService.withdraw(appId);
      setApplications((prev) => prev.map((a) => (a.id === appId ? updated : a)));
      showToast("Application withdrawn.", "info");
    } catch (err) {
      showToast(
        err instanceof Error ? err.message : "Could not withdraw application.",
        "error"
      );
    }
  };

  if (authLoading || loading) {
    return <LoadingSpinner label="Loading volunteer dashboard..." />;
  }

  if (!user) {
    return (
      <div className="max-w-3xl mx-auto px-4 py-16">
        <EmptyState
          title="Sign in to view your Volunteer Dashboard"
          description="Browse events, track applications, and view your attendance history."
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

  const completedActivities = participations.filter(
    (p) => p.attendanceStatus === "COMPLETED" || p.attendanceStatus === "PRESENT"
  );
  const totalHours = completedActivities.reduce((s, p) => s + p.hoursLogged, 0);

  const sidebarItems: SidebarItem[] = [
    { id: "overview", label: "Overview", icon: LayoutDashboard },
    { id: "events", label: "Browse Events", icon: Calendar },
    { id: "ngos", label: "Browse NGOs", icon: Building2 },
    {
      id: "applications",
      label: "My Applications",
      icon: ClipboardList,
      badge: applications.filter((a) => a.status === "PENDING").length,
    },
    { id: "activities", label: "My Activities", icon: Award },
  ];

  return (
    <DashboardShell
      roleLabel="Volunteer Portal"
      title={`Welcome, ${user.fullName}`}
      subtitle={`${user.city ? `${user.city} • ` : ""}${totalHours} verified hours served`}
      items={sidebarItems}
      activeTab={activeTab}
      onTabChange={setActiveTab}
      primaryAction={
        <div className="flex gap-2">
          <button
            onClick={() => setActiveTab("events")}
            className="rounded-xl bg-brand-600 px-4 py-2 text-sm font-semibold text-white hover:bg-brand-700"
          >
            Browse Events
          </button>
          <Link
            href="/profile"
            className="inline-flex items-center gap-1.5 rounded-xl border border-stone-300 px-3.5 py-2 text-sm font-medium text-stone-700 hover:bg-stone-50"
          >
            <User className="h-4 w-4" />
            Profile
          </Link>
        </div>
      }
    >
      {activeTab === "overview" && (
        <div className="space-y-6">
          <div className="grid grid-cols-1 sm:grid-cols-3 gap-4">
            <div className="bg-white rounded-2xl border border-stone-200/80 p-5 shadow-sm">
              <p className="text-2xl font-extrabold text-stone-900">
                {totalHours} hrs
              </p>
              <p className="text-xs text-stone-500 mt-1">Verified Hours Served</p>
            </div>
            <div className="bg-white rounded-2xl border border-stone-200/80 p-5 shadow-sm">
              <p className="text-2xl font-extrabold text-stone-900">
                {applications.filter((a) => a.status === "ACCEPTED").length}
              </p>
              <p className="text-xs text-stone-500 mt-1">Approved Events</p>
            </div>
            <div className="bg-white rounded-2xl border border-stone-200/80 p-5 shadow-sm">
              <p className="text-2xl font-extrabold text-stone-900">
                {completedActivities.length}
              </p>
              <p className="text-xs text-stone-500 mt-1">Completed Activities</p>
            </div>
          </div>

          <div className="bg-white rounded-2xl border border-stone-200/80 p-6 shadow-sm">
            <h2 className="text-base font-bold text-stone-900 mb-3">
              Profile Summary
            </h2>
            <p className="text-sm text-stone-600">
              <strong>Email:</strong> {user.email} • <strong>City:</strong>{" "}
              {user.city || "Not set"} • <strong>Skills:</strong>{" "}
              {user.skills || "None listed"}
            </p>
          </div>
        </div>
      )}

      {activeTab === "events" && (
        <div className="space-y-4">
          <div className="flex items-center justify-between">
            <h2 className="text-lg font-bold text-stone-900">Published Events</h2>
            <Link
              href="/opportunities"
              className="text-xs font-semibold text-brand-700 hover:underline"
            >
              Open Full Search & Filters →
            </Link>
          </div>
          {events.length === 0 ? (
            <EmptyState
              title="No published events"
              description="Check back soon for new volunteering opportunities."
            />
          ) : (
            <div className="grid grid-cols-1 md:grid-cols-2 gap-5">
              {events.map((opp) => (
                <OpportunityCard key={opp.id} opportunity={opp} />
              ))}
            </div>
          )}
        </div>
      )}

      {activeTab === "ngos" && (
        <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
          {ngos.length === 0 ? (
            <EmptyState title="No verified NGOs yet" description="Verified NGOs will appear here." />
          ) : (
            ngos.map((ngo) => (
              <div
                key={ngo.id}
                className="bg-white rounded-2xl border border-stone-200/80 p-5 shadow-sm space-y-2"
              >
                <div className="flex items-center justify-between">
                  <h3 className="font-bold text-stone-900">{ngo.organizationName}</h3>
                  <StatusBadge value="VERIFIED" />
                </div>
                <p className="text-sm text-stone-600">
                  {ngo.missionStatement || ngo.description}
                </p>
                <p className="text-xs text-stone-500 flex items-center gap-1 pt-2">
                  <MapPin className="h-3.5 w-3.5 text-brand-600" />
                  {ngo.city || "India"}
                </p>
              </div>
            ))
          )}
        </div>
      )}

      {activeTab === "applications" && (
        <div className="bg-white rounded-2xl border border-stone-200/80 p-6 shadow-sm space-y-3">
          <h2 className="text-lg font-bold text-stone-900">My Applications</h2>
          {applications.length === 0 ? (
            <EmptyState
              title="No applications yet"
              description="Browse events and apply to your first volunteering activity."
            />
          ) : (
            applications.map((app) => (
              <div
                key={app.id}
                className="rounded-xl border border-stone-200 p-4 flex flex-wrap items-center justify-between gap-3"
              >
                <div>
                  <Link
                    href={`/opportunities/${app.opportunityId}`}
                    className="font-semibold text-sm text-stone-900 hover:text-brand-700"
                  >
                    {app.opportunityTitle}
                  </Link>
                  <p className="text-xs text-stone-500">{app.ngoName}</p>
                </div>
                <div className="flex items-center gap-2">
                  <StatusBadge value={app.status} />
                  {app.status === "PENDING" && (
                    <button
                      onClick={() => handleWithdraw(app.id)}
                      className="inline-flex items-center gap-1 rounded-lg border border-stone-300 px-2.5 py-1 text-xs font-medium text-stone-700 hover:bg-stone-50"
                    >
                      <Undo2 className="h-3.5 w-3.5" />
                      Withdraw
                    </button>
                  )}
                </div>
              </div>
            ))
          )}
        </div>
      )}

      {activeTab === "activities" && (
        <div className="bg-white rounded-2xl border border-stone-200/80 p-6 shadow-sm space-y-3">
          <h2 className="text-lg font-bold text-stone-900">
            Attendance & Activity History
          </h2>
          {participations.length === 0 ? (
            <EmptyState
              title="No activities yet"
              description="Approved events and your attendance records will appear here."
            />
          ) : (
            participations.map((rec) => (
              <div
                key={rec.id}
                className="rounded-xl border border-stone-200 p-4 flex flex-wrap items-center justify-between gap-3"
              >
                <div>
                  <p className="font-semibold text-sm text-stone-900">
                    {rec.opportunityTitle}
                  </p>
                  <p className="text-xs text-stone-500">
                    {rec.ngoName} • {rec.hoursLogged} hrs logged
                  </p>
                </div>
                <StatusBadge value={rec.attendanceStatus} />
              </div>
            ))
          )}
        </div>
      )}
    </DashboardShell>
  );
}

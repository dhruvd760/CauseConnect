"use client";

import React, { useEffect, useState } from "react";
import Link from "next/link";
import { MapPin, ArrowRight, Undo2 } from "lucide-react";
import { useAuth } from "@/hooks/useAuth";
import { useToast } from "@/hooks/useToast";
import { participationService } from "@/services/participationService";
import { applicationService } from "@/services/applicationService";
import { opportunityService } from "@/services/opportunityService";
import {
  OpportunityResponse,
  ParticipationRecordResponse,
  VolunteerApplicationResponse,
} from "@/types/api";
import { StatusBadge } from "@/components/StatusBadge";
import { LoadingSpinner } from "@/components/LoadingSpinner";
import { EmptyState } from "@/components/EmptyState";

export default function VolunteerDashboardPage() {
  const { user, loading: authLoading, demoMode } = useAuth();
  const { showToast } = useToast();

  const [applications, setApplications] = useState<VolunteerApplicationResponse[]>([]);
  const [participations, setParticipations] = useState<ParticipationRecordResponse[]>([]);
  const [upcomingOpps, setUpcomingOpps] = useState<OpportunityResponse[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const loadData = async () => {
    setLoading(true);
    setError(null);
    try {
      const [appsRes, partRes, oppRes] = await Promise.all([
        applicationService.getMyApplications(0, 20),
        participationService.getMyParticipations(0, 20),
        opportunityService.getUpcoming(0, 3),
      ]);
      setApplications(appsRes.content);
      setParticipations(partRes.content);
      setUpcomingOpps(oppRes.content);
    } catch (err) {
      setError(
        err instanceof Error ? err.message : "Failed to load volunteer dashboard."
      );
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    if (authLoading) return;
    if (!user) {
      setLoading(false);
      return;
    }
    loadData();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [user, authLoading, demoMode]);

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
          description="Track your applications, upcoming shifts, and completed volunteering activities."
          action={
            <Link
              href="/login"
              className="inline-block rounded-xl bg-brand-600 px-5 py-2.5 text-sm font-semibold text-white hover:bg-brand-700"
            >
              Sign In
            </Link>
          }
        />
      </div>
    );
  }

  const upcomingActivities = participations.filter(
    (p) => p.attendanceStatus === "REGISTERED" || p.attendanceStatus === "ATTENDED"
  );
  const completedActivities = participations.filter(
    (p) => p.attendanceStatus === "COMPLETED"
  );
  const totalHours = completedActivities.reduce((sum, p) => sum + p.hoursLogged, 0);
  const impactTierLabel =
    totalHours >= 50
      ? "Guardian Angel"
      : totalHours >= 10
      ? "Community Hero"
      : "Newcomer";

  return (
    <div className="max-w-6xl mx-auto px-4 sm:px-6 lg:px-8 py-10 space-y-8">
      {/* Welcome & Profile Summary */}
      <div className="bg-white rounded-2xl border border-stone-200/80 p-6 shadow-sm flex flex-col sm:flex-row sm:items-center justify-between gap-4">
        <div>
          <h1 className="text-2xl font-bold text-stone-900">
            Welcome, {user.fullName}
          </h1>
          <p className="mt-1 text-sm text-stone-600 flex flex-wrap items-center gap-3">
            {user.city && (
              <span className="inline-flex items-center gap-1">
                <MapPin className="h-3.5 w-3.5 text-brand-600" />
                {user.city}
              </span>
            )}
            {user.skills && <span>Skills: {user.skills}</span>}
            <span className="font-semibold text-brand-700">
              {totalHours} verified hours served
            </span>
            <span className="rounded-full bg-brand-50 border border-brand-200 px-2.5 py-0.5 text-xs font-semibold text-brand-800">
              {impactTierLabel}
            </span>
          </p>
        </div>
        <div className="flex flex-wrap gap-2.5">
          <Link
            href="/opportunities"
            className="rounded-xl bg-brand-600 px-4 py-2 text-sm font-semibold text-white hover:bg-brand-700"
          >
            Browse Opportunities
          </Link>
          <Link
            href="/profile"
            className="rounded-xl border border-stone-300 bg-white px-4 py-2 text-sm font-medium text-stone-700 hover:bg-stone-50"
          >
            Edit Profile
          </Link>
        </div>
      </div>

      {error && (
        <div className="rounded-xl border border-red-200 bg-red-50 p-4 text-sm text-red-800">
          {error}
        </div>
      )}

      {/* Available Opportunities */}
      <section className="bg-white rounded-2xl border border-stone-200/80 p-6 shadow-sm">
        <div className="flex items-center justify-between mb-4">
          <h2 className="text-lg font-bold text-stone-900">
            Available Opportunities
          </h2>
          <Link
            href="/opportunities"
            className="text-xs font-semibold text-brand-700 inline-flex items-center gap-1 hover:underline"
          >
            View all <ArrowRight className="h-3.5 w-3.5" />
          </Link>
        </div>
        {upcomingOpps.length === 0 ? (
          <p className="text-sm text-stone-500">No upcoming opportunities available.</p>
        ) : (
          <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
            {upcomingOpps.map((opp) => (
              <Link
                key={opp.id}
                href={`/opportunities/${opp.id}`}
                className="rounded-xl border border-stone-200 p-4 hover:border-brand-300 transition-colors"
              >
                <div className="flex items-center justify-between gap-2 mb-1.5">
                  <span className="text-xs font-semibold text-brand-700">
                    {opp.city}
                  </span>
                  <StatusBadge value={opp.urgency} />
                </div>
                <p className="font-bold text-sm text-stone-900 line-clamp-1">
                  {opp.title}
                </p>
                <p className="text-xs text-stone-500 mt-1">
                  {opp.ngoName} • {opp.creditedHours} hrs
                </p>
              </Link>
            ))}
          </div>
        )}
      </section>

      {/* My Applications */}
      <section className="bg-white rounded-2xl border border-stone-200/80 p-6 shadow-sm">
        <h2 className="text-lg font-bold text-stone-900 mb-4">My Applications</h2>
        {applications.length === 0 ? (
          <EmptyState
            title="No applications yet"
            description="Apply to an opportunity to get started."
          />
        ) : (
          <div className="space-y-3">
            {applications.map((app) => (
              <div
                key={app.id}
                className="rounded-xl border border-stone-200 p-4 flex flex-col sm:flex-row sm:items-center justify-between gap-3"
              >
                <div>
                  <Link
                    href={`/opportunities/${app.opportunityId}`}
                    className="font-semibold text-sm text-stone-900 hover:text-brand-700"
                  >
                    {app.opportunityTitle}
                  </Link>
                  <p className="text-xs text-stone-500 mt-0.5">{app.ngoName}</p>
                  {app.reviewedByNgoNotes && (
                    <p className="text-xs text-stone-600 mt-1">
                      NGO Note: {app.reviewedByNgoNotes}
                    </p>
                  )}
                </div>
                <div className="flex items-center gap-2.5">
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
            ))}
          </div>
        )}
      </section>

      {/* Upcoming & Completed Activities */}
      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
        <section className="bg-white rounded-2xl border border-stone-200/80 p-6 shadow-sm">
          <h2 className="text-lg font-bold text-stone-900 mb-4">
            Upcoming Activities
          </h2>
          {upcomingActivities.length === 0 ? (
            <p className="text-sm text-stone-500">No upcoming activities yet.</p>
          ) : (
            <div className="space-y-3">
              {upcomingActivities.map((rec) => (
                <div
                  key={rec.id}
                  className="rounded-xl border border-stone-200 p-4 flex items-center justify-between gap-3"
                >
                  <div>
                    <p className="font-semibold text-sm text-stone-900">
                      {rec.opportunityTitle}
                    </p>
                    <p className="text-xs text-stone-500 mt-0.5">{rec.ngoName}</p>
                  </div>
                  <StatusBadge value={rec.attendanceStatus} />
                </div>
              ))}
            </div>
          )}
        </section>

        <section className="bg-white rounded-2xl border border-stone-200/80 p-6 shadow-sm">
          <h2 className="text-lg font-bold text-stone-900 mb-4">
            Completed Activities
          </h2>
          {completedActivities.length === 0 ? (
            <p className="text-sm text-stone-500">No completed activities yet.</p>
          ) : (
            <div className="space-y-3">
              {completedActivities.map((rec) => (
                <div
                  key={rec.id}
                  className="rounded-xl border border-stone-200 p-4 flex items-center justify-between gap-3"
                >
                  <div>
                    <p className="font-semibold text-sm text-stone-900">
                      {rec.opportunityTitle}
                    </p>
                    <p className="text-xs text-stone-500 mt-0.5">
                      {rec.ngoName} • {rec.hoursLogged} hrs
                    </p>
                    {rec.ngoFeedback && (
                      <p className="text-xs text-brand-800 mt-1">
                        “{rec.ngoFeedback}”
                      </p>
                    )}
                  </div>
                  <StatusBadge value={rec.attendanceStatus} />
                </div>
              ))}
            </div>
          )}
        </section>
      </div>
    </div>
  );
}

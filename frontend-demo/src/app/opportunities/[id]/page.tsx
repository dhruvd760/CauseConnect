"use client";

import React, { useEffect, useState } from "react";
import { useParams } from "next/navigation";
import Link from "next/link";
import {
  ArrowLeft,
  Calendar,
  Clock,
  MapPin,
  Users,
  Building2,
  CheckCircle2,
  Send,
} from "lucide-react";
import { opportunityService } from "@/services/opportunityService";
import { applicationService } from "@/services/applicationService";
import {
  OpportunityResponse,
  VolunteerApplicationResponse,
} from "@/types/api";
import { useAuth } from "@/hooks/useAuth";
import { useToast } from "@/hooks/useToast";
import { StatusBadge } from "@/components/StatusBadge";
import { LoadingSpinner } from "@/components/LoadingSpinner";

export default function OpportunityDetailPage() {
  const params = useParams();
  const id = Number(params.id);
  const { user, demoMode } = useAuth();
  const { showToast } = useToast();

  const [opportunity, setOpportunity] = useState<OpportunityResponse | null>(null);
  const [myApplication, setMyApplication] =
    useState<VolunteerApplicationResponse | null>(null);
  const [motivationNote, setMotivationNote] = useState("");
  const [loading, setLoading] = useState(true);
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    let active = true;
    const load = async () => {
      setLoading(true);
      setError(null);
      try {
        const opp = await opportunityService.getById(id);
        if (!active) return;
        setOpportunity(opp);

        if (user?.role === "VOLUNTEER") {
          try {
            const apps = await applicationService.getMyApplications(0, 50);
            const match = apps.content.find((a) => a.opportunityId === id);
            if (active && match) setMyApplication(match);
          } catch {
            // ignore if unable to fetch applications
          }
        }
      } catch (err) {
        if (!active) return;
        setError(
          err instanceof Error ? err.message : "Failed to load opportunity."
        );
      } finally {
        if (active) setLoading(false);
      }
    };
    if (id) load();
    return () => {
      active = false;
    };
  }, [id, user, demoMode]);

  const handleApply = async (e: React.FormEvent) => {
    e.preventDefault();
    setSubmitting(true);
    try {
      const app = await applicationService.apply(id, motivationNote);
      setMyApplication(app);
      showToast("Application submitted! The NGO will review it shortly.", "success");
    } catch (err) {
      const msg =
        err instanceof Error ? err.message : "Could not submit application.";
      showToast(msg, "error");
    } finally {
      setSubmitting(false);
    }
  };

  if (loading) return <LoadingSpinner label="Loading opportunity details..." />;

  if (error || !opportunity) {
    return (
      <div className="max-w-3xl mx-auto px-4 py-12">
        <div className="rounded-2xl border border-red-200 bg-red-50 p-6 text-red-800">
          {error || "Opportunity not found."}
        </div>
        <Link
          href="/opportunities"
          className="mt-4 inline-flex items-center gap-1.5 text-sm font-semibold text-brand-700"
        >
          <ArrowLeft className="h-4 w-4" />
          Back to Opportunities
        </Link>
      </div>
    );
  }

  return (
    <div className="max-w-5xl mx-auto px-4 sm:px-6 lg:px-8 py-10">
      <Link
        href="/opportunities"
        className="inline-flex items-center gap-1.5 text-sm font-medium text-stone-600 hover:text-stone-900 mb-6"
      >
        <ArrowLeft className="h-4 w-4" />
        Back to Opportunities
      </Link>

      <div className="grid grid-cols-1 lg:grid-cols-3 gap-8">
        {/* Main info */}
        <div className="lg:col-span-2 space-y-6">
          <div className="bg-white rounded-3xl border border-stone-200/80 overflow-hidden shadow-sm">
            <div className="h-64 w-full bg-stone-100">
              <img
                src={opportunity.bannerImageUrl || "/images/shelter-care.jpg"}
                alt={opportunity.title}
                className="h-full w-full object-cover"
              />
            </div>
            <div className="p-6 sm:p-8">
              <div className="flex flex-wrap items-center gap-2 mb-3">
                <StatusBadge value={opportunity.status} />
                <StatusBadge value={opportunity.urgency} />
                <span className="text-xs font-semibold text-brand-700 uppercase tracking-wide">
                  {opportunity.category.replace(/_/g, " ")}
                </span>
              </div>

              <h1 className="text-2xl sm:text-3xl font-bold text-stone-900">
                {opportunity.title}
              </h1>

              <p className="mt-4 text-sm sm:text-base text-stone-600 leading-relaxed whitespace-pre-line">
                {opportunity.description}
              </p>

              <div className="mt-6 pt-6 border-t border-stone-100 grid grid-cols-1 sm:grid-cols-2 gap-4 text-sm text-stone-700">
                <div className="flex items-start gap-2.5">
                  <MapPin className="h-4 w-4 text-brand-600 mt-0.5 shrink-0" />
                  <div>
                    <p className="font-semibold text-stone-900">Location</p>
                    <p className="text-stone-600">
                      {opportunity.locationAddress
                        ? `${opportunity.locationAddress}, `
                        : ""}
                      {opportunity.city}
                    </p>
                  </div>
                </div>
                <div className="flex items-start gap-2.5">
                  <Calendar className="h-4 w-4 text-brand-600 mt-0.5 shrink-0" />
                  <div>
                    <p className="font-semibold text-stone-900">Schedule</p>
                    <p className="text-stone-600">
                      {new Date(opportunity.startDateTime).toLocaleString()}
                    </p>
                  </div>
                </div>
                <div className="flex items-start gap-2.5">
                  <Clock className="h-4 w-4 text-brand-600 mt-0.5 shrink-0" />
                  <div>
                    <p className="font-semibold text-stone-900">Credited Hours</p>
                    <p className="text-stone-600">
                      {opportunity.creditedHours} verified hours
                    </p>
                  </div>
                </div>
                <div className="flex items-start gap-2.5">
                  <Users className="h-4 w-4 text-brand-600 mt-0.5 shrink-0" />
                  <div>
                    <p className="font-semibold text-stone-900">Capacity</p>
                    <p className="text-stone-600">
                      {opportunity.acceptedVolunteersCount} /{" "}
                      {opportunity.maxVolunteers} volunteers accepted
                    </p>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>

        {/* Sidebar: NGO & Application */}
        <div className="space-y-6">
          <div className="bg-white rounded-2xl border border-stone-200/80 p-6 shadow-sm">
            <div className="flex items-center gap-3 mb-3">
              <div className="h-10 w-10 rounded-xl bg-brand-50 text-brand-700 flex items-center justify-center">
                <Building2 className="h-5 w-5" />
              </div>
              <div>
                <p className="text-xs font-medium text-stone-500">Organized by</p>
                <p className="font-bold text-stone-900">{opportunity.ngoName}</p>
              </div>
            </div>
            <p className="text-xs text-stone-500">
              Application deadline:{" "}
              <span className="font-medium text-stone-700">
                {new Date(opportunity.applicationDeadline).toLocaleString()}
              </span>
            </p>
          </div>

          <div className="bg-white rounded-2xl border border-stone-200/80 p-6 shadow-sm">
            <h2 className="text-lg font-bold text-stone-900 mb-2">
              Volunteer Application
            </h2>

            {myApplication ? (
              <div className="rounded-xl bg-brand-50 border border-brand-200 p-4 space-y-2">
                <div className="flex items-center justify-between">
                  <span className="inline-flex items-center gap-1.5 text-sm font-semibold text-brand-900">
                    <CheckCircle2 className="h-4 w-4 text-brand-600" />
                    Application Submitted
                  </span>
                  <StatusBadge value={myApplication.status} />
                </div>
                {myApplication.motivationNote && (
                  <p className="text-xs text-stone-600">
                    Note: “{myApplication.motivationNote}”
                  </p>
                )}
              </div>
            ) : !user ? (
              <div className="space-y-3">
                <p className="text-sm text-stone-600">
                  Sign in as a volunteer to apply for this opportunity.
                </p>
                <Link
                  href="/login"
                  className="block w-full text-center rounded-xl bg-brand-600 px-4 py-2.5 text-sm font-semibold text-white hover:bg-brand-700"
                >
                  Sign In to Apply
                </Link>
              </div>
            ) : user.role !== "VOLUNTEER" ? (
              <p className="text-sm text-stone-600">
                Only accounts with the <strong>VOLUNTEER</strong> role can apply to
                opportunities.
              </p>
            ) : opportunity.status !== "UPCOMING" ? (
              <p className="text-sm text-stone-600">
                This opportunity is no longer accepting applications.
              </p>
            ) : (
              <form onSubmit={handleApply} className="space-y-3">
                <div>
                  <label className="block text-xs font-medium text-stone-700 mb-1">
                    Motivation / Relevant Experience
                  </label>
                  <textarea
                    rows={3}
                    value={motivationNote}
                    onChange={(e) => setMotivationNote(e.target.value)}
                    placeholder="Share why you'd like to help or any relevant skills..."
                    className="w-full rounded-xl border border-stone-300 px-3 py-2 text-sm focus:border-brand-500 focus:outline-none"
                  />
                </div>
                <button
                  type="submit"
                  disabled={submitting}
                  className="w-full inline-flex items-center justify-center gap-2 rounded-xl bg-brand-600 px-4 py-2.5 text-sm font-semibold text-white hover:bg-brand-700 disabled:opacity-60"
                >
                  <Send className="h-4 w-4" />
                  {submitting ? "Submitting..." : "Apply Now"}
                </button>
              </form>
            )}
          </div>
        </div>
      </div>
    </div>
  );
}

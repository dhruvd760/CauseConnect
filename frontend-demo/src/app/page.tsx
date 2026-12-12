"use client";

import React, { useEffect, useState } from "react";
import Link from "next/link";
import {
  ArrowRight,
  MapPin,
  CheckCircle2,
  AlertTriangle,
  ShieldCheck,
} from "lucide-react";
import { publicService } from "@/services/publicService";
import { opportunityService } from "@/services/opportunityService";
import { ngoService } from "@/services/ngoService";
import {
  NgoProfileResponse,
  OpportunityResponse,
  PublicStatsResponse,
} from "@/types/api";
import { OpportunityCard } from "@/features/opportunities/OpportunityCard";
import { LoadingSpinner } from "@/components/LoadingSpinner";
import { useAuth } from "@/hooks/useAuth";

export default function HomePage() {
  const { demoMode, user } = useAuth();
  const [stats, setStats] = useState<PublicStatsResponse | null>(null);
  const [opportunities, setOpportunities] = useState<OpportunityResponse[]>([]);
  const [ngos, setNgos] = useState<NgoProfileResponse[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    let active = true;
    const load = async () => {
      setLoading(true);
      setError(null);
      try {
        const [statsRes, oppRes, ngoRes] = await Promise.all([
          publicService.getStats(),
          opportunityService.getUpcoming(0, 3),
          ngoService.getVerifiedNgos(0, 3),
        ]);
        if (!active) return;
        setStats(statsRes);
        setOpportunities(oppRes.content);
        setNgos(ngoRes.content);
      } catch (err) {
        if (!active) return;
        setError(
          err instanceof Error ? err.message : "Failed to load platform data."
        );
      } finally {
        if (active) setLoading(false);
      }
    };
    load();
    return () => {
      active = false;
    };
  }, [demoMode]);

  return (
    <div>
      {/* Hero */}
      <section className="bg-cream-100 border-b border-stone-200/70">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-12 lg:py-16">
          <div className="grid grid-cols-1 lg:grid-cols-12 gap-10 items-center">
            <div className="lg:col-span-6 space-y-5">
              <div className="inline-flex items-center gap-2 rounded-full bg-brand-100/80 px-3.5 py-1 text-xs font-semibold text-brand-800">
                <ShieldCheck className="h-4 w-4 text-brand-700" />
                Animal Welfare Volunteer & NGO Portal
              </div>
              <h1 className="text-4xl sm:text-5xl font-extrabold tracking-tight text-stone-900 leading-tight">
                Help street animals with{" "}
                <span className="text-brand-600">trusted local NGOs</span>.
              </h1>
              <p className="text-base text-stone-600 leading-relaxed max-w-xl">
                Join Happy Tails Alliance to volunteer for rescues, shelter care,
                and medical camps—or report an injured animal in seconds.
              </p>
              <div className="flex flex-wrap gap-3 pt-1">
                {!user ? (
                  <>
                    <Link
                      href="/register"
                      className="inline-flex items-center gap-2 rounded-xl bg-brand-600 px-5 py-3 text-sm font-semibold text-white hover:bg-brand-700 shadow-sm transition-colors"
                    >
                      Register as Volunteer
                      <ArrowRight className="h-4 w-4" />
                    </Link>
                    <Link
                      href="/login"
                      className="inline-flex items-center gap-2 rounded-xl border border-stone-300 bg-white px-5 py-3 text-sm font-semibold text-stone-800 hover:bg-stone-50 transition-colors"
                    >
                      Sign In
                    </Link>
                  </>
                ) : (
                  <Link
                    href={
                      user.role === "NGO_ADMIN"
                        ? "/ngo/dashboard"
                        : "/volunteer/dashboard"
                    }
                    className="inline-flex items-center gap-2 rounded-xl bg-brand-600 px-5 py-3 text-sm font-semibold text-white hover:bg-brand-700 shadow-sm transition-colors"
                  >
                    Go to Dashboard
                    <ArrowRight className="h-4 w-4" />
                  </Link>
                )}
                <Link
                  href="/emergencies#report"
                  className="inline-flex items-center gap-2 rounded-xl border border-amber-300 bg-amber-50 px-5 py-3 text-sm font-semibold text-amber-900 hover:bg-amber-100 transition-colors"
                >
                  <AlertTriangle className="h-4 w-4 text-amber-700" />
                  Report Emergency
                </Link>
              </div>

              {stats && (
                <div className="pt-4 flex flex-wrap gap-6 text-sm text-stone-600">
                  <span>
                    <strong className="text-stone-900">{stats.totalVolunteers}</strong>{" "}
                    Volunteers
                  </span>
                  <span>
                    <strong className="text-stone-900">{stats.verifiedNgosCount}</strong>{" "}
                    Verified NGOs
                  </span>
                  <span>
                    <strong className="text-stone-900">
                      {stats.completedInitiativesCount}
                    </strong>{" "}
                    Completed Drives
                  </span>
                  <span>
                    <strong className="text-stone-900">{stats.totalHoursServed}</strong>{" "}
                    Hours Served
                  </span>
                </div>
              )}
            </div>

            <div className="lg:col-span-6">
              <div className="rounded-3xl overflow-hidden shadow-md border border-stone-200 bg-white">
                <img
                  src="/images/hero-rescue.jpg"
                  alt="Volunteer caring for a rescued street dog"
                  className="w-full h-[320px] sm:h-[380px] object-cover"
                />
              </div>
            </div>
          </div>
        </div>
      </section>

      {error && (
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 mt-6">
          <div className="rounded-xl border border-red-200 bg-red-50 p-4 text-sm text-red-800">
            {error}
          </div>
        </div>
      )}

      {/* Featured Opportunities */}
      <section className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-14">
        <div className="flex flex-col sm:flex-row sm:items-end justify-between gap-4 mb-6">
          <div>
            <h2 className="text-2xl font-bold text-stone-900">
              Featured Opportunities
            </h2>
            <p className="text-sm text-stone-600 mt-1">
              Upcoming rescues, shelter care, and vaccination drives.
            </p>
          </div>
          <Link
            href="/opportunities"
            className="inline-flex items-center gap-1.5 text-sm font-semibold text-brand-700 hover:underline"
          >
            View all opportunities
            <ArrowRight className="h-4 w-4" />
          </Link>
        </div>

        {loading ? (
          <LoadingSpinner label="Loading opportunities..." />
        ) : opportunities.length === 0 ? (
          <p className="text-sm text-stone-500">
            No upcoming opportunities found right now.
          </p>
        ) : (
          <div className="grid grid-cols-1 md:grid-cols-3 gap-6">
            {opportunities.map((opp) => (
              <OpportunityCard key={opp.id} opportunity={opp} />
            ))}
          </div>
        )}
      </section>

      {/* Featured NGOs */}
      <section className="bg-white border-y border-stone-200/70 py-14">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
          <h2 className="text-2xl font-bold text-stone-900 mb-6">
            Featured Verified NGOs
          </h2>
          {ngos.length === 0 ? (
            <p className="text-sm text-stone-500">No verified NGOs listed yet.</p>
          ) : (
            <div className="grid grid-cols-1 md:grid-cols-3 gap-6">
              {ngos.map((ngo) => (
                <div
                  key={ngo.id}
                  className="bg-cream-50 rounded-2xl border border-stone-200/80 p-6 flex flex-col justify-between"
                >
                  <div>
                    <div className="flex items-center justify-between gap-2 mb-3">
                      <h3 className="text-lg font-bold text-stone-900">
                        {ngo.organizationName}
                      </h3>
                      {ngo.verified && (
                        <CheckCircle2 className="h-4 w-4 text-brand-600 shrink-0" />
                      )}
                    </div>
                    <p className="text-sm text-stone-600 line-clamp-3">
                      {ngo.missionStatement || ngo.description}
                    </p>
                  </div>
                  <div className="mt-4 pt-3 border-t border-stone-200/70 flex items-center justify-between text-xs text-stone-500">
                    <span className="inline-flex items-center gap-1">
                      <MapPin className="h-3.5 w-3.5 text-brand-600" />
                      {ngo.city || "India"}
                    </span>
                    <Link
                      href={`/opportunities?ngoId=${ngo.id}`}
                      className="font-semibold text-brand-700 hover:underline"
                    >
                      View Initiatives →
                    </Link>
                  </div>
                </div>
              ))}
            </div>
          )}
        </div>
      </section>

      {/* Emergency Entry Point */}
      <section className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-14">
        <div className="rounded-3xl bg-brand-700 text-white p-8 sm:p-10 flex flex-col md:flex-row items-start md:items-center justify-between gap-6">
          <div className="max-w-2xl">
            <h2 className="text-2xl font-bold">
              Spotted an injured or distressed street animal?
            </h2>
            <p className="mt-2 text-brand-100 text-sm">
              Submit an emergency rescue report with location details so nearby
              NGOs can respond quickly.
            </p>
          </div>
          <Link
            href="/emergencies#report"
            className="shrink-0 rounded-xl bg-white text-brand-800 px-5 py-3 text-sm font-semibold hover:bg-cream-50 transition-colors"
          >
            Report Emergency Case
          </Link>
        </div>
      </section>
    </div>
  );
}

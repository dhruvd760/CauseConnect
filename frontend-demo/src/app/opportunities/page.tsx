"use client";

import React, { Suspense, useEffect, useState } from "react";
import { useSearchParams } from "next/navigation";
import { Search, SlidersHorizontal, X } from "lucide-react";
import { opportunityService } from "@/services/opportunityService";
import {
  OpportunityCategory,
  OpportunityResponse,
  OpportunityStatus,
  UrgencyLevel,
} from "@/types/api";
import { OpportunityCard } from "@/features/opportunities/OpportunityCard";
import { LoadingSpinner } from "@/components/LoadingSpinner";
import { EmptyState } from "@/components/EmptyState";
import { useAuth } from "@/hooks/useAuth";

function OpportunitiesContent() {
  const searchParams = useSearchParams();
  const { demoMode } = useAuth();

  const initialNgoId = searchParams.get("ngoId")
    ? Number(searchParams.get("ngoId"))
    : undefined;

  const [keyword, setKeyword] = useState("");
  const [debouncedKeyword, setDebouncedKeyword] = useState("");
  const [city, setCity] = useState("");
  const [debouncedCity, setDebouncedCity] = useState("");
  const [category, setCategory] = useState<OpportunityCategory | "">("");
  const [urgency, setUrgency] = useState<UrgencyLevel | "">("");
  const [status, setStatus] = useState<OpportunityStatus | "">("UPCOMING");
  const [ngoId, setNgoId] = useState<number | undefined>(initialNgoId);

  const [opportunities, setOpportunities] = useState<OpportunityResponse[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    const timer = setTimeout(() => {
      setDebouncedKeyword(keyword.trim());
    }, 250);
    return () => clearTimeout(timer);
  }, [keyword]);

  useEffect(() => {
    const timer = setTimeout(() => {
      setDebouncedCity(city.trim());
    }, 250);
    return () => clearTimeout(timer);
  }, [city]);

  const fetchOpportunities = async (
    kw = debouncedKeyword,
    ct = debouncedCity
  ) => {
    setLoading(true);
    setError(null);
    try {
      const res = await opportunityService.search({
        keyword: kw || undefined,
        city: ct || undefined,
        category: category || undefined,
        urgency: urgency || undefined,
        status: status || undefined,
        ngoId,
        size: 24,
      });
      setOpportunities(res.content);
    } catch (err) {
      setError(
        err instanceof Error ? err.message : "Failed to load opportunities."
      );
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchOpportunities(debouncedKeyword, debouncedCity);
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [debouncedKeyword, debouncedCity, category, urgency, status, ngoId, demoMode]);

  const handleSearchSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    const trimmedKeyword = keyword.trim();
    const trimmedCity = city.trim();
    if (trimmedKeyword === debouncedKeyword && trimmedCity === debouncedCity) {
      fetchOpportunities(trimmedKeyword, trimmedCity);
    } else {
      setDebouncedKeyword(trimmedKeyword);
      setDebouncedCity(trimmedCity);
    }
  };

  const resetFilters = () => {
    setKeyword("");
    setDebouncedKeyword("");
    setCity("");
    setDebouncedCity("");
    setCategory("");
    setUrgency("");
    setStatus("UPCOMING");
    setNgoId(undefined);
  };

  return (
    <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-10">
      <div className="mb-8">
        <h1 className="text-3xl font-bold text-stone-900">
          Volunteering & Rescue Opportunities
        </h1>
        <p className="mt-1.5 text-sm text-stone-600">
          Browse verified initiatives by city, category, or urgency and apply directly.
        </p>
      </div>

      {/* Search & Filters */}
      <form
        onSubmit={handleSearchSubmit}
        className="bg-white rounded-2xl border border-stone-200/80 p-4 sm:p-5 shadow-sm mb-8 space-y-4"
      >
        <div className="grid grid-cols-1 md:grid-cols-12 gap-3">
          <div className="md:col-span-5 relative">
            <Search className="h-4 w-4 text-stone-400 absolute left-3.5 top-3" />
            <input
              type="text"
              value={keyword}
              onChange={(e) => setKeyword(e.target.value)}
              placeholder="Search rescue, shelter, medical..."
              className="w-full rounded-xl border border-stone-300 pl-10 pr-3.5 py-2.5 text-sm focus:border-brand-500 focus:outline-none"
            />
          </div>
          <div className="md:col-span-3">
            <input
              type="text"
              value={city}
              onChange={(e) => setCity(e.target.value)}
              placeholder="City (e.g. Mumbai)"
              className="w-full rounded-xl border border-stone-300 px-3.5 py-2.5 text-sm focus:border-brand-500 focus:outline-none"
            />
          </div>
          <div className="md:col-span-4 flex gap-2">
            <button
              type="submit"
              className="flex-1 rounded-xl bg-brand-600 px-4 py-2.5 text-sm font-semibold text-white hover:bg-brand-700 transition-colors"
            >
              Search
            </button>
            <button
              type="button"
              onClick={resetFilters}
              className="inline-flex items-center gap-1 rounded-xl border border-stone-300 px-3.5 py-2.5 text-sm font-medium text-stone-700 hover:bg-stone-50"
            >
              <X className="h-4 w-4" />
              Reset
            </button>
          </div>
        </div>

        <div className="flex flex-wrap items-center gap-3 pt-2 border-t border-stone-100">
          <span className="inline-flex items-center gap-1.5 text-xs font-semibold text-stone-500">
            <SlidersHorizontal className="h-3.5 w-3.5" />
            Filters:
          </span>

          <select
            value={category}
            onChange={(e) =>
              setCategory(e.target.value as OpportunityCategory | "")
            }
            className="rounded-lg border border-stone-200 bg-cream-50 px-3 py-1.5 text-xs font-medium text-stone-700"
          >
            <option value="">All Categories</option>
            <option value="RESCUE_OPERATION">Rescue Operation</option>
            <option value="SHELTER_CARE">Shelter Care</option>
            <option value="MEDICAL_AID">Medical Aid</option>
            <option value="ADOPTION_DRIVE">Adoption Drive</option>
            <option value="AWARENESS">Awareness</option>
          </select>

          <select
            value={urgency}
            onChange={(e) => setUrgency(e.target.value as UrgencyLevel | "")}
            className="rounded-lg border border-stone-200 bg-cream-50 px-3 py-1.5 text-xs font-medium text-stone-700"
          >
            <option value="">All Urgencies</option>
            <option value="EMERGENCY">Emergency</option>
            <option value="HIGH">High</option>
            <option value="NORMAL">Normal</option>
          </select>

          <select
            value={status}
            onChange={(e) => setStatus(e.target.value as OpportunityStatus | "")}
            className="rounded-lg border border-stone-200 bg-cream-50 px-3 py-1.5 text-xs font-medium text-stone-700"
          >
            <option value="">All Statuses</option>
            <option value="UPCOMING">Upcoming</option>
            <option value="ONGOING">Ongoing</option>
            <option value="COMPLETED">Completed</option>
          </select>
        </div>
      </form>

      {error && (
        <div className="mb-6 rounded-xl border border-red-200 bg-red-50 p-4 text-sm text-red-800">
          {error}
        </div>
      )}

      {loading ? (
        <LoadingSpinner label="Searching opportunities..." />
      ) : opportunities.length === 0 ? (
        <EmptyState
          title="No opportunities match your filters"
          description="Try clearing your search or selecting a different city or category."
          action={
            <button
              onClick={resetFilters}
              className="rounded-xl bg-brand-600 px-4 py-2 text-sm font-semibold text-white hover:bg-brand-700"
            >
              Reset Filters
            </button>
          }
        />
      ) : (
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
          {opportunities.map((opp) => (
            <OpportunityCard key={opp.id} opportunity={opp} />
          ))}
        </div>
      )}
    </div>
  );
}

export default function OpportunitiesPage() {
  return (
    <Suspense fallback={<LoadingSpinner label="Loading opportunities..." />}>
      <OpportunitiesContent />
    </Suspense>
  );
}

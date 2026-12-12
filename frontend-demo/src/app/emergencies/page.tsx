"use client";

import React, { useEffect, useState } from "react";
import Link from "next/link";
import { AlertTriangle, MapPin, Phone, Send, ShieldAlert } from "lucide-react";
import { emergencyService } from "@/services/emergencyService";
import {
  RescueCaseResponse,
  RescueCaseStatus,
  UrgencyLevel,
} from "@/types/api";
import { useAuth } from "@/hooks/useAuth";
import { useToast } from "@/hooks/useToast";
import { StatusBadge } from "@/components/StatusBadge";
import { LoadingSpinner } from "@/components/LoadingSpinner";
import { EmptyState } from "@/components/EmptyState";

export default function EmergenciesPage() {
  const { user, demoMode } = useAuth();
  const { showToast } = useToast();

  const [cases, setCases] = useState<RescueCaseResponse[]>([]);
  const [loading, setLoading] = useState(true);
  const [submitting, setSubmitting] = useState(false);

  const [form, setForm] = useState({
    animalType: "Dog",
    description: "",
    locationAddress: "",
    city: "",
    contactName: "",
    contactPhone: "",
    urgency: "EMERGENCY" as UrgencyLevel,
    imageUrl: "",
  });

  const loadCases = async () => {
    if (!user && !demoMode) {
      setLoading(false);
      return;
    }
    setLoading(true);
    try {
      const res = await emergencyService.getCases(0, 20);
      setCases(res.content);
    } catch {
      // Unauthenticated or forbidden
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadCases();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [user, demoMode]);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setSubmitting(true);
    try {
      const created = await emergencyService.createCase({
        ...form,
        imageUrl: form.imageUrl.trim() || undefined,
      });
      setCases((prev) =>
        prev.some((c) => c.id === created.id) ? prev : [created, ...prev]
      );
      setForm({
        animalType: "Dog",
        description: "",
        locationAddress: "",
        city: "",
        contactName: "",
        contactPhone: "",
        urgency: "EMERGENCY",
        imageUrl: "",
      });
      showToast(
        `Emergency rescue case #${created.id} reported!`,
        "success"
      );
    } catch (err) {
      showToast(
        err instanceof Error ? err.message : "Failed to submit rescue case.",
        "error"
      );
    } finally {
      setSubmitting(false);
    }
  };

  const handleStatusChange = async (id: number, status: RescueCaseStatus) => {
    try {
      const updated = await emergencyService.updateCaseStatus(id, status);
      setCases((prev) => prev.map((c) => (c.id === id ? updated : c)));
      showToast(`Case #${id} updated to ${status}.`, "success");
    } catch (err) {
      showToast(
        err instanceof Error ? err.message : "Could not update case status.",
        "error"
      );
    }
  };

  return (
    <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-10 space-y-10">
      <div className="bg-amber-50 border border-amber-200 rounded-3xl p-6 sm:p-8 flex items-start gap-4">
        <div className="h-12 w-12 rounded-2xl bg-amber-600 text-white flex items-center justify-center shrink-0">
          <ShieldAlert className="h-6 w-6" />
        </div>
        <div>
          <h1 className="text-2xl sm:text-3xl font-bold text-stone-900">
            Emergency Animal Rescue Cases
          </h1>
          <p className="mt-1 text-sm text-stone-700">
            Report an injured or distressed street animal immediately. No login is
            required to submit an emergency report.
          </p>
        </div>
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-12 gap-8">
        {/* Report Form */}
        <div id="report" className="lg:col-span-5">
          <form
            onSubmit={handleSubmit}
            className="bg-white rounded-3xl border border-stone-200/80 p-6 sm:p-7 shadow-sm space-y-4"
          >
            <h2 className="text-xl font-bold text-stone-900 flex items-center gap-2">
              <AlertTriangle className="h-5 w-5 text-amber-600" />
              Report an Emergency
            </h2>

            <div className="grid grid-cols-2 gap-3">
              <div>
                <label className="block text-xs font-medium text-stone-700 mb-1">
                  Animal Type *
                </label>
                <input
                  type="text"
                  required
                  value={form.animalType}
                  onChange={(e) => setForm({ ...form, animalType: e.target.value })}
                  placeholder="Dog, Cat, Bird..."
                  className="w-full rounded-xl border border-stone-300 px-3 py-2 text-sm"
                />
              </div>
              <div>
                <label className="block text-xs font-medium text-stone-700 mb-1">
                  Urgency
                </label>
                <select
                  value={form.urgency}
                  onChange={(e) =>
                    setForm({ ...form, urgency: e.target.value as UrgencyLevel })
                  }
                  className="w-full rounded-xl border border-stone-300 px-3 py-2 text-sm bg-white"
                >
                  <option value="EMERGENCY">Emergency</option>
                  <option value="HIGH">High</option>
                  <option value="NORMAL">Normal</option>
                </select>
              </div>
            </div>

            <div>
              <label className="block text-xs font-medium text-stone-700 mb-1">
                Location / Landmark *
              </label>
              <input
                type="text"
                required
                value={form.locationAddress}
                onChange={(e) =>
                  setForm({ ...form, locationAddress: e.target.value })
                }
                placeholder="Near Andheri West Metro Gate 2"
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
                value={form.city}
                onChange={(e) => setForm({ ...form, city: e.target.value })}
                placeholder="Mumbai"
                className="w-full rounded-xl border border-stone-300 px-3 py-2 text-sm"
              />
            </div>

            <div>
              <label className="block text-xs font-medium text-stone-700 mb-1">
                Situation Description *
              </label>
              <textarea
                rows={3}
                required
                value={form.description}
                onChange={(e) => setForm({ ...form, description: e.target.value })}
                placeholder="Describe the animal's condition and exact spot..."
                className="w-full rounded-xl border border-stone-300 px-3 py-2 text-sm"
              />
            </div>

            <div>
              <label className="block text-xs font-medium text-stone-700 mb-1">
                Photo URL (optional)
              </label>
              <input
                type="url"
                value={form.imageUrl}
                onChange={(e) => setForm({ ...form, imageUrl: e.target.value })}
                placeholder="https://example.com/photo.jpg"
                className="w-full rounded-xl border border-stone-300 px-3 py-2 text-sm"
              />
            </div>

            <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
              <div>
                <label className="block text-xs font-medium text-stone-700 mb-1">
                  Your Name *
                </label>
                <input
                  type="text"
                  required
                  value={form.contactName}
                  onChange={(e) =>
                    setForm({ ...form, contactName: e.target.value })
                  }
                  className="w-full rounded-xl border border-stone-300 px-3 py-2 text-sm"
                />
              </div>
              <div>
                <label className="block text-xs font-medium text-stone-700 mb-1">
                  Phone Number *
                </label>
                <input
                  type="text"
                  required
                  value={form.contactPhone}
                  onChange={(e) =>
                    setForm({ ...form, contactPhone: e.target.value })
                  }
                  placeholder="+91-9876543210"
                  className="w-full rounded-xl border border-stone-300 px-3 py-2 text-sm"
                />
              </div>
            </div>

            <button
              type="submit"
              disabled={submitting}
              className="w-full inline-flex items-center justify-center gap-2 rounded-xl bg-brand-600 px-4 py-3 text-sm font-semibold text-white hover:bg-brand-700 disabled:opacity-60"
            >
              <Send className="h-4 w-4" />
              {submitting ? "Submitting Report..." : "Submit Rescue Report"}
            </button>
          </form>
        </div>

        {/* Cases List */}
        <div className="lg:col-span-7 space-y-4">
          <h2 className="text-xl font-bold text-stone-900">
            Reported Rescue Cases
          </h2>

          {!user && !demoMode ? (
            <EmptyState
              title="Sign in to view rescue case details"
              description="For reporter privacy, only authenticated NGOs or the original reporter can view case logs."
              action={
                <Link
                  href="/login"
                  className="inline-block rounded-xl bg-brand-600 px-4 py-2 text-sm font-semibold text-white"
                >
                  Sign In
                </Link>
              }
            />
          ) : loading ? (
            <LoadingSpinner label="Loading rescue cases..." />
          ) : cases.length === 0 ? (
            <EmptyState
              title="No rescue cases found"
              description="Submitted emergency cases will appear here."
            />
          ) : (
            <div className="space-y-4">
              {cases.map((c) => (
                <div
                  key={c.id}
                  className="bg-white rounded-2xl border border-stone-200/80 p-5 shadow-sm space-y-3"
                >
                  <div className="flex flex-wrap items-start justify-between gap-2">
                    <div>
                      <span className="text-xs font-semibold text-stone-500">
                        Case #{c.id} • {c.animalType}
                      </span>
                      <h3 className="text-base font-bold text-stone-900">
                        {c.locationAddress}, {c.city}
                      </h3>
                    </div>
                    <div className="flex gap-1.5">
                      <StatusBadge value={c.urgency} />
                      <StatusBadge value={c.status} />
                    </div>
                  </div>

                  <p className="text-sm text-stone-600">{c.description}</p>

                  {c.imageUrl && (
                    <img
                      src={c.imageUrl}
                      alt={`Rescue case ${c.id}`}
                      className="rounded-xl max-h-48 w-full object-cover border border-stone-200"
                    />
                  )}

                  <div className="pt-3 border-t border-stone-100 flex flex-wrap items-center justify-between gap-3 text-xs text-stone-500">
                    <div className="flex flex-wrap items-center gap-4">
                      <span className="inline-flex items-center gap-1">
                        <MapPin className="h-3.5 w-3.5 text-brand-600" />
                        {c.city}
                      </span>
                      <span className="inline-flex items-center gap-1">
                        <Phone className="h-3.5 w-3.5 text-brand-600" />
                        {c.contactName} ({c.contactPhone})
                      </span>
                    </div>

                    {(user?.role === "NGO_ADMIN" || user?.role === "ADMIN") && (
                      <select
                        value={c.status}
                        onChange={(e) =>
                          handleStatusChange(
                            c.id,
                            e.target.value as RescueCaseStatus
                          )
                        }
                        className="rounded-lg border border-stone-300 px-2.5 py-1 text-xs font-medium text-stone-800 bg-white"
                      >
                        <option value="REPORTED">REPORTED</option>
                        <option value="UNDER_REVIEW">UNDER_REVIEW</option>
                        <option value="ASSIGNED">ASSIGNED</option>
                        <option value="RESOLVED">RESOLVED</option>
                        <option value="REJECTED">REJECTED</option>
                      </select>
                    )}
                  </div>
                </div>
              ))}
            </div>
          )}
        </div>
      </div>
    </div>
  );
}

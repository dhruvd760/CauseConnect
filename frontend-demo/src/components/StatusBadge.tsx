import React from "react";

const BADGE_STYLES: Record<string, string> = {
  // Urgency
  EMERGENCY: "bg-red-50 text-red-700 border-red-200",
  HIGH: "bg-amber-50 text-amber-700 border-amber-200",
  NORMAL: "bg-stone-100 text-stone-700 border-stone-200",
  // Opportunity & Case Status
  DRAFT: "bg-stone-100 text-stone-700 border-stone-200",
  UPCOMING: "bg-brand-50 text-brand-700 border-brand-200",
  ONGOING: "bg-blue-50 text-blue-700 border-blue-200",
  COMPLETED: "bg-emerald-50 text-emerald-700 border-emerald-200",
  CANCELLED: "bg-stone-100 text-stone-600 border-stone-200",
  VERIFIED: "bg-brand-50 text-brand-700 border-brand-200",
  // Application & Attendance
  PENDING: "bg-amber-50 text-amber-700 border-amber-200",
  ACCEPTED: "bg-brand-50 text-brand-700 border-brand-200",
  REJECTED: "bg-red-50 text-red-700 border-red-200",
  WITHDRAWN: "bg-stone-100 text-stone-600 border-stone-200",
  REGISTERED: "bg-blue-50 text-blue-700 border-blue-200",
  PRESENT: "bg-brand-50 text-brand-700 border-brand-200",
  ABSENT: "bg-red-50 text-red-700 border-red-200",
  ATTENDED: "bg-teal-50 text-teal-700 border-teal-200",
  NO_SHOW: "bg-red-50 text-red-700 border-red-200",
  // Rescue Cases
  REPORTED: "bg-red-50 text-red-700 border-red-200",
  UNDER_REVIEW: "bg-amber-50 text-amber-700 border-amber-200",
  ASSIGNED: "bg-blue-50 text-blue-700 border-blue-200",
  RESOLVED: "bg-brand-50 text-brand-700 border-brand-200",
  // Tiers
  NEWCOMER: "bg-stone-100 text-stone-700 border-stone-200",
  COMMUNITY_HERO: "bg-brand-50 text-brand-700 border-brand-200",
  GUARDIAN_ANGEL: "bg-amber-50 text-amber-800 border-amber-200",
};

export function StatusBadge({ value }: { value: string }) {
  const style = BADGE_STYLES[value] || "bg-stone-100 text-stone-700 border-stone-200";
  return (
    <span
      className={`inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-semibold border ${style}`}
    >
      {value.replace(/_/g, " ")}
    </span>
  );
}

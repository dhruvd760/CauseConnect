import React from "react";
import Link from "next/link";
import { Calendar, Clock, MapPin, Users, ArrowRight } from "lucide-react";
import { OpportunityResponse } from "@/types/api";
import { StatusBadge } from "@/components/StatusBadge";

export function OpportunityCard({
  opportunity,
}: {
  opportunity: OpportunityResponse;
}) {
  const startDate = new Date(opportunity.startDateTime).toLocaleDateString("en-IN", {
    day: "numeric",
    month: "short",
    year: "numeric",
  });

  const fallbackImg =
    opportunity.category === "ADOPTION_DRIVE" || opportunity.category === "AWARENESS"
      ? "/images/adoption-drive.jpg"
      : opportunity.category === "RESCUE_OPERATION"
      ? "/images/hero-rescue.jpg"
      : "/images/shelter-care.jpg";

  return (
    <div className="group bg-white rounded-2xl border border-stone-200/80 shadow-sm hover:shadow-md transition-all overflow-hidden flex flex-col">
      <div className="relative h-44 w-full bg-stone-100 overflow-hidden">
        <img
          src={opportunity.bannerImageUrl || fallbackImg}
          alt={opportunity.title}
          className="h-full w-full object-cover group-hover:scale-105 transition-transform duration-300"
        />
        <div className="absolute top-3 left-3 flex gap-1.5">
          <StatusBadge value={opportunity.urgency} />
          <StatusBadge value={opportunity.status} />
        </div>
      </div>

      <div className="p-5 flex-1 flex flex-col">
        <div className="text-xs font-semibold text-brand-700 uppercase tracking-wide mb-1">
          {opportunity.category.replace(/_/g, " ")} • {opportunity.ngoName}
        </div>
        <h3 className="text-lg font-bold text-stone-900 line-clamp-1">
          {opportunity.title}
        </h3>
        <p className="mt-1.5 text-sm text-stone-600 line-clamp-2 flex-1">
          {opportunity.description}
        </p>

        <div className="mt-4 pt-4 border-t border-stone-100 grid grid-cols-2 gap-2 text-xs text-stone-600">
          <div className="flex items-center gap-1.5">
            <MapPin className="h-3.5 w-3.5 text-brand-600 shrink-0" />
            <span className="truncate">{opportunity.city}</span>
          </div>
          <div className="flex items-center gap-1.5">
            <Calendar className="h-3.5 w-3.5 text-brand-600 shrink-0" />
            <span>{startDate}</span>
          </div>
          <div className="flex items-center gap-1.5">
            <Clock className="h-3.5 w-3.5 text-brand-600 shrink-0" />
            <span>{opportunity.creditedHours} hrs credit</span>
          </div>
          <div className="flex items-center gap-1.5">
            <Users className="h-3.5 w-3.5 text-brand-600 shrink-0" />
            <span>
              {opportunity.acceptedVolunteersCount}/{opportunity.maxVolunteers} spots
            </span>
          </div>
        </div>

        <Link
          href={`/opportunities/${opportunity.id}`}
          className="mt-4 inline-flex items-center justify-center gap-1.5 w-full rounded-xl bg-brand-50 text-brand-700 hover:bg-brand-600 hover:text-white px-4 py-2.5 text-sm font-semibold transition-colors"
        >
          View Details & Apply
          <ArrowRight className="h-4 w-4" />
        </Link>
      </div>
    </div>
  );
}

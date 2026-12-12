"use client";

import React from "react";
import { useAuth } from "@/hooks/useAuth";
import { useToast } from "@/hooks/useToast";
import { Database, FlaskConical } from "lucide-react";

export function DemoBanner() {
  const { demoMode, toggleDemoMode } = useAuth();
  const { showToast } = useToast();

  const handleToggle = () => {
    const next = !demoMode;
    toggleDemoMode(next);
    showToast(
      next
        ? "Switched to Demo Mode (using local sample data — not saved to database)."
        : "Switched to Real API Mode (connecting to http://localhost:8080/api/v1).",
      "info"
    );
  };

  return (
    <div
      className={`border-b text-xs transition-colors ${
        demoMode
          ? "bg-amber-50 border-amber-200 text-amber-900"
          : "bg-brand-50 border-brand-200 text-brand-900"
      }`}
    >
      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-2 flex flex-wrap items-center justify-between gap-2">
        <div className="flex items-center gap-2">
          {demoMode ? (
            <>
              <FlaskConical className="h-3.5 w-3.5 text-amber-700 shrink-0" />
              <span>
                <strong>Demo Mode Active:</strong> Showing realistic sample data in
                memory. Changes are not saved to PostgreSQL.
              </span>
            </>
          ) : (
            <>
              <Database className="h-3.5 w-3.5 text-brand-700 shrink-0" />
              <span>
                <strong>Real API Mode:</strong> Connected to Spring Boot backend at{" "}
                <code className="font-mono">localhost:8080/api/v1</code>.
              </span>
            </>
          )}
        </div>

        <button
          onClick={handleToggle}
          className={`px-2.5 py-1 rounded-md font-semibold border transition-colors ${
            demoMode
              ? "bg-white border-amber-300 text-amber-900 hover:bg-amber-100"
              : "bg-white border-brand-300 text-brand-800 hover:bg-brand-100"
          }`}
        >
          {demoMode ? "Switch to Real API Mode" : "Switch to Demo Mode"}
        </button>
      </div>
    </div>
  );
}

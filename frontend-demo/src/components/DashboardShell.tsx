"use client";

import React from "react";
import { LucideIcon } from "lucide-react";

export interface SidebarItem {
  id: string;
  label: string;
  icon: LucideIcon;
  badge?: string | number;
}

interface DashboardShellProps {
  title: string;
  subtitle?: string;
  roleLabel: string;
  items: SidebarItem[];
  activeTab: string;
  onTabChange: (id: string) => void;
  primaryAction?: React.ReactNode;
  children: React.ReactNode;
}

export function DashboardShell({
  title,
  subtitle,
  roleLabel,
  items,
  activeTab,
  onTabChange,
  primaryAction,
  children,
}: DashboardShellProps) {
  return (
    <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
      <div className="grid grid-cols-1 lg:grid-cols-12 gap-6 items-start">
        {/* Sidebar */}
        <aside className="lg:col-span-3 bg-white rounded-2xl border border-stone-200/80 p-3 shadow-sm">
          <div className="px-3 py-2 mb-2 border-b border-stone-100">
            <p className="text-[11px] font-bold uppercase tracking-wider text-brand-700">
              {roleLabel}
            </p>
          </div>
          <nav className="flex lg:flex-col gap-1 overflow-x-auto pb-1 lg:pb-0">
            {items.map((item) => {
              const active = activeTab === item.id;
              return (
                <button
                  key={item.id}
                  onClick={() => onTabChange(item.id)}
                  className={`flex items-center justify-between gap-2.5 px-3 py-2.5 rounded-xl text-sm font-medium whitespace-nowrap transition-colors ${
                    active
                      ? "bg-brand-50 text-brand-800 font-semibold"
                      : "text-stone-600 hover:bg-stone-100/70 hover:text-stone-900"
                  }`}
                >
                  <span className="flex items-center gap-2.5">
                    <item.icon
                      className={`h-4 w-4 shrink-0 ${
                        active ? "text-brand-600" : "text-stone-400"
                      }`}
                    />
                    {item.label}
                  </span>
                  {item.badge !== undefined && Number(item.badge) > 0 && (
                    <span className="rounded-full bg-brand-100 text-brand-800 px-2 py-0.5 text-xs font-semibold">
                      {item.badge}
                    </span>
                  )}
                </button>
              );
            })}
          </nav>
        </aside>

        {/* Main Content */}
        <div className="lg:col-span-9 space-y-6">
          <div className="bg-white rounded-2xl border border-stone-200/80 p-6 shadow-sm flex flex-col sm:flex-row sm:items-center justify-between gap-4">
            <div>
              <h1 className="text-2xl font-bold text-stone-900">{title}</h1>
              {subtitle && (
                <p className="mt-1 text-sm text-stone-600">{subtitle}</p>
              )}
            </div>
            {primaryAction && <div className="shrink-0">{primaryAction}</div>}
          </div>

          {children}
        </div>
      </div>
    </div>
  );
}

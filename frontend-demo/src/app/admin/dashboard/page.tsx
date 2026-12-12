"use client";

import React, { useEffect, useState } from "react";
import Link from "next/link";
import {
  LayoutDashboard,
  ShieldCheck,
  Users,
  Calendar,
  BarChart3,
  CheckCircle2,
  XCircle,
} from "lucide-react";
import { useAuth } from "@/hooks/useAuth";
import { useToast } from "@/hooks/useToast";
import { adminService } from "@/services/adminService";
import {
  AdminDashboardResponse,
  NgoProfileResponse,
  NgoVerificationStatus,
  OpportunityResponse,
  UserResponse,
} from "@/types/api";
import { DashboardShell, SidebarItem } from "@/components/DashboardShell";
import { StatusBadge } from "@/components/StatusBadge";
import { LoadingSpinner } from "@/components/LoadingSpinner";
import { EmptyState } from "@/components/EmptyState";
import { ConfirmDialog } from "@/components/ConfirmDialog";

export default function AdminDashboardPage() {
  const { user, loading: authLoading } = useAuth();
  const { showToast } = useToast();

  const [activeTab, setActiveTab] = useState("overview");
  const [stats, setStats] = useState<AdminDashboardResponse | null>(null);
  const [ngos, setNgos] = useState<NgoProfileResponse[]>([]);
  const [users, setUsers] = useState<UserResponse[]>([]);
  const [events, setEvents] = useState<OpportunityResponse[]>([]);
  const [ngoFilter, setNgoFilter] = useState<NgoVerificationStatus | "">("");
  const [rejectReason, setRejectReason] = useState<Record<number, string>>({});
  const [loading, setLoading] = useState(true);

  const [confirmState, setConfirmState] = useState<{
    open: boolean;
    title: string;
    description: string;
    destructive?: boolean;
    onConfirm: () => void;
  }>({
    open: false,
    title: "",
    description: "",
    onConfirm: () => {},
  });

  const loadAll = async () => {
    setLoading(true);
    try {
      const [dashRes, ngoRes, userRes, eventRes] = await Promise.all([
        adminService.getDashboard(),
        adminService.getNgos(ngoFilter || undefined, 0, 50),
        adminService.getUsers(0, 50),
        adminService.getAllEvents(0, 50),
      ]);
      setStats(dashRes);
      setNgos(ngoRes.content);
      setUsers(userRes.content);
      setEvents(eventRes.content);
    } catch (err) {
      showToast(
        err instanceof Error ? err.message : "Failed to load admin data.",
        "error"
      );
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    if (authLoading) return;
    if (user?.role === "ADMIN") {
      loadAll();
    } else {
      setLoading(false);
    }
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [user, authLoading, ngoFilter]);

  const handleVerifyNgo = (ngo: NgoProfileResponse) => {
    setConfirmState({
      open: true,
      title: `Verify ${ngo.organizationName}?`,
      description: "Once verified, this NGO can create and publish events for volunteers.",
      onConfirm: async () => {
        setConfirmState((s) => ({ ...s, open: false }));
        try {
          await adminService.verifyNgo(ngo.id);
          showToast(`${ngo.organizationName} verified.`, "success");
          await loadAll();
        } catch (err) {
          showToast(err instanceof Error ? err.message : "Verification failed.", "error");
        }
      },
    });
  };

  const handleRejectNgo = (ngo: NgoProfileResponse) => {
    const reason = (rejectReason[ngo.id] || "").trim();
    if (!reason) {
      showToast("Please enter a rejection reason before rejecting.", "error");
      return;
    }
    setConfirmState({
      open: true,
      title: `Reject ${ngo.organizationName}?`,
      description: `This NGO will see your reason: "${reason}" and cannot publish events.`,
      destructive: true,
      onConfirm: async () => {
        setConfirmState((s) => ({ ...s, open: false }));
        try {
          await adminService.rejectNgo(ngo.id, reason);
          showToast(`${ngo.organizationName} rejected.`, "info");
          await loadAll();
        } catch (err) {
          showToast(err instanceof Error ? err.message : "Rejection failed.", "error");
        }
      },
    });
  };

  const handleToggleUser = (target: UserResponse) => {
    const nextActive = !(target.active !== false);
    setConfirmState({
      open: true,
      title: `${nextActive ? "Activate" : "Deactivate"} ${target.fullName}?`,
      description: nextActive
        ? "This user will be able to sign in again."
        : "This user will be blocked from logging in or calling APIs.",
      destructive: !nextActive,
      onConfirm: async () => {
        setConfirmState((s) => ({ ...s, open: false }));
        try {
          await adminService.updateUserStatus(target.id, nextActive);
          showToast(
            `Account ${nextActive ? "activated" : "deactivated"}.`,
            "success"
          );
          await loadAll();
        } catch (err) {
          showToast(err instanceof Error ? err.message : "Update failed.", "error");
        }
      },
    });
  };

  if (authLoading || loading) {
    return <LoadingSpinner label="Loading admin dashboard..." />;
  }

  if (!user || user.role !== "ADMIN") {
    return (
      <div className="max-w-3xl mx-auto px-4 py-16">
        <EmptyState
          title="Administrator Access Required"
          description="Sign in with an ADMIN account (for example admin@platform.org in dev/demo mode) to manage NGOs and users."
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

  const sidebarItems: SidebarItem[] = [
    { id: "overview", label: "Overview", icon: LayoutDashboard },
    {
      id: "ngos",
      label: "NGO Verification",
      icon: ShieldCheck,
      badge: stats?.pendingNgos || 0,
    },
    { id: "users", label: "User Management", icon: Users },
    { id: "events", label: "Event Monitoring", icon: Calendar },
    { id: "reports", label: "Reports", icon: BarChart3 },
  ];

  return (
    <>
      <ConfirmDialog
        open={confirmState.open}
        title={confirmState.title}
        description={confirmState.description}
        destructive={confirmState.destructive}
        onConfirm={confirmState.onConfirm}
        onCancel={() => setConfirmState((s) => ({ ...s, open: false }))}
      />

      <DashboardShell
        roleLabel="Platform Admin"
        title={sidebarItems.find((i) => i.id === activeTab)?.label || "Admin Dashboard"}
        subtitle="Monitor platform activity, verify NGOs, and manage user accounts."
        items={sidebarItems}
        activeTab={activeTab}
        onTabChange={setActiveTab}
        primaryAction={
          stats && stats.pendingNgos > 0 ? (
            <button
              onClick={() => setActiveTab("ngos")}
              className="rounded-xl bg-brand-600 px-4 py-2 text-sm font-semibold text-white hover:bg-brand-700"
            >
              Review {stats.pendingNgos} Pending NGO(s)
            </button>
          ) : null
        }
      >
        {activeTab === "overview" && stats && (
          <div className="grid grid-cols-2 sm:grid-cols-4 gap-4">
            {[
              { label: "Total Users", value: stats.totalUsers },
              { label: "Registered NGOs", value: stats.totalNgos },
              { label: "Volunteers", value: stats.totalVolunteers },
              { label: "Total Events", value: stats.totalEvents },
            ].map((kpi) => (
              <div
                key={kpi.label}
                className="bg-white rounded-2xl border border-stone-200/80 p-5 shadow-sm"
              >
                <p className="text-2xl font-extrabold text-stone-900">{kpi.value}</p>
                <p className="text-xs font-medium text-stone-500 mt-1">{kpi.label}</p>
              </div>
            ))}
          </div>
        )}

        {activeTab === "ngos" && (
          <div className="bg-white rounded-2xl border border-stone-200/80 p-6 shadow-sm space-y-4">
            <div className="flex flex-wrap items-center justify-between gap-3">
              <h2 className="text-lg font-bold text-stone-900">Registered NGOs</h2>
              <select
                value={ngoFilter}
                onChange={(e) =>
                  setNgoFilter(e.target.value as NgoVerificationStatus | "")
                }
                className="rounded-xl border border-stone-300 px-3 py-1.5 text-xs font-medium bg-white"
              >
                <option value="">All Statuses</option>
                <option value="PENDING">Pending</option>
                <option value="VERIFIED">Verified</option>
                <option value="REJECTED">Rejected</option>
              </select>
            </div>

            {ngos.length === 0 ? (
              <EmptyState
                title="No NGOs found"
                description="No NGO registrations match this filter."
              />
            ) : (
              <div className="space-y-4">
                {ngos.map((ngo) => {
                  const status =
                    ngo.verificationStatus || (ngo.verified ? "VERIFIED" : "PENDING");
                  return (
                    <div
                      key={ngo.id}
                      className="rounded-xl border border-stone-200 p-4 space-y-3"
                    >
                      <div className="flex flex-wrap items-start justify-between gap-2">
                        <div>
                          <h3 className="font-bold text-stone-900">
                            {ngo.organizationName}
                          </h3>
                          <p className="text-xs text-stone-500">
                            Reg #: {ngo.registrationNumber} • {ngo.city || "India"} •{" "}
                            {ngo.contactEmail}
                          </p>
                        </div>
                        <StatusBadge value={status} />
                      </div>
                      {ngo.missionStatement && (
                        <p className="text-sm text-stone-600">{ngo.missionStatement}</p>
                      )}
                      {ngo.rejectionReason && (
                        <p className="text-xs text-red-700 bg-red-50 rounded-lg p-2">
                          Rejection reason: {ngo.rejectionReason}
                        </p>
                      )}

                      {status !== "VERIFIED" && (
                        <div className="flex flex-wrap items-center gap-2 pt-2 border-t border-stone-100">
                          <button
                            onClick={() => handleVerifyNgo(ngo)}
                            className="inline-flex items-center gap-1 rounded-lg bg-brand-600 px-3 py-1.5 text-xs font-semibold text-white hover:bg-brand-700"
                          >
                            <CheckCircle2 className="h-3.5 w-3.5" />
                            Approve & Verify
                          </button>
                          <input
                            type="text"
                            placeholder="Rejection reason..."
                            value={rejectReason[ngo.id] || ""}
                            onChange={(e) =>
                              setRejectReason({
                                ...rejectReason,
                                [ngo.id]: e.target.value,
                              })
                            }
                            className="rounded-lg border border-stone-300 px-2.5 py-1 text-xs flex-1 min-w-[180px]"
                          />
                          <button
                            onClick={() => handleRejectNgo(ngo)}
                            className="inline-flex items-center gap-1 rounded-lg border border-red-200 bg-red-50 px-3 py-1.5 text-xs font-semibold text-red-700 hover:bg-red-100"
                          >
                            <XCircle className="h-3.5 w-3.5" />
                            Reject
                          </button>
                        </div>
                      )}
                    </div>
                  );
                })}
              </div>
            )}
          </div>
        )}

        {activeTab === "users" && (
          <div className="bg-white rounded-2xl border border-stone-200/80 p-6 shadow-sm overflow-x-auto">
            <h2 className="text-lg font-bold text-stone-900 mb-4">All Users</h2>
            <table className="w-full text-left text-sm">
              <thead>
                <tr className="border-b border-stone-200 text-xs uppercase text-stone-500">
                  <th className="py-2 pr-4">Name</th>
                  <th className="py-2 pr-4">Email</th>
                  <th className="py-2 pr-4">Role</th>
                  <th className="py-2 pr-4">Status</th>
                  <th className="py-2">Action</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-stone-100">
                {users.map((u) => {
                  const isActive = u.active !== false;
                  return (
                    <tr key={u.id}>
                      <td className="py-3 pr-4 font-medium text-stone-900">
                        {u.fullName}
                      </td>
                      <td className="py-3 pr-4 text-stone-600">{u.email}</td>
                      <td className="py-3 pr-4">
                        <StatusBadge value={u.role} />
                      </td>
                      <td className="py-3 pr-4">
                        <span
                          className={`text-xs font-semibold ${
                            isActive ? "text-brand-700" : "text-red-600"
                          }`}
                        >
                          {isActive ? "Active" : "Inactive"}
                        </span>
                      </td>
                      <td className="py-3">
                        {u.id !== user.id && (
                          <button
                            onClick={() => handleToggleUser(u)}
                            className={`rounded-lg px-3 py-1 text-xs font-semibold border ${
                              isActive
                                ? "border-red-200 bg-red-50 text-red-700 hover:bg-red-100"
                                : "border-brand-200 bg-brand-50 text-brand-700 hover:bg-brand-100"
                            }`}
                          >
                            {isActive ? "Deactivate" : "Activate"}
                          </button>
                        )}
                      </td>
                    </tr>
                  );
                })}
              </tbody>
            </table>
          </div>
        )}

        {activeTab === "events" && (
          <div className="bg-white rounded-2xl border border-stone-200/80 p-6 shadow-sm space-y-3">
            <h2 className="text-lg font-bold text-stone-900 mb-2">
              All Platform Events
            </h2>
            {events.length === 0 ? (
              <EmptyState title="No events yet" description="Events created by NGOs will appear here." />
            ) : (
              events.map((ev) => (
                <div
                  key={ev.id}
                  className="rounded-xl border border-stone-200 p-4 flex flex-wrap items-center justify-between gap-3"
                >
                  <div>
                    <p className="font-semibold text-sm text-stone-900">{ev.title}</p>
                    <p className="text-xs text-stone-500">
                      {ev.ngoName} • {ev.city} • {ev.acceptedVolunteersCount}/
                      {ev.maxVolunteers} volunteers
                    </p>
                  </div>
                  <StatusBadge value={ev.status} />
                </div>
              ))
            )}
          </div>
        )}

        {activeTab === "reports" && stats && (
          <div className="bg-white rounded-2xl border border-stone-200/80 p-6 shadow-sm space-y-4">
            <h2 className="text-lg font-bold text-stone-900">
              Platform Activity Summary
            </h2>
            <div className="grid grid-cols-1 sm:grid-cols-3 gap-4 text-sm">
              <div className="rounded-xl bg-cream-50 border border-stone-200 p-4">
                <p className="text-xs text-stone-500">NGO Verification Breakdown</p>
                <p className="mt-1 font-bold text-stone-900">
                  {stats.verifiedNgos} Verified • {stats.pendingNgos} Pending •{" "}
                  {stats.rejectedNgos} Rejected
                </p>
              </div>
              <div className="rounded-xl bg-cream-50 border border-stone-200 p-4">
                <p className="text-xs text-stone-500">Total Applications</p>
                <p className="mt-1 font-bold text-stone-900">
                  {stats.totalApplications} submitted
                </p>
              </div>
              <div className="rounded-xl bg-cream-50 border border-stone-200 p-4">
                <p className="text-xs text-stone-500">Participation Records</p>
                <p className="mt-1 font-bold text-stone-900">
                  {stats.totalParticipations} tracked
                </p>
              </div>
            </div>
          </div>
        )}
      </DashboardShell>
    </>
  );
}

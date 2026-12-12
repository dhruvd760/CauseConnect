"use client";

import React, { useEffect, useState } from "react";
import Link from "next/link";
import { useRouter } from "next/navigation";
import { Shield, LogOut, Save } from "lucide-react";
import { useAuth } from "@/hooks/useAuth";
import { useToast } from "@/hooks/useToast";
import { authService } from "@/services/authService";
import { EmptyState } from "@/components/EmptyState";
import { ConfirmDialog } from "@/components/ConfirmDialog";

export default function ProfilePage() {
  const router = useRouter();
  const { user, demoMode, toggleDemoMode, setAuthenticatedUser, logout } =
    useAuth();
  const { showToast } = useToast();
  const [confirmLogout, setConfirmLogout] = useState(false);
  const [saving, setSaving] = useState(false);

  const [form, setForm] = useState({
    fullName: "",
    phone: "",
    city: "",
    skills: "",
    availableForRescue: false,
  });

  useEffect(() => {
    if (user) {
      setForm({
        fullName: user.fullName || "",
        phone: user.phone || "",
        city: user.city || "",
        skills: user.skills || "",
        availableForRescue: Boolean(user.availableForRescue),
      });
    }
  }, [user]);

  const handleSave = async (e: React.FormEvent) => {
    e.preventDefault();
    setSaving(true);
    try {
      const updated = await authService.updateProfile(form);
      setAuthenticatedUser(updated);
      showToast("Profile updated successfully.", "success");
    } catch (err) {
      showToast(
        err instanceof Error ? err.message : "Failed to update profile.",
        "error"
      );
    } finally {
      setSaving(false);
    }
  };

  if (!user) {
    return (
      <div className="max-w-3xl mx-auto px-4 py-16">
        <EmptyState
          title="Sign in to view your Profile & Settings"
          description="View and update your account details, skills, and backend connection mode."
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

  return (
    <div className="max-w-3xl mx-auto px-4 sm:px-6 lg:px-8 py-10 space-y-6">
      <ConfirmDialog
        open={confirmLogout}
        title="Sign out of Happy Tails?"
        description="Your current session token will be cleared."
        confirmLabel="Sign Out"
        destructive
        onConfirm={async () => {
          setConfirmLogout(false);
          await logout();
          showToast("Signed out.", "info");
          router.push("/");
        }}
        onCancel={() => setConfirmLogout(false)}
      />

      <div className="bg-white rounded-3xl border border-stone-200/80 p-6 sm:p-8 shadow-sm">
        <div className="flex items-center justify-between gap-4 pb-6 border-b border-stone-100">
          <div className="flex items-center gap-4">
            <div className="h-14 w-14 rounded-2xl bg-brand-600 text-white flex items-center justify-center text-xl font-bold">
              {user.fullName.charAt(0)}
            </div>
            <div>
              <h1 className="text-2xl font-bold text-stone-900">{user.fullName}</h1>
              <p className="text-xs font-semibold text-brand-700 uppercase tracking-wide">
                {user.role.replace(/_/g, " ")} • {user.email}
              </p>
            </div>
          </div>

          <button
            onClick={() => setConfirmLogout(true)}
            className="inline-flex items-center gap-1.5 rounded-xl border border-red-200 bg-red-50 px-4 py-2 text-xs font-semibold text-red-700 hover:bg-red-100"
          >
            <LogOut className="h-4 w-4" />
            Logout
          </button>
        </div>

        <form onSubmit={handleSave} className="mt-6 space-y-4">
          <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
            <div>
              <label className="block text-xs font-medium text-stone-700 mb-1">
                Full Name *
              </label>
              <input
                type="text"
                required
                value={form.fullName}
                onChange={(e) => setForm({ ...form, fullName: e.target.value })}
                className="w-full rounded-xl border border-stone-300 px-3.5 py-2.5 text-sm"
              />
            </div>
            <div>
              <label className="block text-xs font-medium text-stone-700 mb-1">
                Phone
              </label>
              <input
                type="text"
                value={form.phone}
                onChange={(e) => setForm({ ...form, phone: e.target.value })}
                className="w-full rounded-xl border border-stone-300 px-3.5 py-2.5 text-sm"
              />
            </div>
            <div>
              <label className="block text-xs font-medium text-stone-700 mb-1">
                City
              </label>
              <input
                type="text"
                value={form.city}
                onChange={(e) => setForm({ ...form, city: e.target.value })}
                className="w-full rounded-xl border border-stone-300 px-3.5 py-2.5 text-sm"
              />
            </div>
            <div>
              <label className="block text-xs font-medium text-stone-700 mb-1">
                Skills
              </label>
              <input
                type="text"
                value={form.skills}
                onChange={(e) => setForm({ ...form, skills: e.target.value })}
                className="w-full rounded-xl border border-stone-300 px-3.5 py-2.5 text-sm"
              />
            </div>
          </div>

          <label className="flex items-center gap-2.5 text-sm text-stone-700 cursor-pointer">
            <input
              type="checkbox"
              checked={form.availableForRescue}
              onChange={(e) =>
                setForm({ ...form, availableForRescue: e.target.checked })
              }
              className="h-4 w-4 rounded border-stone-300 text-brand-600"
            />
            Available for emergency animal rescue alerts
          </label>

          <button
            type="submit"
            disabled={saving}
            className="inline-flex items-center gap-2 rounded-xl bg-brand-600 px-5 py-2.5 text-sm font-semibold text-white hover:bg-brand-700 disabled:opacity-60"
          >
            <Save className="h-4 w-4" />
            {saving ? "Saving..." : "Save Profile"}
          </button>
        </form>
      </div>

      {/* Mode Settings */}
      <div className="bg-white rounded-3xl border border-stone-200/80 p-6 shadow-sm flex items-center justify-between gap-4">
        <div className="flex items-start gap-3">
          <Shield className="h-5 w-5 text-brand-600 mt-0.5" />
          <div>
            <h2 className="text-base font-bold text-stone-900">
              API Connection Mode
            </h2>
            <p className="text-xs text-stone-500 mt-0.5">
              Currently in{" "}
              <strong>{demoMode ? "Demo Mode (Mock Data)" : "Real API Mode"}</strong>.
            </p>
          </div>
        </div>
        <button
          onClick={() => toggleDemoMode(!demoMode)}
          className="rounded-xl border border-stone-300 px-4 py-2 text-xs font-semibold text-stone-800 hover:bg-stone-50"
        >
          Switch to {demoMode ? "Real API" : "Demo Mode"}
        </button>
      </div>
    </div>
  );
}

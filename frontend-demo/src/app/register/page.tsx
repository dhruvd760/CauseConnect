"use client";

import React, { useState } from "react";
import Link from "next/link";
import { useRouter } from "next/navigation";
import { Building2, Eye, EyeOff, ShieldCheck, User, UserPlus } from "lucide-react";
import { authService } from "@/services/authService";
import { ngoService } from "@/services/ngoService";
import { useAuth } from "@/hooks/useAuth";
import { useToast } from "@/hooks/useToast";

type SignupMode = "USER" | "ADMIN" | "NGO";

export default function RegisterPage() {
  const router = useRouter();
  const { setAuthenticatedUser } = useAuth();
  const { showToast } = useToast();

  const [mode, setMode] = useState<SignupMode>("USER");
  const [showPassword, setShowPassword] = useState(false);
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const [userForm, setUserForm] = useState({
    fullName: "",
    email: "",
    password: "",
    phone: "",
    role: "VOLUNTEER" as "VOLUNTEER" | "CITIZEN",
    skills: "",
    city: "",
    availableForRescue: true,
    securityQuestion: "What is your favorite animal?",
    securityAnswer: "",
  });

  const [ngoForm, setNgoForm] = useState({
    adminFullName: "",
    adminEmail: "",
    password: "",
    adminPhone: "",
    organizationName: "",
    registrationNumber: "",
    missionStatement: "",
    description: "",
    contactEmail: "",
    contactPhone: "",
    city: "",
    securityQuestion: "What is your favorite animal?",
    securityAnswer: "",
  });

  const handleUserOrAdminSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setError(null);
    if (userForm.password.length < 8) {
      setError("Password must be at least 8 characters long.");
      return;
    }
    setSubmitting(true);
    try {
      const roleToRegister = mode === "ADMIN" ? "ADMIN" : userForm.role;
      const res = await authService.register({
        ...userForm,
        role: roleToRegister,
      });
      setAuthenticatedUser(res.user);
      showToast("Account created successfully!", "success");
      router.push(
        res.user.role === "ADMIN" ? "/admin/dashboard" : "/volunteer/dashboard"
      );
    } catch (err) {
      const msg = err instanceof Error ? err.message : "Registration failed.";
      setError(msg);
      showToast(msg, "error");
    } finally {
      setSubmitting(false);
    }
  };

  const handleNgoSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setError(null);
    if (ngoForm.password.length < 8) {
      setError("Password must be at least 8 characters long.");
      return;
    }
    setSubmitting(true);
    try {
      const res = await ngoService.registerNgo(ngoForm);
      setAuthenticatedUser(res.user);
      showToast(
        `NGO "${res.ngo.organizationName}" registered! Status: ${res.ngo.verificationStatus || "PENDING"}.`,
        "success"
      );
      router.push("/ngo/dashboard");
    } catch (err) {
      const msg = err instanceof Error ? err.message : "NGO registration failed.";
      setError(msg);
      showToast(msg, "error");
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div className="min-h-[calc(100vh-140px)] flex items-center justify-center px-4 py-12 bg-cream-50">
      <div className="w-full max-w-xl bg-white rounded-3xl border border-stone-200/80 shadow-sm p-8">
        <h1 className="text-2xl font-bold text-stone-900">Create Your Account</h1>
        <p className="mt-1 text-sm text-stone-500">
          Choose your role to get started with Happy Tails Alliance.
        </p>

        {/* 3 Role Options */}
        <div className="mt-5 grid grid-cols-3 gap-2.5">
          {[
            { id: "USER" as const, label: "User / Volunteer", icon: User },
            { id: "ADMIN" as const, label: "Admin", icon: ShieldCheck },
            { id: "NGO" as const, label: "Register NGO", icon: Building2 },
          ].map((opt) => {
            const active = mode === opt.id;
            return (
              <button
                key={opt.id}
                type="button"
                onClick={() => {
                  setMode(opt.id);
                  setError(null);
                }}
                className={`flex flex-col items-center justify-center gap-1.5 rounded-2xl border p-3 text-xs font-semibold transition-colors ${
                  active
                    ? "border-brand-600 bg-brand-50 text-brand-800"
                    : "border-stone-200 bg-white text-stone-600 hover:bg-stone-50"
                }`}
              >
                <opt.icon className="h-5 w-5" />
                {opt.label}
              </button>
            );
          })}
        </div>

        {error && (
          <div className="mt-4 rounded-xl border border-red-200 bg-red-50 p-3 text-sm text-red-800">
            {error}
          </div>
        )}

        {mode !== "NGO" ? (
          <form onSubmit={handleUserOrAdminSubmit} className="mt-6 space-y-4">
            <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
              <div>
                <label className="block text-sm font-medium text-stone-700 mb-1">
                  Full Name *
                </label>
                <input
                  type="text"
                  required
                  value={userForm.fullName}
                  onChange={(e) =>
                    setUserForm({ ...userForm, fullName: e.target.value })
                  }
                  placeholder="Om Gavate"
                  className="w-full rounded-xl border border-stone-300 px-3.5 py-2.5 text-sm focus:border-brand-500 focus:outline-none"
                />
              </div>
              {mode === "USER" ? (
                <div>
                  <label className="block text-sm font-medium text-stone-700 mb-1">
                    Account Type
                  </label>
                  <select
                    value={userForm.role}
                    onChange={(e) =>
                      setUserForm({
                        ...userForm,
                        role: e.target.value as "VOLUNTEER" | "CITIZEN",
                      })
                    }
                    className="w-full rounded-xl border border-stone-300 px-3.5 py-2.5 text-sm bg-white"
                  >
                    <option value="VOLUNTEER">Volunteer</option>
                    <option value="CITIZEN">Citizen Reporter</option>
                  </select>
                </div>
              ) : (
                <div>
                  <label className="block text-sm font-medium text-stone-700 mb-1">
                    Role
                  </label>
                  <input
                    type="text"
                    disabled
                    value="Platform Admin (ADMIN)"
                    className="w-full rounded-xl border border-stone-200 bg-stone-50 px-3.5 py-2.5 text-sm text-stone-600"
                  />
                </div>
              )}
            </div>

            <div>
              <label className="block text-sm font-medium text-stone-700 mb-1">
                Email Address *
              </label>
              <input
                type="email"
                required
                value={userForm.email}
                onChange={(e) =>
                  setUserForm({ ...userForm, email: e.target.value })
                }
                placeholder="you@example.com"
                className="w-full rounded-xl border border-stone-300 px-3.5 py-2.5 text-sm focus:border-brand-500 focus:outline-none"
              />
            </div>

            <div>
              <label className="block text-sm font-medium text-stone-700 mb-1">
                Password * (min 8 characters)
              </label>
              <div className="relative">
                <input
                  type={showPassword ? "text" : "password"}
                  required
                  minLength={8}
                  value={userForm.password}
                  onChange={(e) =>
                    setUserForm({ ...userForm, password: e.target.value })
                  }
                  placeholder="••••••••"
                  className="w-full rounded-xl border border-stone-300 px-3.5 py-2.5 pr-10 text-sm focus:border-brand-500 focus:outline-none"
                />
                <button
                  type="button"
                  onClick={() => setShowPassword(!showPassword)}
                  className="absolute right-3 top-2.5 text-stone-400 hover:text-stone-600"
                >
                  {showPassword ? (
                    <EyeOff className="h-4 w-4" />
                  ) : (
                    <Eye className="h-4 w-4" />
                  )}
                </button>
              </div>
            </div>

            <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
              <div>
                <label className="block text-sm font-medium text-stone-700 mb-1">
                  Phone
                </label>
                <input
                  type="text"
                  value={userForm.phone}
                  onChange={(e) =>
                    setUserForm({ ...userForm, phone: e.target.value })
                  }
                  placeholder="+91-9811122233"
                  className="w-full rounded-xl border border-stone-300 px-3.5 py-2.5 text-sm"
                />
              </div>
              <div>
                <label className="block text-sm font-medium text-stone-700 mb-1">
                  City
                </label>
                <input
                  type="text"
                  value={userForm.city}
                  onChange={(e) =>
                    setUserForm({ ...userForm, city: e.target.value })
                  }
                  placeholder="Mumbai"
                  className="w-full rounded-xl border border-stone-300 px-3.5 py-2.5 text-sm"
                />
              </div>
            </div>

            {mode === "USER" && (
              <>
                <div>
                  <label className="block text-sm font-medium text-stone-700 mb-1">
                    Skills (comma separated)
                  </label>
                  <input
                    type="text"
                    value={userForm.skills}
                    onChange={(e) =>
                      setUserForm({ ...userForm, skills: e.target.value })
                    }
                    placeholder="Dog Handling, First Aid, Rescue Transport"
                    className="w-full rounded-xl border border-stone-300 px-3.5 py-2.5 text-sm"
                  />
                </div>
                <label className="flex items-center gap-2.5 text-sm text-stone-700 cursor-pointer">
                  <input
                    type="checkbox"
                    checked={userForm.availableForRescue}
                    onChange={(e) =>
                      setUserForm({
                        ...userForm,
                        availableForRescue: e.target.checked,
                      })
                    }
                    className="h-4 w-4 rounded border-stone-300 text-brand-600"
                  />
                  Available for emergency animal rescue alerts
                </label>
              </>
            )}

            <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
              <div>
                <label className="block text-sm font-medium text-stone-700 mb-1">
                  Security Question * (for password recovery)
                </label>
                <select
                  value={userForm.securityQuestion}
                  onChange={(e) =>
                    setUserForm({ ...userForm, securityQuestion: e.target.value })
                  }
                  className="w-full rounded-xl border border-stone-300 px-3.5 py-2.5 text-sm bg-white"
                >
                  <option value="What is your favorite animal?">What is your favorite animal?</option>
                  <option value="What is your pet's name?">What is your pet&apos;s name?</option>
                  <option value="What city were you born in?">What city were you born in?</option>
                  <option value="What is your mother's maiden name?">What is your mother&apos;s maiden name?</option>
                </select>
              </div>
              <div>
                <label className="block text-sm font-medium text-stone-700 mb-1">
                  Security Answer *
                </label>
                <input
                  type="text"
                  required
                  value={userForm.securityAnswer}
                  onChange={(e) =>
                    setUserForm({ ...userForm, securityAnswer: e.target.value })
                  }
                  placeholder="Your secret answer"
                  className="w-full rounded-xl border border-stone-300 px-3.5 py-2.5 text-sm"
                />
              </div>
            </div>

            <button
              type="submit"
              disabled={submitting}
              className="w-full inline-flex items-center justify-center gap-2 rounded-xl bg-brand-600 px-4 py-3 text-sm font-semibold text-white hover:bg-brand-700 disabled:opacity-60"
            >
              <UserPlus className="h-4 w-4" />
              {submitting
                ? "Creating Account..."
                : mode === "ADMIN"
                ? "Create Admin Account"
                : "Create Account"}
            </button>
          </form>
        ) : (
          <form onSubmit={handleNgoSubmit} className="mt-6 space-y-4">
            <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
              <div>
                <label className="block text-xs font-medium text-stone-700 mb-1">
                  NGO Admin Full Name *
                </label>
                <input
                  type="text"
                  required
                  value={ngoForm.adminFullName}
                  onChange={(e) =>
                    setNgoForm({ ...ngoForm, adminFullName: e.target.value })
                  }
                  className="w-full rounded-xl border border-stone-300 px-3 py-2 text-sm"
                />
              </div>
              <div>
                <label className="block text-xs font-medium text-stone-700 mb-1">
                  NGO Admin Email *
                </label>
                <input
                  type="email"
                  required
                  value={ngoForm.adminEmail}
                  onChange={(e) =>
                    setNgoForm({ ...ngoForm, adminEmail: e.target.value })
                  }
                  className="w-full rounded-xl border border-stone-300 px-3 py-2 text-sm"
                />
              </div>
              <div>
                <label className="block text-xs font-medium text-stone-700 mb-1">
                  Password * (min 8 chars)
                </label>
                <div className="relative">
                  <input
                    type={showPassword ? "text" : "password"}
                    required
                    minLength={8}
                    value={ngoForm.password}
                    onChange={(e) =>
                      setNgoForm({ ...ngoForm, password: e.target.value })
                    }
                    className="w-full rounded-xl border border-stone-300 px-3 py-2 pr-9 text-sm"
                  />
                  <button
                    type="button"
                    onClick={() => setShowPassword(!showPassword)}
                    className="absolute right-2.5 top-2.5 text-stone-400"
                  >
                    {showPassword ? (
                      <EyeOff className="h-4 w-4" />
                    ) : (
                      <Eye className="h-4 w-4" />
                    )}
                  </button>
                </div>
              </div>
              <div>
                <label className="block text-xs font-medium text-stone-700 mb-1">
                  Organization Name *
                </label>
                <input
                  type="text"
                  required
                  value={ngoForm.organizationName}
                  onChange={(e) =>
                    setNgoForm({ ...ngoForm, organizationName: e.target.value })
                  }
                  className="w-full rounded-xl border border-stone-300 px-3 py-2 text-sm"
                />
              </div>
              <div>
                <label className="block text-xs font-medium text-stone-700 mb-1">
                  Registration Number *
                </label>
                <input
                  type="text"
                  required
                  value={ngoForm.registrationNumber}
                  onChange={(e) =>
                    setNgoForm({
                      ...ngoForm,
                      registrationNumber: e.target.value,
                    })
                  }
                  placeholder="NGO-MH-2026-101"
                  className="w-full rounded-xl border border-stone-300 px-3 py-2 text-sm"
                />
              </div>
              <div>
                <label className="block text-xs font-medium text-stone-700 mb-1">
                  Public Contact Email *
                </label>
                <input
                  type="email"
                  required
                  value={ngoForm.contactEmail}
                  onChange={(e) =>
                    setNgoForm({ ...ngoForm, contactEmail: e.target.value })
                  }
                  className="w-full rounded-xl border border-stone-300 px-3 py-2 text-sm"
                />
              </div>
              <div>
                <label className="block text-xs font-medium text-stone-700 mb-1">
                  City
                </label>
                <input
                  type="text"
                  value={ngoForm.city}
                  onChange={(e) =>
                    setNgoForm({ ...ngoForm, city: e.target.value })
                  }
                  className="w-full rounded-xl border border-stone-300 px-3 py-2 text-sm"
                />
              </div>
              <div>
                <label className="block text-xs font-medium text-stone-700 mb-1">
                  Contact Phone
                </label>
                <input
                  type="text"
                  value={ngoForm.contactPhone}
                  onChange={(e) =>
                    setNgoForm({ ...ngoForm, contactPhone: e.target.value })
                  }
                  className="w-full rounded-xl border border-stone-300 px-3 py-2 text-sm"
                />
              </div>
            </div>
            <div>
              <label className="block text-xs font-medium text-stone-700 mb-1">
                Mission Statement
              </label>
              <input
                type="text"
                value={ngoForm.missionStatement}
                onChange={(e) =>
                  setNgoForm({ ...ngoForm, missionStatement: e.target.value })
                }
                className="w-full rounded-xl border border-stone-300 px-3 py-2 text-sm"
              />
            </div>

            <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
              <div>
                <label className="block text-xs font-medium text-stone-700 mb-1">
                  Security Question * (for password recovery)
                </label>
                <select
                  value={ngoForm.securityQuestion}
                  onChange={(e) =>
                    setNgoForm({ ...ngoForm, securityQuestion: e.target.value })
                  }
                  className="w-full rounded-xl border border-stone-300 px-3 py-2 text-sm bg-white"
                >
                  <option value="What is your favorite animal?">What is your favorite animal?</option>
                  <option value="What is your pet's name?">What is your pet&apos;s name?</option>
                  <option value="What city were you born in?">What city were you born in?</option>
                  <option value="What is your mother's maiden name?">What is your mother&apos;s maiden name?</option>
                </select>
              </div>
              <div>
                <label className="block text-xs font-medium text-stone-700 mb-1">
                  Security Answer *
                </label>
                <input
                  type="text"
                  required
                  value={ngoForm.securityAnswer}
                  onChange={(e) =>
                    setNgoForm({ ...ngoForm, securityAnswer: e.target.value })
                  }
                  placeholder="Your secret answer"
                  className="w-full rounded-xl border border-stone-300 px-3 py-2 text-sm"
                />
              </div>
            </div>

            <button
              type="submit"
              disabled={submitting}
              className="w-full inline-flex items-center justify-center gap-2 rounded-xl bg-brand-600 px-4 py-3 text-sm font-semibold text-white hover:bg-brand-700 disabled:opacity-60"
            >
              <Building2 className="h-4 w-4" />
              {submitting ? "Registering NGO..." : "Register Organization"}
            </button>
          </form>
        )}

        <p className="mt-6 text-center text-xs text-stone-500">
          Already registered?{" "}
          <Link href="/login" className="font-semibold text-brand-700 hover:underline">
            Sign in
          </Link>
        </p>
      </div>
    </div>
  );
}

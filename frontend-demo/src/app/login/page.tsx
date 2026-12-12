"use client";

import React, { useEffect, useState } from "react";
import Link from "next/link";
import { useRouter } from "next/navigation";
import { Building2, Eye, EyeOff, LogIn, PawPrint, ShieldCheck, User } from "lucide-react";
import { authService } from "@/services/authService";
import { useAuth } from "@/hooks/useAuth";
import { useToast } from "@/hooks/useToast";

type LoginPortal = "VOLUNTEER" | "NGO_ADMIN" | "ADMIN";

export default function LoginPage() {
  const router = useRouter();
  const { setAuthenticatedUser } = useAuth();
  const { showToast } = useToast();

  const [portal, setPortal] = useState<LoginPortal>("VOLUNTEER");
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [showPassword, setShowPassword] = useState(false);
  const [googleEnabled, setGoogleEnabled] = useState(false);
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    authService.getOAuth2Status().then((res) => setGoogleEnabled(res.googleEnabled));
  }, []);

  const performLogin = async (loginEmail: string, loginPass: string) => {
    setError(null);
    if (!loginEmail.trim() || !loginPass.trim()) {
      setError("Please enter both email and password.");
      return;
    }
    setSubmitting(true);
    try {
      const res = await authService.login({ email: loginEmail, password: loginPass });
      const role = res.user.role;
      const matchesPortal =
        (portal === "VOLUNTEER" && (role === "VOLUNTEER" || role === "CITIZEN")) ||
        (portal === "NGO_ADMIN" && role === "NGO_ADMIN") ||
        (portal === "ADMIN" && role === "ADMIN");

      if (!matchesPortal) {
        await authService.logout();
        const expected =
          portal === "NGO_ADMIN" ? "NGO" : portal === "ADMIN" ? "Admin" : "Volunteer";
        const msg = `This account has role ${role}, not ${expected}. Please select the matching login tab.`;
        setError(msg);
        showToast(msg, "error");
        return;
      }

      setAuthenticatedUser(res.user);
      showToast(`Welcome back, ${res.user.fullName}!`, "success");
      if (role === "ADMIN") {
        router.push("/admin/dashboard");
      } else if (role === "NGO_ADMIN") {
        router.push("/ngo/dashboard");
      } else {
        router.push("/volunteer/dashboard");
      }
    } catch (err) {
      const msg = err instanceof Error ? err.message : "Login failed.";
      setError(msg);
      showToast(msg, "error");
    } finally {
      setSubmitting(false);
    }
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    await performLogin(email, password);
  };

  return (
    <div className="min-h-[calc(100vh-140px)] flex items-center justify-center px-4 py-12 bg-cream-50">
      <div className="w-full max-w-md bg-white rounded-3xl border border-stone-200/80 shadow-sm p-8">
        <div className="text-center mb-6">
          <div className="mx-auto h-11 w-11 rounded-2xl bg-brand-600 text-white flex items-center justify-center mb-3">
            <PawPrint className="h-6 w-6" />
          </div>
          <h1 className="text-2xl font-bold text-stone-900">Sign in to Happy Tails</h1>
          <p className="mt-1 text-sm text-stone-500">
            Access your volunteer, NGO, or admin dashboard
          </p>
        </div>

        {/* Role Selector */}
        <div className="mb-5 grid grid-cols-3 gap-2">
          {[
            { id: "VOLUNTEER" as const, label: "Volunteer", icon: User },
            { id: "NGO_ADMIN" as const, label: "NGO", icon: Building2 },
            { id: "ADMIN" as const, label: "Admin", icon: ShieldCheck },
          ].map((opt) => {
            const active = portal === opt.id;
            return (
              <button
                key={opt.id}
                type="button"
                onClick={() => {
                  setPortal(opt.id);
                  setError(null);
                }}
                className={`flex flex-col items-center justify-center gap-1 rounded-2xl border p-2.5 text-xs font-semibold transition-colors ${
                  active
                    ? "border-brand-600 bg-brand-50 text-brand-800"
                    : "border-stone-200 bg-white text-stone-600 hover:bg-stone-50"
                }`}
              >
                <opt.icon className="h-4 w-4" />
                {opt.label}
              </button>
            );
          })}
        </div>

        {error && (
          <div className="mb-4 rounded-xl border border-red-200 bg-red-50 p-3 text-sm text-red-800">
            {error}
          </div>
        )}

        <form onSubmit={handleSubmit} className="space-y-4">
          <div>
            <label className="block text-sm font-medium text-stone-700 mb-1">
              Email address
            </label>
            <input
              type="email"
              required
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              placeholder="aarav@volunteer.org"
              className="w-full rounded-xl border border-stone-300 px-3.5 py-2.5 text-sm focus:border-brand-500 focus:outline-none focus:ring-2 focus:ring-brand-500/20"
            />
          </div>

          <div>
            <div className="flex items-center justify-between mb-1">
              <label className="block text-sm font-medium text-stone-700">
                Password
              </label>
              <Link
                href="/forgot-password"
                className="text-xs font-medium text-brand-700 hover:underline"
              >
                Forgot password?
              </Link>
            </div>
            <div className="relative">
              <input
                type={showPassword ? "text" : "password"}
                required
                value={password}
                onChange={(e) => setPassword(e.target.value)}
                placeholder="••••••••"
                className="w-full rounded-xl border border-stone-300 px-3.5 py-2.5 pr-10 text-sm focus:border-brand-500 focus:outline-none focus:ring-2 focus:ring-brand-500/20"
              />
              <button
                type="button"
                onClick={() => setShowPassword(!showPassword)}
                className="absolute right-3 top-2.5 text-stone-400 hover:text-stone-600"
                aria-label="Toggle password visibility"
              >
                {showPassword ? <EyeOff className="h-4 w-4" /> : <Eye className="h-4 w-4" />}
              </button>
            </div>
          </div>

          <button
            type="submit"
            disabled={submitting}
            className="w-full inline-flex items-center justify-center gap-2 rounded-xl bg-brand-600 px-4 py-3 text-sm font-semibold text-white hover:bg-brand-700 disabled:opacity-60 transition-colors"
          >
            <LogIn className="h-4 w-4" />
            {submitting
              ? "Signing in..."
              : portal === "NGO_ADMIN"
              ? "Sign In as NGO"
              : portal === "ADMIN"
              ? "Sign In as Admin"
              : "Sign In as Volunteer"}
          </button>
        </form>

        {googleEnabled && (
          <div className="mt-4">
            <a
              href={authService.getGoogleOAuthUrl()}
              className="w-full inline-flex items-center justify-center gap-2 rounded-xl border border-stone-300 bg-white px-4 py-2.5 text-sm font-medium text-stone-700 hover:bg-stone-50 transition-colors"
            >
              <ShieldCheck className="h-4 w-4 text-brand-600" />
              Continue with Google
            </a>
          </div>
        )}

        <p className="mt-6 text-center text-xs text-stone-500">
          New here?{" "}
          <Link href="/register" className="font-semibold text-brand-700 hover:underline">
            Register as Volunteer
          </Link>{" "}
          or{" "}
          <Link href="/register-ngo" className="font-semibold text-brand-700 hover:underline">
            Register NGO
          </Link>
        </p>
      </div>
    </div>
  );
}

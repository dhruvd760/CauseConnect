"use client";

import React, { useEffect, useState } from "react";
import Link from "next/link";
import { useRouter } from "next/navigation";
import { Eye, EyeOff, LogIn, PawPrint, ShieldCheck } from "lucide-react";
import { authService } from "@/services/authService";
import { useAuth } from "@/hooks/useAuth";
import { useToast } from "@/hooks/useToast";

export default function LoginPage() {
  const router = useRouter();
  const { setAuthenticatedUser, demoMode } = useAuth();
  const { showToast } = useToast();

  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [showPassword, setShowPassword] = useState(false);
  const [googleEnabled, setGoogleEnabled] = useState(false);
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    if (!demoMode) {
      authService.getOAuth2Status().then((res) => setGoogleEnabled(res.googleEnabled));
    } else {
      setGoogleEnabled(false);
    }
  }, [demoMode]);

  const performLogin = async (loginEmail: string, loginPass: string) => {
    setError(null);
    if (!loginEmail.trim() || !loginPass.trim()) {
      setError("Please enter both email and password.");
      return;
    }
    setSubmitting(true);
    try {
      const res = await authService.login({ email: loginEmail, password: loginPass });
      setAuthenticatedUser(res.user);
      showToast(`Welcome back, ${res.user.fullName}!`, "success");
      if (res.user.role === "NGO_ADMIN" || res.user.role === "ADMIN") {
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
            Access your volunteer or NGO dashboard
          </p>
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
            <label className="block text-sm font-medium text-stone-700 mb-1">
              Password
            </label>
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
            {submitting ? "Signing in..." : "Sign In"}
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

        {demoMode && (
          <div className="mt-6 pt-5 border-t border-stone-200">
            <p className="text-xs font-semibold uppercase tracking-wider text-stone-500 mb-2.5 text-center">
              Quick Demo Sign-In
            </p>
            <div className="grid grid-cols-2 gap-2">
              <button
                type="button"
                onClick={() => performLogin("aarav@volunteer.org", "Volunteer123!")}
                className="rounded-xl border border-brand-200 bg-brand-50 px-3 py-2 text-xs font-semibold text-brand-800 hover:bg-brand-100"
              >
                Demo Volunteer
              </button>
              <button
                type="button"
                onClick={() => performLogin("admin@happytails.org", "NgoAdmin123!")}
                className="rounded-xl border border-stone-200 bg-cream-100 px-3 py-2 text-xs font-semibold text-stone-800 hover:bg-stone-200"
              >
                Demo NGO Admin
              </button>
            </div>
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

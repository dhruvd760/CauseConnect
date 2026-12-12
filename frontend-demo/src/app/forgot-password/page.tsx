"use client";

import React, { useState } from "react";
import Link from "next/link";
import { Mail, ArrowLeft, Info } from "lucide-react";
import { useAuth } from "@/hooks/useAuth";
import { useToast } from "@/hooks/useToast";

export default function ForgotPasswordPage() {
  const { demoMode } = useAuth();
  const { showToast } = useToast();
  const [email, setEmail] = useState("");
  const [submitted, setSubmitted] = useState(false);

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    if (!email.trim()) return;
    if (demoMode) {
      setSubmitted(true);
      showToast("Demo Preview: Password reset link simulated.", "info");
    } else {
      showToast(
        "Password reset endpoint (/api/v1/auth/forgot-password) is not yet implemented in the backend.",
        "error"
      );
    }
  };

  return (
    <div className="min-h-[calc(100vh-140px)] flex items-center justify-center px-4 py-12 bg-cream-50">
      <div className="w-full max-w-md bg-white rounded-3xl border border-stone-200/80 shadow-sm p-8">
        <Link
          href="/login"
          className="inline-flex items-center gap-1.5 text-xs font-semibold text-stone-500 hover:text-stone-800 mb-4"
        >
          <ArrowLeft className="h-3.5 w-3.5" />
          Back to Sign In
        </Link>

        <h1 className="text-2xl font-bold text-stone-900">Reset Password</h1>
        <p className="mt-1 text-sm text-stone-500">
          Enter your registered email address to request a password reset link.
        </p>

        <div className="mt-4 rounded-xl border border-amber-200 bg-amber-50 p-3.5 flex gap-2.5 text-xs text-amber-900">
          <Info className="h-4 w-4 shrink-0 mt-0.5 text-amber-700" />
          <span>
            <strong>Backend Note:</strong> The Spring Boot backend does not
            currently expose a password-reset email endpoint. This page operates
            as a <strong>demo-only interaction</strong>.
          </span>
        </div>

        {submitted ? (
          <div className="mt-6 rounded-2xl border border-brand-200 bg-brand-50 p-5 text-sm text-brand-900">
            <p className="font-semibold">Demo Reset Preview</p>
            <p className="mt-1">
              In production, a reset link would be sent to <strong>{email}</strong>.
            </p>
          </div>
        ) : (
          <form onSubmit={handleSubmit} className="mt-6 space-y-4">
            <div>
              <label className="block text-sm font-medium text-stone-700 mb-1">
                Email Address
              </label>
              <input
                type="email"
                required
                value={email}
                onChange={(e) => setEmail(e.target.value)}
                placeholder="aarav@volunteer.org"
                className="w-full rounded-xl border border-stone-300 px-3.5 py-2.5 text-sm focus:border-brand-500 focus:outline-none"
              />
            </div>
            <button
              type="submit"
              className="w-full inline-flex items-center justify-center gap-2 rounded-xl bg-brand-600 px-4 py-3 text-sm font-semibold text-white hover:bg-brand-700 transition-colors"
            >
              <Mail className="h-4 w-4" />
              Request Reset Link
            </button>
          </form>
        )}
      </div>
    </div>
  );
}

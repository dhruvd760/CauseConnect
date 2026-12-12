"use client";

import React, { Suspense, useEffect } from "react";
import { useRouter, useSearchParams } from "next/navigation";
import { setTokens } from "@/lib/apiClient";
import { authService } from "@/services/authService";
import { useAuth } from "@/hooks/useAuth";
import { useToast } from "@/hooks/useToast";
import { LoadingSpinner } from "@/components/LoadingSpinner";

function OAuth2RedirectHandler() {
  const params = useSearchParams();
  const router = useRouter();
  const { setAuthenticatedUser } = useAuth();
  const { showToast } = useToast();

  useEffect(() => {
    const token = params.get("token");
    const error = params.get("error");

    if (error) {
      showToast(`Google login failed: ${error}`, "error");
      router.replace("/login");
      return;
    }

    if (!token) {
      router.replace("/login");
      return;
    }

    setTokens(token);
    authService
      .getCurrentUser()
      .then((user) => {
        setAuthenticatedUser(user);
        showToast(`Signed in with Google as ${user.fullName}`, "success");
        router.replace(
          user.role === "NGO_ADMIN" ? "/ngo/dashboard" : "/volunteer/dashboard"
        );
      })
      .catch(() => {
        showToast("Could not load user profile after Google login.", "error");
        router.replace("/login");
      });
  }, [params, router, setAuthenticatedUser, showToast]);

  return <LoadingSpinner label="Completing Google sign-in..." />;
}

export default function OAuth2RedirectPage() {
  return (
    <div className="min-h-[60vh] flex items-center justify-center">
      <Suspense fallback={<LoadingSpinner label="Completing Google sign-in..." />}>
        <OAuth2RedirectHandler />
      </Suspense>
    </div>
  );
}

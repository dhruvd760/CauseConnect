"use client";

import React, { createContext, useContext, useEffect, useState } from "react";
import { authService } from "@/services/authService";
import { getAccessToken } from "@/lib/apiClient";
import {
  isDemoModeEnabled,
  USER_STORAGE_KEY,
} from "@/lib/config";
import { UserResponse } from "@/types/api";

interface AuthContextValue {
  user: UserResponse | null;
  loading: boolean;
  demoMode: boolean;
  setAuthenticatedUser: (user: UserResponse | null) => void;
  refreshUser: () => Promise<void>;
  logout: () => Promise<void>;
}

const AuthContext = createContext<AuthContextValue | undefined>(undefined);

export function AuthProvider({ children }: { children: React.ReactNode }) {
  const [user, setUser] = useState<UserResponse | null>(null);
  const [loading, setLoading] = useState(true);
  const [demoMode, setDemoMode] = useState(false);

  useEffect(() => {
    const isDemo = isDemoModeEnabled();
    setDemoMode(isDemo);

    const init = async () => {
      try {
        const token = getAccessToken();
        if (token) {
          const current = await authService.getCurrentUser();
          setUser(current);
        } else if (typeof window !== "undefined") {
          const cached = window.localStorage.getItem(USER_STORAGE_KEY);
          if (cached && isDemo) {
            setUser(JSON.parse(cached) as UserResponse);
          }
        }
      } catch {
        setUser(null);
      } finally {
        setLoading(false);
      }
    };
    init();
  }, []);

  const refreshUser = async () => {
    const current = await authService.getCurrentUser();
    setUser(current);
  };

  const logout = async () => {
    await authService.logout();
    setUser(null);
  };

  return (
    <AuthContext.Provider
      value={{
        user,
        loading,
        demoMode,
        setAuthenticatedUser: setUser,
        refreshUser,
        logout,
      }}
    >
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth() {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error("useAuth must be used inside AuthProvider");
  return ctx;
}

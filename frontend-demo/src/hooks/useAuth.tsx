"use client";

import React, { createContext, useContext, useEffect, useState } from "react";
import { authService } from "@/services/authService";
import { getAccessToken } from "@/lib/apiClient";
import {
  isDemoModeEnabled,
  setDemoModeEnabled,
  USER_STORAGE_KEY,
} from "@/lib/config";
import { UserResponse } from "@/types/api";

interface AuthContextValue {
  user: UserResponse | null;
  loading: boolean;
  demoMode: boolean;
  toggleDemoMode: (enabled: boolean) => void;
  setAuthenticatedUser: (user: UserResponse | null) => void;
  refreshUser: () => Promise<void>;
  logout: () => Promise<void>;
}

const AuthContext = createContext<AuthContextValue | undefined>(undefined);

export function AuthProvider({ children }: { children: React.ReactNode }) {
  const [user, setUser] = useState<UserResponse | null>(null);
  const [loading, setLoading] = useState(true);
  const [demoMode, setDemoMode] = useState(true);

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

  const toggleDemoMode = (enabled: boolean) => {
    setDemoModeEnabled(enabled);
    setDemoMode(enabled);
    if (!enabled) {
      // Clear demo tokens when switching to Real API mode so real login is used
      authService.logout().then(() => setUser(null));
    }
  };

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
        toggleDemoMode,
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

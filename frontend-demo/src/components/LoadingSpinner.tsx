import React from "react";
import { Loader2 } from "lucide-react";

export function LoadingSpinner({ label = "Loading..." }: { label?: string }) {
  return (
    <div className="flex flex-col items-center justify-center py-12 text-stone-500">
      <Loader2 className="h-7 w-7 animate-spin text-brand-600 mb-2" />
      <p className="text-sm font-medium">{label}</p>
    </div>
  );
}

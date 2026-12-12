import type { Metadata } from "next";
import "./globals.css";
import { AuthProvider } from "@/hooks/useAuth";
import { ToastProvider } from "@/hooks/useToast";
import { Navbar } from "@/components/Navbar";
import { DemoBanner } from "@/components/DemoBanner";
import { Footer } from "@/components/Footer";

export const metadata: Metadata = {
  title: "Happy Tails Alliance — Volunteer & NGO Animal Welfare Portal",
  description:
    "Connect with verified animal welfare NGOs, volunteer for rescue and shelter initiatives, and report emergency animal cases.",
};

export default function RootLayout({
  children,
}: Readonly<{
  children: React.ReactNode;
}>) {
  return (
    <html lang="en">
      <body className="font-sans min-h-screen flex flex-col bg-cream-50 text-stone-900 antialiased">
        <ToastProvider>
          <AuthProvider>
            <DemoBanner />
            <Navbar />
            <main className="flex-1">{children}</main>
            <Footer />
          </AuthProvider>
        </ToastProvider>
      </body>
    </html>
  );
}

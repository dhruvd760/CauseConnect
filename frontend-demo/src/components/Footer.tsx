"use client";

import React from "react";
import Link from "next/link";
import { PawPrint, Mail, Phone, MapPin } from "lucide-react";

export function Footer() {
  return (
    <footer className="bg-stone-900 text-stone-300 border-t border-stone-800">
      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-12">
        <div className="grid grid-cols-1 md:grid-cols-4 gap-8">
          <div className="md:col-span-2">
            <div className="flex items-center gap-2.5 text-white mb-3">
              <div className="flex h-8 w-8 items-center justify-center rounded-lg bg-brand-600">
                <PawPrint className="h-4 w-4" />
              </div>
              <span className="text-lg font-bold">Happy Tails Alliance</span>
            </div>
            <p className="text-sm text-stone-400 max-w-md leading-relaxed">
              Connecting verified animal welfare NGOs, compassionate volunteers,
              and vigilant citizens to rescue, heal, and rehome street animals
              across India.
            </p>
          </div>

          <div>
            <h3 className="text-sm font-semibold text-white uppercase tracking-wider mb-3">
              Platform
            </h3>
            <ul className="space-y-2 text-sm">
              <li>
                <Link href="/opportunities" className="hover:text-white transition-colors">
                  Volunteering Opportunities
                </Link>
              </li>
              <li>
                <Link href="/emergencies" className="hover:text-white transition-colors">
                  Report Emergency Rescue
                </Link>
              </li>
              <li>
                <Link href="/register" className="hover:text-white transition-colors">
                  Volunteer Registration
                </Link>
              </li>
              <li>
                <Link href="/register-ngo" className="hover:text-white transition-colors">
                  NGO Partner Registration
                </Link>
              </li>
            </ul>
          </div>

          <div>
            <h3 className="text-sm font-semibold text-white uppercase tracking-wider mb-3">
              Contact
            </h3>
            <ul className="space-y-2.5 text-sm text-stone-400">
              <li className="flex items-center gap-2">
                <Mail className="h-4 w-4 text-brand-400 shrink-0" />
                <span>contact@happytails.org</span>
              </li>
              <li className="flex items-center gap-2">
                <Phone className="h-4 w-4 text-brand-400 shrink-0" />
                <span>+91-98200-11223</span>
              </li>
              <li className="flex items-center gap-2">
                <MapPin className="h-4 w-4 text-brand-400 shrink-0" />
                <span>Bandra West, Mumbai</span>
              </li>
            </ul>
          </div>
        </div>

        <div className="mt-10 pt-6 border-t border-stone-800 flex flex-col sm:flex-row justify-between items-center gap-4 text-xs text-stone-500">
          <p>© {new Date().getFullYear()} Happy Tails Alliance. Temporary Demonstration Frontend.</p>
          <p>Backend API: http://localhost:8080/api/v1</p>
        </div>
      </div>
    </footer>
  );
}

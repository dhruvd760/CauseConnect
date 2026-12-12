import type { Config } from "tailwindcss";

const config: Config = {
  content: [
    "./src/pages/**/*.{js,ts,jsx,tsx,mdx}",
    "./src/components/**/*.{js,ts,jsx,tsx,mdx}",
    "./src/features/**/*.{js,ts,jsx,tsx,mdx}",
    "./src/app/**/*.{js,ts,jsx,tsx,mdx}",
  ],
  theme: {
    extend: {
      colors: {
        brand: {
          50: "#f1f8f4",
          100: "#dceee3",
          200: "#bce0ca",
          300: "#8ec9a7",
          400: "#58aa7e",
          500: "#358d60",
          600: "#26714b",
          700: "#1f5a3d",
          800: "#1b4833",
          900: "#173b2a",
        },
        cream: {
          50: "#fcfbf8",
          100: "#f7f4ec",
          200: "#ede6d6",
        },
      },
      fontFamily: {
        sans: ["var(--font-plus-jakarta)", "system-ui", "sans-serif"],
      },
    },
  },
  plugins: [],
};

export default config;
